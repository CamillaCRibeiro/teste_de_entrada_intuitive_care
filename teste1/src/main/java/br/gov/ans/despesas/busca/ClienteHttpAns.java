package br.gov.ans.despesas.busca;

import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;

public class ClienteHttpAns {

    private static final Duration TIMEOUT = Duration.ofMinutes(5);

    private final HttpClient cliente;
    private final String urlBase;

    public ClienteHttpAns(String urlBase) {
        this.urlBase = urlBase.endsWith("/") ? urlBase : urlBase + "/";
        this.cliente = HttpClient.newBuilder()
                .connectTimeout(TIMEOUT)
                .followRedirects(HttpClient.Redirect.NORMAL)
                .build();
    }

    public String urlBase() {
        return urlBase;
    }

    public String buscarHtml(String urlCompleta) throws IOException, InterruptedException {
        var request = HttpRequest.newBuilder()
                .uri(URI.create(urlCompleta))
                .timeout(TIMEOUT)
                .GET()
                .build();
        var response = cliente.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() >= 400) {
            throw new IOException("HTTP " + response.statusCode() + " ao acessar " + urlCompleta);
        }
        return response.body();
    }

    public void baixarArquivo(String urlCompleta, Path destino) throws IOException, InterruptedException {
        Files.createDirectories(destino.getParent());
        var request = HttpRequest.newBuilder()
                .uri(URI.create(urlCompleta))
                .timeout(TIMEOUT)
                .GET()
                .build();
        var response = cliente.send(request, HttpResponse.BodyHandlers.ofInputStream());
        if (response.statusCode() >= 400) {
            throw new IOException("HTTP " + response.statusCode() + " ao baixar " + urlCompleta);
        }
        try (InputStream in = response.body()) {
            Files.copy(in, destino);
        }
    }
}
