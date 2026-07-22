package br.gov.ans.despesas.processamento;

import java.math.BigDecimal;

@FunctionalInterface
public interface ConsumidorDespesa {

    void aceitar(String regAns, BigDecimal valorDespesas) throws Exception;
}
