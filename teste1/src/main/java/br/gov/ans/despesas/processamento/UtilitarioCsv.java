package br.gov.ans.despesas.processamento;

import java.util.ArrayList;
import java.util.List;

public final class UtilitarioCsv {

    private UtilitarioCsv() {
    }

    public static String[] parseLinha(String linha, char delimitador) {
        List<String> campos = new ArrayList<>();
        StringBuilder atual = new StringBuilder();
        boolean entreAspas = false;

        for (int i = 0; i < linha.length(); i++) {
            char c = linha.charAt(i);
            if (c == '"') {
                entreAspas = !entreAspas;
            } else if (c == delimitador && !entreAspas) {
                campos.add(limparCampo(atual.toString()));
                atual.setLength(0);
            } else {
                atual.append(c);
            }
        }
        campos.add(limparCampo(atual.toString()));
        return campos.toArray(new String[0]);
    }

    private static String limparCampo(String valor) {
        return valor.trim();
    }
}
