package br.gov.ans.despesas.processamento;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ConversorNumericoTest {

    @Test
    void deveParsearDecimalBrComVirgula() {
        assertEquals(new BigDecimal("7500.50"), ConversorNumerico.parse("7500,50"));
        assertEquals(new BigDecimal("5000.00"), ConversorNumerico.parse("5000,00"));
    }

    @Test
    void deveParsearMilharBrComPontoEVirgula() {
        assertEquals(new BigDecimal("26017849.41"), ConversorNumerico.parse("26.017.849,41"));
        assertEquals(new BigDecimal("1234.56"), ConversorNumerico.parse("1.234,56"));
    }

    @Test
    void deveParsearInteiroComSeparadorDeMilharBr() {
        assertEquals(new BigDecimal("3200"), ConversorNumerico.parse("3.200"));
        assertEquals(new BigDecimal("5000"), ConversorNumerico.parse("5.000"));
    }

    @Test
    void deveParsearDecimalComPonto() {
        assertEquals(new BigDecimal("1234.56"), ConversorNumerico.parse("1234.56"));
    }

    @Test
    void deveParsearNegativo() {
        assertEquals(new BigDecimal("-100.50"), ConversorNumerico.parse("-100,50"));
    }

    @Test
    void deveRetornarZeroParaVazioOuInvalido() {
        assertEquals(BigDecimal.ZERO, ConversorNumerico.parse(""));
        assertEquals(BigDecimal.ZERO, ConversorNumerico.parse("abc"));
    }
}
