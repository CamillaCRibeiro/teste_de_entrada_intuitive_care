package br.gov.ans.despesas.processamento;

public class DetectorDelimitador {

    private static final char[] CANDIDATOS = {';', ',', '\t'};
    private final MapeadorColunas mapeadorColunas = new MapeadorColunas();

    public char detectar(String linhaCabecalho) {
        char melhor = ';';
        int melhorScore = -1;

        for (char delimitador : CANDIDATOS) {
            String[] colunas = UtilitarioCsv.parseLinha(linhaCabecalho, delimitador);
            if (colunas.length < 4) {
                continue;
            }
            int score = mapeadorColunas.contarAliasesReconhecidos(colunas);
            if (score > melhorScore) {
                melhorScore = score;
                melhor = delimitador;
            }
        }
        return melhor;
    }
}
