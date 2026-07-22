package br.gov.ans.despesas.validacao;

import br.gov.ans.despesas.consolidacao.DespesaEvento;

import java.util.List;

public record ResultadoValidacao(
        List<DespesaEvento> despesasValidas,
        int operadorasCanceladasExcluidas,
        int cnpjInvalidoRejeitadas,
        int valorNegativoRejeitadas,
        int razaoSocialVaziaRejeitadas
) {
}
