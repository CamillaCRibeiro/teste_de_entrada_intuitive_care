package br.gov.ans.despesas.agregacao;

import br.gov.ans.despesas.enriquecimento.DespesaEnriquecida;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AgregadorDespesas {

    private static final MathContext MC = MathContext.DECIMAL128;
    private static final int ESCALA = 10;

    public List<DespesaAgregada> agregar(List<DespesaEnriquecida> despesas) {
        Map<ChaveGrupo, GrupoAcumulador> grupos = new HashMap<>();

        for (DespesaEnriquecida despesa : despesas) {
            ChaveGrupo grupo = new ChaveGrupo(despesa.razaoSocial(), despesa.uf());
            ChaveTrimestre trimestre = new ChaveTrimestre(despesa.trimestre(), despesa.ano());
            grupos.computeIfAbsent(grupo, k -> new GrupoAcumulador(
                    despesa.registroAns(),
                    despesa.modalidade()
            )).adicionar(trimestre, despesa.valorDespesas());
        }

        List<DespesaAgregada> resultado = new ArrayList<>();
        for (Map.Entry<ChaveGrupo, GrupoAcumulador> entry : grupos.entrySet()) {
            ChaveGrupo chave = entry.getKey();
            GrupoAcumulador acumulador = entry.getValue();
            List<BigDecimal> valoresTrimestre = new ArrayList<>(acumulador.valoresPorTrimestre().values());

            BigDecimal total = valoresTrimestre.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
            int n = valoresTrimestre.size();
            BigDecimal media = n == 0
                    ? BigDecimal.ZERO
                    : total.divide(BigDecimal.valueOf(n), ESCALA, RoundingMode.HALF_UP);
            BigDecimal desvio = calcularDesvioPadrao(valoresTrimestre, media, n);

            resultado.add(new DespesaAgregada(
                    chave.razaoSocial(),
                    acumulador.registroAns(),
                    acumulador.modalidade(),
                    chave.uf(),
                    total.setScale(2, RoundingMode.HALF_UP),
                    media.setScale(2, RoundingMode.HALF_UP),
                    desvio.setScale(2, RoundingMode.HALF_UP)
            ));
        }

        resultado.sort(Comparator
                .comparing(DespesaAgregada::totalDespesas, Comparator.reverseOrder())
                .thenComparing(DespesaAgregada::razaoSocial));

        return resultado;
    }

    private BigDecimal calcularDesvioPadrao(List<BigDecimal> valores, BigDecimal media, int n) {
        if (n <= 1) {
            return BigDecimal.ZERO;
        }
        BigDecimal somaQuadrados = BigDecimal.ZERO;
        for (BigDecimal valor : valores) {
            BigDecimal diff = valor.subtract(media, MC);
            somaQuadrados = somaQuadrados.add(diff.multiply(diff, MC), MC);
        }
        BigDecimal variancia = somaQuadrados.divide(BigDecimal.valueOf(n - 1L), MC);
        return variancia.sqrt(MC);
    }

    private record ChaveGrupo(String razaoSocial, String uf) {
    }

    private record ChaveTrimestre(int trimestre, int ano) {
    }

    private static final class GrupoAcumulador {
        private final String registroAns;
        private final String modalidade;
        private final Map<ChaveTrimestre, BigDecimal> valoresPorTrimestre = new HashMap<>();

        private GrupoAcumulador(String registroAns, String modalidade) {
            this.registroAns = registroAns;
            this.modalidade = modalidade;
        }

        private void adicionar(ChaveTrimestre trimestre, BigDecimal valor) {
            valoresPorTrimestre.merge(trimestre, valor, BigDecimal::add);
        }

        private String registroAns() {
            return registroAns;
        }

        private String modalidade() {
            return modalidade;
        }

        private Map<ChaveTrimestre, BigDecimal> valoresPorTrimestre() {
            return valoresPorTrimestre;
        }
    }
}
