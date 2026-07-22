package br.gov.ans.despesas.consolidacao;

import br.gov.ans.despesas.cadop.OperadoraCadop;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class ResolvedorInconsistencias {

    private static final String PREFIXO_CANCELADA = "Operadora Cancelada REG ";

    private final Set<String> operadorasCanceladas = new HashSet<>();

    public DespesaEvento resolver(String regAns, BigDecimal valorDespesas, int trimestre, int ano,
                                  Map<String, OperadoraCadop> cadopAtivas) {
        OperadoraCadop operadora = cadopAtivas.get(regAns);
        if (operadora != null) {
            String cnpj = operadora.cnpj() != null ? operadora.cnpj() : "";
            String razaoSocial = operadora.razaoSocial() != null ? operadora.razaoSocial() : "";
            return new DespesaEvento(cnpj, razaoSocial, trimestre, ano, valorDespesas);
        }

        operadorasCanceladas.add(regAns);
        return new DespesaEvento("", PREFIXO_CANCELADA + regAns, trimestre, ano, valorDespesas);
    }

    public int quantidadeOperadorasCanceladas() {
        return operadorasCanceladas.size();
    }
}
