package br.gov.ans.despesas.processamento;

import br.gov.ans.despesas.util.LoggerAvisos;

import java.io.BufferedReader;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class LeitorCsvTxt {

    private static final Charset[] ENCODINGS = {StandardCharsets.UTF_8, Charset.forName("ISO-8859-1")};

    private final IdentificadorEsquema identificadorEsquema = new IdentificadorEsquema();

    public void processar(Path arquivo, ConsumidorDespesa consumidor) throws IOException {
        IOException ultimoErro = null;
        for (Charset charset : ENCODINGS) {
            try {
                processarComCharset(arquivo, charset, consumidor);
                return;
            } catch (IOException e) {
                ultimoErro = e;
            }
        }
        throw ultimoErro != null ? ultimoErro : new IOException("Falha ao ler arquivo: " + arquivo);
    }

    private void processarComCharset(Path arquivo, Charset charset, ConsumidorDespesa consumidor)
            throws IOException {
        try (BufferedReader reader = Files.newBufferedReader(arquivo, charset)) {
            String cabecalho = reader.readLine();
            var esquemaOpt = identificadorEsquema.identificar(cabecalho);
            if (esquemaOpt.isEmpty()) {
                LoggerAvisos.aviso("Arquivo ignorado (cabeçalho não reconhecido): " + arquivo.getFileName());
                return;
            }
            EsquemaArquivo esquema = esquemaOpt.get();
            String linha;
            while ((linha = reader.readLine()) != null) {
                if (linha.isBlank()) {
                    continue;
                }
                processarLinha(linha, esquema, consumidor);
            }
        } catch (Exception e) {
            if (e instanceof IOException io) {
                throw io;
            }
            throw new IOException("Erro ao processar " + arquivo, e);
        }
    }

    void processarLinha(String linha, EsquemaArquivo esquema, ConsumidorDespesa consumidor) throws Exception {
        String[] colunas = UtilitarioCsv.parseLinha(linha, esquema.delimitador());
        String descricao = valor(colunas, esquema.indiceDescricao());
        if (!FiltroEventosSinistros.aceita(descricao)) {
            return;
        }
        String regAns = valor(colunas, esquema.indiceRegAns());
        if (regAns.isBlank()) {
            return;
        }
        BigDecimal saldoInicial = ConversorNumerico.parse(valor(colunas, esquema.indiceSaldoInicial()));
        BigDecimal saldoFinal = ConversorNumerico.parse(valor(colunas, esquema.indiceSaldoFinal()));
        BigDecimal valorDespesas = saldoFinal.subtract(saldoInicial);
        consumidor.aceitar(regAns, valorDespesas);
    }

    private String valor(String[] colunas, int indice) {
        if (indice < 0 || indice >= colunas.length) {
            return "";
        }
        return colunas[indice].trim();
    }
}
