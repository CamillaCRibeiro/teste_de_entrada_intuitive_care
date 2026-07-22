package br.gov.ans.despesas.cadop;

import br.gov.ans.despesas.util.LoggerAvisos;
import br.gov.ans.despesas.util.ValidadorCnpj;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class CarregadorCadop {

    private static final Charset[] ENCODINGS = {StandardCharsets.UTF_8, Charset.forName("ISO-8859-1")};

    public Map<String, OperadoraCadop> carregar(Path arquivo) throws IOException {
        IOException ultimoErro = null;
        for (Charset charset : ENCODINGS) {
            try {
                return carregarComCharset(arquivo, charset);
            } catch (IOException e) {
                ultimoErro = e;
            }
        }
        throw ultimoErro != null ? ultimoErro : new IOException("Falha ao carregar CADOP: " + arquivo);
    }

    private Map<String, OperadoraCadop> carregarComCharset(Path arquivo, Charset charset) throws IOException {
        Map<String, OperadoraCadop> porRegAns = new HashMap<>();
        Set<String> cnpjsVistos = new HashSet<>();

        try (BufferedReader reader = Files.newBufferedReader(arquivo, charset)) {
            String cabecalho = reader.readLine();
            if (cabecalho == null) {
                return porRegAns;
            }
            char delimitador = cabecalho.contains(";") ? ';' : ',';
            Map<String, Integer> indices = mapearCabecalho(
                    br.gov.ans.despesas.processamento.UtilitarioCsv.parseLinha(cabecalho, delimitador));

            String linha;
            while ((linha = reader.readLine()) != null) {
                if (linha.isBlank()) {
                    continue;
                }
                String[] colunas = br.gov.ans.despesas.processamento.UtilitarioCsv.parseLinha(linha, delimitador);
                String regAns = valor(colunas, indices.get("reg_ans"));
                if (regAns.isBlank()) {
                    continue;
                }
                String cnpj = ValidadorCnpj.normalizar(valor(colunas, indices.get("cnpj")));
                String razao = valor(colunas, indices.get("razao_social"));

                if (!cnpj.isBlank() && !ValidadorCnpj.valido(cnpj)) {
                    LoggerAvisos.aviso("CNPJ invalido no CADOP (REG " + regAns + "): " + cnpj);
                }

                if (!cnpj.isBlank() && cnpjsVistos.contains(cnpj)) {
                    OperadoraCadop existente = porRegAns.values().stream()
                            .filter(o -> cnpj.equals(o.cnpj()))
                            .findFirst()
                            .orElse(null);
                    if (existente != null && !existente.razaoSocial().equalsIgnoreCase(razao)) {
                        LoggerAvisos.aviso("CNPJ duplicado com razões sociais diferentes no CADOP: "
                                + cnpj + " (" + existente.razaoSocial() + " vs " + razao + ")");
                    }
                    continue;
                }
                if (!cnpj.isBlank()) {
                    cnpjsVistos.add(cnpj);
                }
                porRegAns.putIfAbsent(regAns, new OperadoraCadop(regAns, cnpj, razao));
            }
        }
        return porRegAns;
    }

    private Map<String, Integer> mapearCabecalho(String[] headers) {
        Map<String, Integer> indices = new HashMap<>();
        for (int i = 0; i < headers.length; i++) {
            String normalizado = normalizar(headers[i]);
            if (normalizado.equals("REGISTRO_OPERADORA") || normalizado.equals("REG ANS")
                    || normalizado.equals("REG_ANS") || normalizado.equals("REGISTRO_ANS")) {
                indices.put("reg_ans", i);
            } else if (normalizado.contains("CNPJ")) {
                indices.put("cnpj", i);
            } else if (normalizado.contains("RAZAO SOCIAL") || normalizado.equals("RAZAO_SOCIAL")) {
                indices.put("razao_social", i);
            }
        }
        return indices;
    }

    private String valor(String[] colunas, Integer indice) {
        if (indice == null || indice < 0 || indice >= colunas.length) {
            return "";
        }
        return colunas[indice].trim();
    }

    static String normalizar(String texto) {
        if (texto == null) {
            return "";
        }
        String limpo = texto.replace("\uFEFF", "");
        String semAcento = java.text.Normalizer.normalize(limpo, java.text.Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
        return semAcento.toUpperCase().trim().replaceAll("\\s+", " ");
    }
}
