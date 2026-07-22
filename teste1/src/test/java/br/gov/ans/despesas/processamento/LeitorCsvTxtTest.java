package br.gov.ans.despesas.processamento;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LeitorCsvTxtTest {

    @Test
    void deveFiltrarEventosSinistrosDoTemplateTxt() throws Exception {
        Path arquivo = Path.of("src/test/resources/templates/despesa_exemplo.txt");
        LeitorCsvTxt leitor = new LeitorCsvTxt();
        List<String> regs = new ArrayList<>();
        List<BigDecimal> valores = new ArrayList<>();

        leitor.processar(arquivo, (regAns, valor) -> {
            regs.add(regAns);
            valores.add(valor);
        });

        assertEquals(2, regs.size());
        assertTrue(regs.contains("123456"));
        assertTrue(regs.contains("654321"));
        assertEquals(new BigDecimal("2500.50"), valores.get(0));
        assertEquals(new BigDecimal("150.75"), valores.get(1));
    }
}
