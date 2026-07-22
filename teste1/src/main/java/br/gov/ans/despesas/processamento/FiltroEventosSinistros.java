package br.gov.ans.despesas.processamento;

public final class FiltroEventosSinistros {

    private FiltroEventosSinistros() {
    }

    public static boolean aceita(String descricao) {
        if (descricao == null || descricao.isBlank()) {
            return false;
        }
        String normalizada = MapeadorColunas.normalizar(descricao)
                .replace(" / ", "/")
                .replace("/ ", "/")
                .replace(" /", "/");
        return normalizada.contains("DESPESAS")
                && normalizada.contains("EVENTOS")
                && normalizada.contains("SINISTROS");
    }
}
