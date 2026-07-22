package br.gov.ans.despesas.validacao;

import br.gov.ans.despesas.consolidacao.DespesaEvento;
import br.gov.ans.despesas.processamento.ConversorNumerico;
import br.gov.ans.despesas.processamento.UtilitarioCsv;
import br.gov.ans.despesas.util.ValidadorCnpj;

import java.io.BufferedReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class ValidadorConsolidado {

    public ResultadoValidacao validar(Path arquivoConsolidado) throws IOException {
        FiltroOperadoraCancelada filtroCanceladas = new FiltroOperadoraCancelada();
        List<DespesaEvento> validas = new ArrayList<>();
        int cnpjInvalido = 0;
        int valorNegativo = 0;
        int razaoVazia = 0;

        try (BufferedReader reader = Files.newBufferedReader(arquivoConsolidado, StandardCharsets.UTF_8)) {
            String cabecalho = reader.readLine();
            if (cabecalho == null) {
                return new ResultadoValidacao(validas, 0, 0, 0, 0);
            }
            char delimitador = cabecalho.contains(";") ? ';' : ',';
            MapIndices indices = mapearCabecalho(UtilitarioCsv.parseLinha(cabecalho, delimitador));

            String linha;
            while ((linha = reader.readLine()) != null) {
                if (linha.isBlank()) {
                    continue;
                }
                String[] colunas = UtilitarioCsv.parseLinha(linha, delimitador);
                String razaoSocial = valor(colunas, indices.razaoSocial);
                if (filtroCanceladas.deveExcluir(razaoSocial)) {
                    continue;
                }
                if (razaoSocial.isBlank()) {
                    razaoVazia++;
                    continue;
                }
                String cnpjBruto = valor(colunas, indices.cnpj);
                String cnpj = ValidadorCnpj.normalizar(cnpjBruto);
                if (!ValidadorCnpj.valido(cnpj)) {
                    cnpjInvalido++;
                    continue;
                }
                BigDecimal valor = ConversorNumerico.parse(valor(colunas, indices.valorDespesas));
                if (valor.compareTo(BigDecimal.ZERO) < 0) {
                    valorNegativo++;
                    continue;
                }
                int trimestre = parseInteiro(valor(colunas, indices.trimestre));
                int ano = parseInteiro(valor(colunas, indices.ano));
                validas.add(new DespesaEvento(cnpj, razaoSocial, trimestre, ano, valor));
            }
        }

        return new ResultadoValidacao(
                validas,
                filtroCanceladas.quantidadeExcluidas(),
                cnpjInvalido,
                valorNegativo,
                razaoVazia
        );
    }

    private record MapIndices(int cnpj, int razaoSocial, int trimestre, int ano, int valorDespesas) {
    }

    private MapIndices mapearCabecalho(String[] headers) {
        int cnpj = -1;
        int razao = -1;
        int trimestre = -1;
        int ano = -1;
        int valor = -1;
        for (int i = 0; i < headers.length; i++) {
            String h = headers[i].trim().toUpperCase();
            if (h.equals("CNPJ")) {
                cnpj = i;
            } else if (h.equals("RAZAOSOCIAL") || h.equals("RAZAO SOCIAL")) {
                razao = i;
            } else if (h.equals("TRIMESTRE")) {
                trimestre = i;
            } else if (h.equals("ANO")) {
                ano = i;
            } else if (h.equals("VALORDESPESAS") || h.equals("VALOR DESPESAS")) {
                valor = i;
            }
        }
        return new MapIndices(cnpj, razao, trimestre, ano, valor);
    }

    private String valor(String[] colunas, int indice) {
        if (indice < 0 || indice >= colunas.length) {
            return "";
        }
        return colunas[indice].trim();
    }

    private int parseInteiro(String texto) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
