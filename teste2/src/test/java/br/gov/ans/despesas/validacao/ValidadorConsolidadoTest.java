package br.gov.ans.despesas.validacao;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ValidadorConsolidadoTest {

    @TempDir
    Path tempDir;

    @Test
    void deveAceitarZeroEPositivosERejeitarNegativosECanceladas() throws Exception {
        Path csv = tempDir.resolve("consolidado.csv");
        Files.writeString(csv, """
                CNPJ,RazaoSocial,Trimestre,Ano,ValorDespesas
                80653975000158,UNIMED TESTE,1,2026,100.50
                80653975000158,UNIMED TESTE,2,2026,0
                80653975000158,UNIMED TESTE,3,2026,-10
                ,Operadora Cancelada REG 123456,1,2026,500
                """);

        ResultadoValidacao resultado = new ValidadorConsolidado().validar(csv);

        assertEquals(1, resultado.operadorasCanceladasExcluidas());
        assertEquals(1, resultado.valorNegativoRejeitadas());
        assertEquals(2, resultado.despesasValidas().size());
        assertTrue(resultado.despesasValidas().stream()
                .anyMatch(d -> d.valorDespesas().compareTo(BigDecimal.ZERO) == 0));
    }
}
