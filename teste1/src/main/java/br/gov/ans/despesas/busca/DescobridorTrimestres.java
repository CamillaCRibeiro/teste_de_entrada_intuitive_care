package br.gov.ans.despesas.busca;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;

import java.io.IOException;
import java.net.URI;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

public class DescobridorTrimestres {

    private static final Pattern PADRAO_ZIP = Pattern.compile("([1-4])T(\\d{4})\\.zip", Pattern.CASE_INSENSITIVE);
    private static final int QUANTIDADE_TRIMESTRES = 3;
    private static final int LIMITE_DIRETORIOS = 50;

    private final ClienteHttpAns cliente;
    private final String urlRaizDemonstracoes;

    public DescobridorTrimestres(ClienteHttpAns cliente, String urlRaizDemonstracoes) {
        this.cliente = cliente;
        this.urlRaizDemonstracoes = urlRaizDemonstracoes.endsWith("/")
                ? urlRaizDemonstracoes
                : urlRaizDemonstracoes + "/";
    }

    public List<TrimestreRef> descobrirUltimosTres() throws IOException, InterruptedException {
        Set<String> urlsVisitadas = new HashSet<>();
        List<TrimestreRef> encontrados = new ArrayList<>();
        explorar(urlRaizDemonstracoes, urlsVisitadas, encontrados);

        return encontrados.stream()
                .sorted(Comparator.comparingInt(TrimestreRef::ano).reversed()
                        .thenComparing(Comparator.comparingInt(TrimestreRef::trimestre).reversed()))
                .limit(QUANTIDADE_TRIMESTRES)
                .toList();
    }

    List<TrimestreRef> parsearHtml(String html, String urlDiretorio) {
        Set<String> urlsVisitadas = new HashSet<>();
        List<TrimestreRef> encontrados = new ArrayList<>();
        processarDocumento(Jsoup.parse(html), urlDiretorio, urlsVisitadas, encontrados, false);
        return encontrados;
    }

    private void explorar(String urlDiretorio, Set<String> urlsVisitadas, List<TrimestreRef> encontrados)
            throws IOException, InterruptedException {
        if (!urlsVisitadas.add(normalizarUrl(urlDiretorio)) || urlsVisitadas.size() > LIMITE_DIRETORIOS) {
            return;
        }
        String html = cliente.buscarHtml(urlDiretorio);
        processarDocumento(Jsoup.parse(html), urlDiretorio, urlsVisitadas, encontrados, true);
    }

    private void processarDocumento(Document doc, String urlDiretorio, Set<String> urlsVisitadas,
                                    List<TrimestreRef> encontrados, boolean recursivo) {
        Elements links = doc.select("a[href]");
        for (Element link : links) {
            String href = link.attr("href");
            if (href == null || href.isBlank() || href.startsWith("?") || href.startsWith("#")) {
                continue;
            }

            String nome = extrairNome(href);
            if (nome.isBlank() || "Parent Directory".equalsIgnoreCase(link.text()) || "../".equals(href)) {
                continue;
            }

            if (nome.endsWith("/")) {
                if (recursivo) {
                    String urlSub = resolverUrl(urlDiretorio, nome);
                    try {
                        explorar(urlSub, urlsVisitadas, encontrados);
                    } catch (IOException | InterruptedException e) {
                        if (e instanceof InterruptedException) {
                            Thread.currentThread().interrupt();
                        }
                    }
                }
                continue;
            }

            if (PADRAO_ZIP.matcher(nome).matches()) {
                String urlZip = resolverUrl(urlDiretorio, nome);
                var ref = TrimestreRef.fromUrl(urlDiretorio, nome);
                encontrados.add(new TrimestreRef(ref.trimestre(), ref.ano(), urlZip, ref.nomeArquivo()));
            }
        }
    }

    private String resolverUrl(String base, String relativo) {
        if (relativo.startsWith("http://") || relativo.startsWith("https://")) {
            return relativo;
        }
        return URI.create(base.endsWith("/") ? base : base + "/").resolve(relativo).toString();
    }

    private String normalizarUrl(String url) {
        return url.endsWith("/") ? url : url + "/";
    }

    private String extrairNome(String href) {
        String limpo = href.contains("?") ? href.substring(0, href.indexOf('?')) : href;
        if (limpo.endsWith("/")) {
            return limpo;
        }
        int barra = limpo.lastIndexOf('/');
        return barra >= 0 ? limpo.substring(barra + 1) : limpo;
    }
}
