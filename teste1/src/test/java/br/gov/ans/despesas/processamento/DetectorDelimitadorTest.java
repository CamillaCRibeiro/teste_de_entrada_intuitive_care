package br.gov.ans.despesas.processamento;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DetectorDelimitadorTest {

    private final DetectorDelimitador detector = new DetectorDelimitador();

    @Test
    void deveDetectarPontoEVirgula() {
        String cabecalho = "REG_ANS;DESCRICAO;VL_SALDO_INICIAL;VL_SALDO_FINAL";
        assertEquals(';', detector.detectar(cabecalho));
    }

    @Test
    void deveDetectarVirgula() {
        String cabecalho = "REG_ANS,DESCRICAO,VL_SALDO_INICIAL,VL_SALDO_FINAL";
        assertEquals(',', detector.detectar(cabecalho));
    }

    @Test
    void deveDetectarTab() {
        String cabecalho = "REG_ANS\tDESCRICAO\tVL_SALDO_INICIAL\tVL_SALDO_FINAL";
        assertEquals('\t', detector.detectar(cabecalho));
    }
}
