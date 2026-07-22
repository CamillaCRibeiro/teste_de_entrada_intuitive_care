package br.gov.ans.despesas.download;

import br.gov.ans.despesas.busca.ClienteHttpAns;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class BaixadorZip {

    private final ClienteHttpAns cliente;

    public BaixadorZip(ClienteHttpAns cliente) {
        this.cliente = cliente;
    }

    public Path baixar(String url, Path destino) throws IOException, InterruptedException {
        cliente.baixarArquivo(url, destino);
        return destino;
    }

    public void limpar(Path arquivo) throws IOException {
        if (arquivo != null && Files.exists(arquivo)) {
            Files.deleteIfExists(arquivo);
        }
    }
}
