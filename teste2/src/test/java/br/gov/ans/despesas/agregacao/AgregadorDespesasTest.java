package br.gov.ans.despesas.agregacao;

import br.gov.ans.despesas.enriquecimento.DespesaEnriquecida;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AgregadorDespesasTest {

    @Test
    void deveCalcularTotalMediaDesvioEOrdenar() {
        List<DespesaEnriquecida> despesas = List.of(
                new DespesaEnriquecida("1", "OPERADORA A", 1, 2026, new BigDecimal("100"),
                        "1", "Medica", "SP"),
                new DespesaEnriquecida("1", "OPERADORA A", 2, 2026, new BigDecimal("200"),
                        "1", "Medica", "SP"),
                new DespesaEnriquecida("1", "OPERADORA A", 3, 2026, new BigDecimal("300"),
                        "1", "Medica", "SP"),
                new DespesaEnriquecida("2", "OPERADORA B", 1, 2026, new BigDecimal("1000"),
                        "2", "Medica", "RJ")
        );

        List<DespesaAgregada> agregadas = new AgregadorDespesas().agregar(despesas);

        assertEquals(2, agregadas.size());
        assertEquals("OPERADORA B", agregadas.get(0).razaoSocial());
        assertEquals(new BigDecimal("1000.00"), agregadas.get(0).totalDespesas());

        DespesaAgregada operadoraA = agregadas.get(1);
        assertEquals("1", operadoraA.registroAns());
        assertEquals("Medica", operadoraA.modalidade());
        assertEquals(new BigDecimal("600.00"), operadoraA.totalDespesas());
        assertEquals(new BigDecimal("200.00"), operadoraA.mediaDespesasPorTrimestre());
        assertEquals(new BigDecimal("100.00"), operadoraA.desvioPadraoDespesas());
    }

    @Test
    void devePreservarRegistroAnsEModalidadeDoPrimeiroRegistroDoGrupo() {
        List<DespesaEnriquecida> despesas = List.of(
                new DespesaEnriquecida("1", "OPERADORA D", 1, 2026, new BigDecimal("100"),
                        "REG-PRIMEIRO", "Odontologica", "SP"),
                new DespesaEnriquecida("1", "OPERADORA D", 2, 2026, new BigDecimal("200"),
                        "REG-SEGUNDO", "Medica", "SP")
        );

        DespesaAgregada agregada = new AgregadorDespesas().agregar(despesas).get(0);

        assertEquals("REG-PRIMEIRO", agregada.registroAns());
        assertEquals("Odontologica", agregada.modalidade());
    }

    @Test
    void deveRetornarDesvioZeroComUmTrimestre() {
        List<DespesaEnriquecida> despesas = List.of(
                new DespesaEnriquecida("1", "OPERADORA C", 1, 2026, new BigDecimal("50"),
                        "1", "Medica", "MG")
        );
        List<DespesaAgregada> agregadas = new AgregadorDespesas().agregar(despesas);
        assertEquals(BigDecimal.ZERO.setScale(2), agregadas.get(0).desvioPadraoDespesas());
    }
}
