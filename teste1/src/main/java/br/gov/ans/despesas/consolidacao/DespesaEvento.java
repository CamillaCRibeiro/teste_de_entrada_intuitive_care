package br.gov.ans.despesas.consolidacao;

import java.math.BigDecimal;

public record DespesaEvento(
        String cnpj,
        String razaoSocial,
        int trimestre,
        int ano,
        BigDecimal valorDespesas
) {
}
