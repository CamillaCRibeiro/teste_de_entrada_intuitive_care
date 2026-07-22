package br.gov.ans.despesas.processamento;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class FiltroEventosSinistrosTest {

    @Test
    void deveAceitarDespesasComEventosSinistros() {
        assertTrue(FiltroEventosSinistros.aceita(
                "Despesas com Eventos / Sinistros na modalidade de pagamento"));
    }

    @Test
    void deveRejeitarLinhasSemDespesas() {
        assertTrue(!FiltroEventosSinistros.aceita(
                "Participação dos Beneficiários em Eventos/Sinistros Indenizados"));
    }
}
