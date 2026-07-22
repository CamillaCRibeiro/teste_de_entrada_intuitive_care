package br.gov.ans.despesas.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ValidadorCnpjTest {

    @Test
    void deveNormalizarRemovendoMascaraEPreservandoLetras() {
        assertEquals("80653975000158", ValidadorCnpj.normalizar("80.653.975/0001-58"));
        assertEquals("12ABC34501DE35", ValidadorCnpj.normalizar("12.ABC.345/01DE-35"));
    }

    @Test
    void deveValidarCnpjNumericoComOuSemMascara() {
        assertTrue(ValidadorCnpj.valido("80653975000158"));
        assertTrue(ValidadorCnpj.valido("80.653.975/0001-58"));
        assertTrue(ValidadorCnpj.valido("45232246000127"));
    }

    @Test
    void deveValidarCnpjAlfanumericoOficial() {
        // Exemplo da Receita Federal (FAQ CNPJ alfanumérico): 12.ABC.345/01DE-35
        assertTrue(ValidadorCnpj.valido("12ABC34501DE35"));
        assertTrue(ValidadorCnpj.valido("12.ABC.345/01DE-35"));
    }

    @Test
    void deveRejeitarCnpjInvalido() {
        assertFalse(ValidadorCnpj.valido(""));
        assertFalse(ValidadorCnpj.valido("123"));
        assertFalse(ValidadorCnpj.valido("80653975000159"));
        assertFalse(ValidadorCnpj.valido("12ABC34501DE00"));
    }
}
