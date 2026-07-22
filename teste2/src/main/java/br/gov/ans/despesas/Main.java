package br.gov.ans.despesas;

import br.gov.ans.despesas.agregacao.AgregadorDespesas;
import br.gov.ans.despesas.agregacao.DespesaAgregada;
import br.gov.ans.despesas.agregacao.GeradorDespesasAgregadas;
import br.gov.ans.despesas.cadop.CarregadorCadop;
import br.gov.ans.despesas.cadop.OperadoraCadop;
import br.gov.ans.despesas.consolidacao.GeradorCsvZip;
import br.gov.ans.despesas.enriquecimento.EnriquecedorCadop;
import br.gov.ans.despesas.util.LoggerAvisos;
import br.gov.ans.despesas.validacao.ResultadoValidacao;
import br.gov.ans.despesas.validacao.ValidadorConsolidado;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Map;

public class Main {

    private static final String ARQUIVO_CONSOLIDADO = "/consolidado_despesas.csv";
    private static final String ARQUIVO_CADOP = "/cadop/Relatorio_cadop.csv";

    public static void main(String[] args) throws Exception {
        LoggerAvisos.limpar();
        Path diretorioOutput = Path.of("target", "output");
        Path arquivoAgregado = diretorioOutput.resolve("despesas_agregadas.csv");
        Path arquivoZip = diretorioOutput.resolve("Teste_Camilla_Ribeiro.zip");

        Path consolidado = recurso(ARQUIVO_CONSOLIDADO);
        Path cadop = recurso(ARQUIVO_CADOP);

        LoggerAvisos.info("Carregando CADOP...");
        Map<String, List<OperadoraCadop>> cadopPorCnpj =
                new CarregadorCadop().carregarIndicePorCnpj(cadop);
        LoggerAvisos.info("Operadoras no CADOP (CNPJs unicos): " + cadopPorCnpj.size());

        LoggerAvisos.info("Validando consolidado...");
        ResultadoValidacao validacao = new ValidadorConsolidado().validar(consolidado);
        LoggerAvisos.info("Operadoras canceladas excluidas: " + validacao.operadorasCanceladasExcluidas());
        LoggerAvisos.info("Linhas rejeitadas por CNPJ invalido: " + validacao.cnpjInvalidoRejeitadas());
        LoggerAvisos.info("Linhas rejeitadas por valor negativo: " + validacao.valorNegativoRejeitadas());
        LoggerAvisos.info("Linhas rejeitadas por razao social vazia: " + validacao.razaoSocialVaziaRejeitadas());
        LoggerAvisos.info("Linhas validas: " + validacao.despesasValidas().size());

        LoggerAvisos.info("Enriquecendo com CADOP (join por CNPJ)...");
        EnriquecedorCadop.ResultadoEnriquecimento enriquecimento =
                new EnriquecedorCadop().enriquecer(validacao.despesasValidas(), cadopPorCnpj);
        LoggerAvisos.info("Linhas sem match no CADOP: " + enriquecimento.semMatchCadop());
        LoggerAvisos.info("CNPJ duplicado no CADOP (fallback): " + enriquecimento.avisosCnpjDuplicado());
        LoggerAvisos.info("Linhas enriquecidas: " + enriquecimento.despesas().size());

        LoggerAvisos.info("Agregando por RazaoSocial e UF...");
        List<DespesaAgregada> agregadas = new AgregadorDespesas().agregar(enriquecimento.despesas());
        new GeradorDespesasAgregadas().gerar(agregadas, arquivoAgregado);
        new GeradorCsvZip().compactar(arquivoAgregado, arquivoZip);

        LoggerAvisos.info("Concluido: " + arquivoAgregado.toAbsolutePath());
        LoggerAvisos.info("ZIP: " + arquivoZip.toAbsolutePath());
        LoggerAvisos.info("Grupos agregados: " + agregadas.size());
    }

    private static Path recurso(String caminho) throws IOException {
        InputStream entrada = Main.class.getResourceAsStream(caminho);
        if (entrada == null) {
            throw new IOException("Recurso nao encontrado: " + caminho);
        }
        try (entrada) {
            String nome = caminho.substring(caminho.lastIndexOf('/') + 1);
            Path temp = Files.createTempFile("teste2-", nome);
            Files.copy(entrada, temp, StandardCopyOption.REPLACE_EXISTING);
            temp.toFile().deleteOnExit();
            return temp;
        }
    }
}