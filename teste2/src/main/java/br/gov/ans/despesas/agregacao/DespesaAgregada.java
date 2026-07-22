package br.gov.ans.despesas.agregacao;

import java.math.BigDecimal;

public record DespesaAgregada(
        String razaoSocial,
        String registroAns,
        String modalidade,
        String uf,
        BigDecimal totalDespesas,
        BigDecimal mediaDespesasPorTrimestre,
        BigDecimal desvioPadraoDespesas
) {
}
