package br.gov.ans.despesas.processamento;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;

public class LeitorArquivoDespesa {

    private final LeitorCsvTxt leitorCsvTxt = new LeitorCsvTxt();
    private final LeitorXlsx leitorXlsx = new LeitorXlsx();

    public void processarDiretorio(Path diretorio, ConsumidorDespesa consumidor) throws IOException {
        if (!Files.isDirectory(diretorio)) {
            return;
        }
        try (Stream<Path> arquivos = Files.walk(diretorio)) {
            arquivos.filter(Files::isRegularFile)
                    .filter(this::suportado)
                    .forEach(arquivo -> {
                        try {
                            processarArquivo(arquivo, consumidor);
                        } catch (IOException e) {
                            throw new RuntimeException(e);
                        }
                    });
        } catch (RuntimeException e) {
            if (e.getCause() instanceof IOException io) {
                throw io;
            }
            throw e;
        }
    }

    public void processarArquivo(Path arquivo, ConsumidorDespesa consumidor) throws IOException {
        String nome = arquivo.getFileName().toString().toLowerCase();
        if (nome.endsWith(".xlsx")) {
            leitorXlsx.processar(arquivo, consumidor);
        } else if (nome.endsWith(".csv") || nome.endsWith(".txt")) {
            leitorCsvTxt.processar(arquivo, consumidor);
        } else {
            leitorCsvTxt.processar(arquivo, consumidor);
        }
    }

    private boolean suportado(Path arquivo) {
        String nome = arquivo.getFileName().toString().toLowerCase();
        return nome.endsWith(".csv") || nome.endsWith(".txt") || nome.endsWith(".xlsx");
    }
}
