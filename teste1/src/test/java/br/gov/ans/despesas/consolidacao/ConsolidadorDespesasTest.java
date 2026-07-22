package br.gov.ans.despesas.consolidacao;

import br.gov.ans.despesas.cadop.CarregadorCadop;
import br.gov.ans.despesas.cadop.OperadoraCadop;
import br.gov.ans.despesas.util.LoggerAvisos;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ConsolidadorDespesasTest {

    @TempDir
    Path tempDir;

    @BeforeEach
    void limparAvisos() {
        LoggerAvisos.limpar();
    }

    @Test
    void deveEnriquecerComCadopAtivo() throws Exception {
        Path cadopArquivo = Path.of("src/test/resources/cadop/relatorio_cadop_minimo.csv");
        Map<String, OperadoraCadop> cadopAtivas = new CarregadorCadop().carregar(cadopArquivo);
        Path csv = tempDir.resolve("consolidado.csv");

        try (ConsolidadorDespesas consolidador = new ConsolidadorDespesas(csv, cadopAtivas)) {
            consolidador.abrir(true);
            consolidador.registrar("123456", new BigDecimal("100"), 4, 2025);
        }

        List<String> linhas = Files.readAllLines(csv);
        assertEquals(2, linhas.size());
        assertTrue(linhas.get(1).contains("80653975000158"));
        assertTrue(linhas.get(1).contains("OPERADORA TESTE A"));
    }

    @Test
    void deveMarcarOperadoraCanceladaSemListarNoLog() throws Exception {
        Path cadopAtivas = Path.of("src/test/resources/cadop/relatorio_cadop_minimo.csv");
        var ativas = new CarregadorCadop().carregar(cadopAtivas);
        Path csv = tempDir.resolve("consolidado.csv");

        try (ConsolidadorDespesas consolidador = new ConsolidadorDespesas(csv, ativas)) {
            consolidador.abrir(true);
            consolidador.registrar("363189", new BigDecimal("602533.43"), 1, 2026);
            consolidador.registrar("363189", new BigDecimal("100"), 4, 2025);
            assertEquals(1, consolidador.quantidadeOperadorasCanceladas());
        }

        List<String> linhas = Files.readAllLines(csv);
        assertEquals(3, linhas.size());
        assertTrue(linhas.get(1).startsWith(",Operadora Cancelada REG 363189"));
        assertFalse(LoggerAvisos.avisosRegistrados().stream()
                .anyMatch(a -> a.contains("363189")));
    }

    @Test
    void deveMarcarComoCanceladaQuandoAusenteNoCadopAtivo() throws Exception {
        Path cadopArquivo = Path.of("src/test/resources/cadop/relatorio_cadop_minimo.csv");
        Map<String, OperadoraCadop> cadopAtivas = new CarregadorCadop().carregar(cadopArquivo);
        Path csv = tempDir.resolve("consolidado.csv");

        try (ConsolidadorDespesas consolidador = new ConsolidadorDespesas(csv, cadopAtivas)) {
            consolidador.abrir(true);
            consolidador.registrar("000000", new BigDecimal("-5"), 4, 2025);
            assertEquals(1, consolidador.quantidadeOperadorasCanceladas());
        }

        List<String> linhas = Files.readAllLines(csv);
        assertEquals(2, linhas.size());
        assertTrue(linhas.get(1).contains("Operadora Cancelada REG 000000"));
        assertTrue(linhas.get(1).endsWith("-5"));
    }
}
