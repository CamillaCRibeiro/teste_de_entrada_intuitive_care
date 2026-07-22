package br.gov.ans.despesas.processamento;

import java.math.BigDecimal;

public final class ConversorNumerico {

    private ConversorNumerico() {
    }

    public static BigDecimal parse(String valor) {
        if (valor == null || valor.isBlank()) {
            return BigDecimal.ZERO;
        }
        String limpo = valor.trim().replace("\"", "");
        boolean negativo = limpo.startsWith("-");
        if (negativo) {
            limpo = limpo.substring(1).trim();
        }

        if (limpo.contains(",")) {
            limpo = limpo.replace(".", "").replace(",", ".");
        } else if (limpo.contains(".") && usaPontoComoMilhar(limpo)) {
            limpo = limpo.replace(".", "");
        }

        if (negativo) {
            limpo = "-" + limpo;
        }
        try {
            return new BigDecimal(limpo);
        } catch (NumberFormatException e) {
            return BigDecimal.ZERO;
        }
    }

    /** Ex.: 3.200, 26.017.849 — não confundir com decimal 1234.56 */
    private static boolean usaPontoComoMilhar(String valor) {
        String[] partes = valor.split("\\.");
        if (partes.length < 2) {
            return false;
        }
        if (!partes[0].matches("\\d{1,3}")) {
            return false;
        }
        for (int i = 1; i < partes.length; i++) {
            if (!partes[i].matches("\\d{3}")) {
                return false;
            }
        }
        return true;
    }
}
