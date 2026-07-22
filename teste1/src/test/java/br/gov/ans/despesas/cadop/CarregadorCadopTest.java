package br.gov.ans.despesas.cadop;

import org.junit.jupiter.api.Test;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CarregadorCadopTest {

    @Test
    void deveCarregarCadopRealBaixado() throws Exception {
        Path cadop = Path.of("target/temp/Relatorio_cadop.csv");
        if (!cadop.toFile().exists()) {
            return;
        }
        var map = new CarregadorCadop().carregar(cadop);
        assertTrue(map.size() > 100);
        assertNotNull(map.get("351202"));
        assertEquals("45232246000127", map.get("351202").cnpj());
    }
}
