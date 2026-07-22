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
        if (limpo.contains(",") && limpo.contains(".")) {
            limpo = limpo.replace(".", "").replace(",", ".");
        } else if (limpo.contains(",")) {
            limpo = limpo.replace(",", ".");
        }
        try {
            return new BigDecimal(limpo);
        } catch (NumberFormatException e) {
            return BigDecimal.ZERO;
        }
    }
}
