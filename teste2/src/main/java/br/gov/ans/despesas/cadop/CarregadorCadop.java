package br.gov.ans.despesas.cadop;

import br.gov.ans.despesas.processamento.UtilitarioCsv;
import br.gov.ans.despesas.util.ValidadorCnpj;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class CarregadorCadop {

    private static final Charset[] ENCODINGS = {StandardCharsets.UTF_8, Charset.forName("ISO-8859-1")};

    public Map<String, List<OperadoraCadop>> carregarIndicePorCnpj(Path arquivo) throws IOException {
        IOException ultimoErro = null;
        for (Charset charset : ENCODINGS) {
            try {
                return carregarIndiceComCharset(arquivo, charset);
            } catch (IOException e) {
                ultimoErro = e;
            }
        }
        throw ultimoErro != null ? ultimoErro : new IOException("Falha ao carregar CADOP: " + arquivo);
    }

    private Map<String, List<OperadoraCadop>> carregarIndiceComCharset(Path arquivo, Charset charset)
            throws IOException {
        Map<String, List<OperadoraCadop>> porCnpj = new LinkedHashMap<>();

        try (BufferedReader reader = Files.newBufferedReader(arquivo, charset)) {
            String cabecalho = reader.readLine();
            if (cabecalho == null) {
                return porCnpj;
            }
            char delimitador = cabecalho.contains(";") ? ';' : ',';
            Map<String, Integer> indices = mapearCabecalho(UtilitarioCsv.parseLinha(cabecalho, delimitador));

            String linha;
            while ((linha = reader.readLine()) != null) {
                if (linha.isBlank()) {
                    continue;
                }
                String[] colunas = UtilitarioCsv.parseLinha(linha, delimitador);
                String regAns = valor(colunas, indices.get("reg_ans"));
                if (regAns.isBlank()) {
                    continue;
                }
                String cnpj = ValidadorCnpj.normalizar(valor(colunas, indices.get("cnpj")));
                if (cnpj.isBlank()) {
                    continue;
                }
                String razao = valor(colunas, indices.get("razao_social"));
                String modalidade = valor(colunas, indices.get("modalidade"));
                String uf = valor(colunas, indices.get("uf"));

                OperadoraCadop operadora = new OperadoraCadop(regAns, cnpj, razao, modalidade, uf);
                porCnpj.computeIfAbsent(cnpj, k -> new ArrayList<>()).add(operadora);
            }
        }
        return porCnpj;
    }

    private Map<String, Integer> mapearCabecalho(String[] headers) {
        Map<String, Integer> indices = new HashMap<>();
        for (int i = 0; i < headers.length; i++) {
            String normalizado = normalizarCabecalho(headers[i]);
            if (normalizado.equals("REGISTRO_OPERADORA") || normalizado.equals("REG ANS")
                    || normalizado.equals("REG_ANS") || normalizado.equals("REGISTRO_ANS")) {
                indices.put("reg_ans", i);
            } else if (normalizado.contains("CNPJ")) {
                indices.put("cnpj", i);
            } else if (normalizado.contains("RAZAO SOCIAL") || normalizado.equals("RAZAO_SOCIAL")) {
                indices.put("razao_social", i);
            } else if (normalizado.equals("MODALIDADE")) {
                indices.put("modalidade", i);
            } else if (normalizado.equals("UF")) {
                indices.put("uf", i);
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

    static String normalizarCabecalho(String texto) {
        if (texto == null) {
            return "";
        }
        String limpo = texto.replace("\uFEFF", "");
        String semAcento = java.text.Normalizer.normalize(limpo, java.text.Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
        return semAcento.toUpperCase().trim().replaceAll("\\s+", " ");
    }
}
