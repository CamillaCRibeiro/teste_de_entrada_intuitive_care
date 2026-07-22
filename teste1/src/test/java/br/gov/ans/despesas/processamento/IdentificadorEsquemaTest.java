package br.gov.ans.despesas.processamento;

import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class IdentificadorEsquemaTest {

    private final IdentificadorEsquema identificador = new IdentificadorEsquema();

    @Test
    void deveResolverAliasesComAcentoEColunasReordenadas() {
        String[] cabecalho = {"VL_SALDO_FINAL", "DESCRIÇÃO", "VL_SALDO_INICIAL", "REGISTRO_ANS"};
        Optional<EsquemaArquivo> esquema = identificador.identificarColunas(cabecalho);

        assertTrue(esquema.isPresent());
        assertEquals(3, esquema.get().indiceRegAns());
        assertEquals(1, esquema.get().indiceDescricao());
        assertEquals(2, esquema.get().indiceSaldoInicial());
        assertEquals(0, esquema.get().indiceSaldoFinal());
    }

    @Test
    void deveReutilizarCachePorFingerprint() {
        String linha = "REG_ANS;DESCRICAO;VL_SALDO_INICIAL;VL_SALDO_FINAL";
        EsquemaArquivo primeiro = identificador.identificar(linha).orElseThrow();
        EsquemaArquivo segundo = identificador.identificar(linha).orElseThrow();
        assertEquals(primeiro.fingerprint(), segundo.fingerprint());
    }
}
