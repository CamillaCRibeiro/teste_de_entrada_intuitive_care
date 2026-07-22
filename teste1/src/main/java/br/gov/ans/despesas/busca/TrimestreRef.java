package br.gov.ans.despesas.busca;

import java.util.regex.Pattern;

public record TrimestreRef(int trimestre, int ano, String urlDownload, String nomeArquivo) {

    private static final Pattern PADRAO = Pattern.compile("([1-4])T(\\d{4})\\.zip", Pattern.CASE_INSENSITIVE);

    public static TrimestreRef fromUrl(String urlDiretorio, String nomeArquivo) {
        var matcher = PADRAO.matcher(nomeArquivo);
        if (!matcher.matches()) {
            throw new IllegalArgumentException("Nome de arquivo de trimestre inválido: " + nomeArquivo);
        }
        int trimestre = Integer.parseInt(matcher.group(1));
        int ano = Integer.parseInt(matcher.group(2));
        String base = urlDiretorio.endsWith("/") ? urlDiretorio : urlDiretorio + "/";
        return new TrimestreRef(trimestre, ano, base + nomeArquivo, nomeArquivo);
    }
}
