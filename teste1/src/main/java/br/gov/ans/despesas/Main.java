package br.gov.ans.despesas;

import br.gov.ans.despesas.cadop.CarregadorCadop;
import br.gov.ans.despesas.consolidacao.ConsolidadorDespesas;
import br.gov.ans.despesas.consolidacao.GeradorCsvZip;
import br.gov.ans.despesas.busca.ClienteHttpAns;
import br.gov.ans.despesas.busca.DescobridorTrimestres;
import br.gov.ans.despesas.busca.TrimestreRef;
import br.gov.ans.despesas.download.BaixadorZip;
import br.gov.ans.despesas.download.ExtratorZip;
import br.gov.ans.despesas.processamento.LeitorArquivoDespesa;
import br.gov.ans.despesas.util.LoggerAvisos;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

public class Main {

    private static final String URL_BASE = "https://dadosabertos.ans.gov.br/FTP/PDA/";
    private static final String URL_DEMONSTRACOES = URL_BASE + "demonstracoes_contabeis/";
    private static final String URL_CADOP = URL_BASE + "operadoras_de_plano_de_saude_ativas/Relatorio_cadop.csv";

    public static void main(String[] args) throws Exception {
        Path diretorioTrabalho = Path.of("target");
        Path diretorioTemp = diretorioTrabalho.resolve("temp");
        Path diretorioOutput = diretorioTrabalho.resolve("output");
        Path arquivoCsv = diretorioOutput.resolve("consolidado_despesas.csv");
        Path arquivoZip = diretorioOutput.resolve("consolidado_despesas.zip");
        Path arquivoCadop = diretorioTemp.resolve("Relatorio_cadop.csv");

        Files.createDirectories(diretorioTemp);
        Files.createDirectories(diretorioOutput);

        ClienteHttpAns cliente = new ClienteHttpAns(URL_BASE);
        BaixadorZip baixador = new BaixadorZip(cliente);
        ExtratorZip extrator = new ExtratorZip();
        LeitorArquivoDespesa leitor = new LeitorArquivoDespesa();

        LoggerAvisos.info("Descobrindo trimestres na API ANS...");
        DescobridorTrimestres descobridor = new DescobridorTrimestres(cliente, URL_DEMONSTRACOES);
        List<TrimestreRef> trimestres = descobridor.descobrirUltimosTres();
        if (trimestres.isEmpty()) {
            throw new IllegalStateException("Nenhum trimestre encontrado na API ANS");
        }
        trimestres.forEach(t -> LoggerAvisos.info("Trimestre selecionado: " + t.nomeArquivo()));

        LoggerAvisos.info("Baixando CADOP...");
        baixador.baixar(URL_CADOP, arquivoCadop);
        Map<String, br.gov.ans.despesas.cadop.OperadoraCadop> cadopAtivas =
                new CarregadorCadop().carregar(arquivoCadop);

        try (ConsolidadorDespesas consolidador = new ConsolidadorDespesas(arquivoCsv, cadopAtivas)) {
            consolidador.abrir(true);

            for (TrimestreRef trimestre : trimestres) {
                Path zipLocal = diretorioTemp.resolve(trimestre.nomeArquivo());
                Path dirExtraido = diretorioTemp.resolve("extraido-" + trimestre.nomeArquivo().replace(".zip", ""));

                LoggerAvisos.info("Baixando " + trimestre.nomeArquivo() + "...");
                baixador.baixar(trimestre.urlDownload(), zipLocal);
                extrator.extrair(zipLocal, dirExtraido);

                int trimestreNum = trimestre.trimestre();
                int ano = trimestre.ano();
                consolidador.iniciarTrimestre(trimestreNum, ano);
                leitor.processarDiretorio(dirExtraido, (regAns, valor) ->
                        consolidador.acumular(regAns, valor));
                consolidador.finalizarTrimestre();

                baixador.limpar(zipLocal);
                extrator.limparDiretorio(dirExtraido);
            }
        }

        new GeradorCsvZip().compactar(arquivoCsv, arquivoZip);
        LoggerAvisos.info("Consolidação concluída: " + arquivoZip.toAbsolutePath());
        LoggerAvisos.info("Total de linhas: " + Files.lines(arquivoCsv).count());
    }
}
