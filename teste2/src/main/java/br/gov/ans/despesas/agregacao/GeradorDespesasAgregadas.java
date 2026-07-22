package br.gov.ans.despesas.agregacao;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public class GeradorDespesasAgregadas {

    public Path gerar(List<DespesaAgregada> agregadas, Path destino) throws IOException {
        Files.createDirectories(destino.getParent());
        try (BufferedWriter writer = Files.newBufferedWriter(destino, StandardCharsets.UTF_8)) {
            writer.write("RazaoSocial,RegistroANS,Modalidade,UF,TotalDespesas,MediaDespesasPorTrimestre,DesvioPadraoDespesas");
            writer.newLine();
            for (DespesaAgregada linha : agregadas) {
                writer.write(escapar(linha.razaoSocial()));
                writer.write(',');
                writer.write(escapar(linha.registroAns()));
                writer.write(',');
                writer.write(escapar(linha.modalidade()));
                writer.write(',');
                writer.write(escapar(linha.uf()));
                writer.write(',');
                writer.write(linha.totalDespesas().toPlainString());
                writer.write(',');
                writer.write(linha.mediaDespesasPorTrimestre().toPlainString());
                writer.write(',');
                writer.write(linha.desvioPadraoDespesas().toPlainString());
                writer.newLine();
            }
        }
        return destino;
    }

    private String escapar(String valor) {
        if (valor == null) {
            return "";
        }
        if (valor.contains(",") || valor.contains("\"") || valor.contains("\n")) {
            return "\"" + valor.replace("\"", "\"\"") + "\"";
        }
        return valor;
    }
}
