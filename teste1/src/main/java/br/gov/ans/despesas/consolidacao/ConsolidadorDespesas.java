package br.gov.ans.despesas.consolidacao;

import br.gov.ans.despesas.cadop.OperadoraCadop;
import br.gov.ans.despesas.util.LoggerAvisos;

import java.io.BufferedWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public class ConsolidadorDespesas implements AutoCloseable {

    private static final int FLUSH_A_CADA = 100;
    private static final int LIMITE_LINHAS_AVISO = 50_000;

    private final Path arquivoCsv;
    private final Map<String, OperadoraCadop> cadopAtivas;
    private final ResolvedorInconsistencias resolvedor = new ResolvedorInconsistencias();
    private final Map<String, BigDecimal> acumuladorTrimestre = new HashMap<>();

    private BufferedWriter writer;
    private int linhasEscritas;
    private int trimestreAtual;
    private int anoAtual;

    public ConsolidadorDespesas(Path arquivoCsv, Map<String, OperadoraCadop> cadopAtivas) {
        this.arquivoCsv = arquivoCsv;
        this.cadopAtivas = cadopAtivas;
    }

    public void abrir(boolean escreverCabecalho) throws IOException {
        Files.createDirectories(arquivoCsv.getParent());
        writer = Files.newBufferedWriter(arquivoCsv, StandardCharsets.UTF_8);
        if (escreverCabecalho) {
            writer.write("CNPJ,RazaoSocial,Trimestre,Ano,ValorDespesas");
            writer.newLine();
        }
    }

    public void iniciarTrimestre(int trimestre, int ano) {
        acumuladorTrimestre.clear();
        this.trimestreAtual = trimestre;
        this.anoAtual = ano;
    }

    public void acumular(String regAns, BigDecimal valorDespesas) {
        acumuladorTrimestre.merge(regAns, valorDespesas, BigDecimal::add);
    }

    public void finalizarTrimestre() throws IOException {
        for (var entry : acumuladorTrimestre.entrySet()) {
            registrar(entry.getKey(), entry.getValue(), trimestreAtual, anoAtual);
        }
        acumuladorTrimestre.clear();
    }

    public void registrar(String regAns, BigDecimal valorDespesas, int trimestre, int ano) throws IOException {
        DespesaEvento despesa = resolvedor.resolver(regAns, valorDespesas, trimestre, ano, cadopAtivas);
        writer.write(escapar(despesa.cnpj()));
        writer.write(',');
        writer.write(escapar(despesa.razaoSocial()));
        writer.write(',');
        writer.write(String.valueOf(despesa.trimestre()));
        writer.write(',');
        writer.write(String.valueOf(despesa.ano()));
        writer.write(',');
        writer.write(despesa.valorDespesas().toPlainString());
        writer.newLine();

        linhasEscritas++;
        if (linhasEscritas % FLUSH_A_CADA == 0) {
            writer.flush();
        }
        if (linhasEscritas == LIMITE_LINHAS_AVISO) {
            LoggerAvisos.aviso("Volume de linhas atingiu " + LIMITE_LINHAS_AVISO + " — verifique agregação/filtro");
        }
    }

    public int linhasEscritas() {
        return linhasEscritas;
    }

    public Path arquivoCsv() {
        return arquivoCsv;
    }

    public int quantidadeOperadorasCanceladas() {
        return resolvedor.quantidadeOperadorasCanceladas();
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

    @Override
    public void close() throws IOException {
        if (writer != null) {
            writer.flush();
            writer.close();
        }
        int canceladas = quantidadeOperadorasCanceladas();
        if (canceladas > 0) {
            LoggerAvisos.info("Operadoras canceladas: " + canceladas);
        }
    }
}
