package br.gov.ans.despesas.validacao;

import java.util.regex.Pattern;

public class FiltroOperadoraCancelada {

    private static final Pattern PADRAO = Pattern.compile("Operadora Cancelada\\s+REG\\s+\\d+");

    private int excluidas;

    public boolean deveExcluir(String razaoSocial) {
        if (razaoSocial != null && PADRAO.matcher(razaoSocial).find()) {
            excluidas++;
            return true;
        }
        return false;
    }

    public int quantidadeExcluidas() {
        return excluidas;
    }
}
