package br.gov.ans.despesas.enriquecimento;

import br.gov.ans.despesas.cadop.OperadoraCadop;
import br.gov.ans.despesas.consolidacao.DespesaEvento;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class EnriquecedorCadop {

    private final ResolvedorCnpjDuplicado resolvedor = new ResolvedorCnpjDuplicado();
    private int semMatch;

    public ResultadoEnriquecimento enriquecer(
            List<DespesaEvento> despesas,
            Map<String, List<OperadoraCadop>> cadopPorCnpj
    ) {
        List<DespesaEnriquecida> enriquecidas = new ArrayList<>();
        semMatch = 0;

        for (DespesaEvento despesa : despesas) {
            List<OperadoraCadop> candidatos = cadopPorCnpj.get(despesa.cnpj());
            if (candidatos == null || candidatos.isEmpty()) {
                semMatch++;
                continue;
            }
            OperadoraCadop escolhida = resolvedor.resolver(despesa.cnpj(), despesa.razaoSocial(), candidatos);
            if (escolhida == null) {
                semMatch++;
                continue;
            }
            enriquecidas.add(DespesaEnriquecida.de(
                    despesa,
                    escolhida.regAns(),
                    escolhida.modalidade(),
                    escolhida.uf()
            ));
        }

        return new ResultadoEnriquecimento(
                enriquecidas,
                semMatch,
                resolvedor.quantidadeAvisosDuplicado()
        );
    }

    public record ResultadoEnriquecimento(
            List<DespesaEnriquecida> despesas,
            int semMatchCadop,
            int avisosCnpjDuplicado
    ) {
    }
}
