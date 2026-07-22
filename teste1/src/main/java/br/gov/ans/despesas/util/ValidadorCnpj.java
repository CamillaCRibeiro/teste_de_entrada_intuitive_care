package br.gov.ans.despesas.util;

/**
 * Validação de CNPJ numérico e alfanumérico (IN RFB 2.119/2022, alterada pela 2.229/2024).
 * Conversão de caracteres via ASCII − 48; dígitos verificadores por módulo 11.
 */
public final class ValidadorCnpj {

    private static final int[] PESOS_PRIMEIRO_DV = {5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2};
    private static final int[] PESOS_SEGUNDO_DV = {6, 5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2};

    private ValidadorCnpj() {
    }

    /** Remove máscara (./-) e aspas; preserva letras A–Z; retorna maiúsculas. */
    public static String normalizar(String cnpj) {
        if (cnpj == null) {
            return "";
        }
        return cnpj.replace("\"", "")
                .replaceAll("[./\\-]", "")
                .trim()
                .toUpperCase();
    }

    public static boolean valido(String cnpj) {
        String normalizado = normalizar(cnpj);
        if (normalizado.length() != 14) {
            return false;
        }
        if (!normalizado.substring(0, 12).matches("[0-9A-Z]{12}")) {
            return false;
        }
        if (!normalizado.substring(12).matches("\\d{2}")) {
            return false;
        }
        int dv1 = calcularDigito(normalizado.substring(0, 12), PESOS_PRIMEIRO_DV);
        int dv2 = calcularDigito(normalizado.substring(0, 12) + dv1, PESOS_SEGUNDO_DV);
        return normalizado.charAt(12) == (char) ('0' + dv1)
                && normalizado.charAt(13) == (char) ('0' + dv2);
    }

    private static int calcularDigito(String base, int[] pesos) {
        int soma = 0;
        for (int i = 0; i < base.length(); i++) {
            soma += (base.charAt(i) - 48) * pesos[i];
        }
        int resto = soma % 11;
        return resto < 2 ? 0 : 11 - resto;
    }
}
