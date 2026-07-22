package br.gov.ans.despesas.processamento;

public record EsquemaArquivo(
        char delimitador,
        int indiceRegAns,
        int indiceDescricao,
        int indiceSaldoInicial,
        int indiceSaldoFinal,
        String fingerprint
) {
}
