package br.gov.ans.despesas.enriquecimento;

import br.gov.ans.despesas.cadop.CarregadorCadop;
import br.gov.ans.despesas.cadop.OperadoraCadop;
import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ResolvedorCnpjDuplicadoTest {

    private final ResolvedorCnpjDuplicado resolvedor = new ResolvedorCnpjDuplicado();

    @Test
    void deveRetornarUnicoCandidatoQuandoCnpjNaoDuplicado() {
        OperadoraCadop unica = new OperadoraCadop("1", "80653975000158", "UNIMED", "", "SP");
        OperadoraCadop escolhida = resolvedor.resolver("80653975000158", "QUALQUER", List.of(unica));
        assertEquals("1", escolhida.regAns());
    }

    @Test
    void deveEscolherPorNormalizacaoDeAcento() throws Exception {
        Map<String, List<OperadoraCadop>> indice = carregar("relatorio_cadop_duplicado_acento.csv");
        List<OperadoraCadop> candidatos = indice.get("08543312000153");
        OperadoraCadop escolhida = resolvedor.resolver(
                "08543312000153",
                "ADMISA ASSISTÊNCIA ODONTOLOGICA LTDA",
                candidatos
        );
        assertEquals("418471", escolhida.regAns());
    }

    @Test
    void deveUsarFallbackQuandoRazoesRealmenteDiferentes() throws Exception {
        Map<String, List<OperadoraCadop>> indice = carregar("relatorio_cadop_duplicado_ambiguo.csv");
        List<OperadoraCadop> candidatos = indice.get("06258813000162");
        OperadoraCadop escolhida = resolvedor.resolver(
                "06258813000162",
                "EMPRESA DESCONHECIDA LTDA",
                candidatos
        );
        assertEquals("416975", escolhida.regAns());
        assertEquals(1, resolvedor.quantidadeAvisosDuplicado());
    }

    @Test
    void deveEscolherPorRazaoSocialQuandoMatchUnico() throws Exception {
        Map<String, List<OperadoraCadop>> indice = carregar("relatorio_cadop_minimo.csv");
        List<OperadoraCadop> candidatos = indice.get("11111111000111");
        OperadoraCadop escolhida = resolvedor.resolver(
                "11111111000111",
                "OPERADORA TESTE A",
                candidatos
        );
        assertEquals("123456", escolhida.regAns());
    }

    private Map<String, List<OperadoraCadop>> carregar(String fixture) throws Exception {
        Path arquivo = Path.of("src/test/resources/cadop/" + fixture);
        return new CarregadorCadop().carregarIndicePorCnpj(arquivo);
    }
}
