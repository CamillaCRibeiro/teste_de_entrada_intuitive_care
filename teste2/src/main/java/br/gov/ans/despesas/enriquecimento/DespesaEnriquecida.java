package br.gov.ans.despesas.enriquecimento;

import br.gov.ans.despesas.consolidacao.DespesaEvento;

import java.math.BigDecimal;

public record DespesaEnriquecida(
        String cnpj,
        String razaoSocial,
        int trimestre,
        int ano,
        BigDecimal valorDespesas,
        String registroAns,
        String modalidade,
        String uf
) {

    public static DespesaEnriquecida de(DespesaEvento despesa, String registroAns, String modalidade, String uf) {
        return new DespesaEnriquecida(
                despesa.cnpj(),
                despesa.razaoSocial(),
                despesa.trimestre(),
                despesa.ano(),
                despesa.valorDespesas(),
                registroAns,
                modalidade,
                uf
        );
    }
}
