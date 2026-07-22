package br.gov.ans.despesas.enriquecimento;

public final class NormalizadorRazaoSocial {

    private NormalizadorRazaoSocial() {
    }

    public static String normalizar(String texto) {
        if (texto == null) {
            return "";
        }
        String limpo = texto.replace("\uFEFF", "");
        String semAcento = java.text.Normalizer.normalize(limpo, java.text.Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
        return semAcento.toUpperCase().trim().replaceAll("\\s+", " ");
    }
}
