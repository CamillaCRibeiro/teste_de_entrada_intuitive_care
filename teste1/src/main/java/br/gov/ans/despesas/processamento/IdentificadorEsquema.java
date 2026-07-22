package br.gov.ans.despesas.processamento;

import br.gov.ans.despesas.util.LoggerAvisos;

import java.util.Map;
import java.util.Optional;

public class IdentificadorEsquema {

    private final DetectorDelimitador detectorDelimitador = new DetectorDelimitador();
    private final MapeadorColunas mapeadorColunas = new MapeadorColunas();
    private final Map<String, EsquemaArquivo> cache = new java.util.HashMap<>();

    public Optional<EsquemaArquivo> identificar(String linhaCabecalho) {
        if (linhaCabecalho == null || linhaCabecalho.isBlank()) {
            return Optional.empty();
        }

        char delimitador = detectorDelimitador.detectar(linhaCabecalho);
        String[] colunas = UtilitarioCsv.parseLinha(linhaCabecalho, delimitador);
        String fingerprint = MapeadorColunas.fingerprint(colunas);

        EsquemaArquivo cached = cache.get(fingerprint);
        if (cached != null) {
            return Optional.of(cached);
        }

        Map<CampoLogico, Integer> indices = mapeadorColunas.resolverIndices(colunas);
        if (!indices.containsKey(CampoLogico.REG_ANS)
                || !indices.containsKey(CampoLogico.DESCRICAO)
                || !indices.containsKey(CampoLogico.SALDO_INICIAL)
                || !indices.containsKey(CampoLogico.SALDO_FINAL)) {
            LoggerAvisos.erro("Esquema não identificado. Campos faltantes: " + camposFaltantes(indices));
            return Optional.empty();
        }

        EsquemaArquivo esquema = new EsquemaArquivo(
                delimitador,
                indices.get(CampoLogico.REG_ANS),
                indices.get(CampoLogico.DESCRICAO),
                indices.get(CampoLogico.SALDO_INICIAL),
                indices.get(CampoLogico.SALDO_FINAL),
                fingerprint
        );
        cache.put(fingerprint, esquema);
        return Optional.of(esquema);
    }

    public Optional<EsquemaArquivo> identificarColunas(String[] colunas) {
        if (colunas == null || colunas.length < 4) {
            return Optional.empty();
        }
        String fingerprint = MapeadorColunas.fingerprint(colunas);
        EsquemaArquivo cached = cache.get(fingerprint);
        if (cached != null) {
            return Optional.of(cached);
        }

        Map<CampoLogico, Integer> indices = mapeadorColunas.resolverIndices(colunas);
        if (!indices.containsKey(CampoLogico.REG_ANS)
                || !indices.containsKey(CampoLogico.DESCRICAO)
                || !indices.containsKey(CampoLogico.SALDO_INICIAL)
                || !indices.containsKey(CampoLogico.SALDO_FINAL)) {
            LoggerAvisos.erro("Esquema não identificado. Campos faltantes: " + camposFaltantes(indices));
            return Optional.empty();
        }

        EsquemaArquivo esquema = new EsquemaArquivo(
                ';',
                indices.get(CampoLogico.REG_ANS),
                indices.get(CampoLogico.DESCRICAO),
                indices.get(CampoLogico.SALDO_INICIAL),
                indices.get(CampoLogico.SALDO_FINAL),
                fingerprint
        );
        cache.put(fingerprint, esquema);
        return Optional.of(esquema);
    }

    public Optional<EsquemaArquivo> identificar(String[] cabecalhoColunas) {
        return identificarColunas(cabecalhoColunas);
    }

    private String camposFaltantes(Map<CampoLogico, Integer> indices) {
        StringBuilder sb = new StringBuilder();
        for (CampoLogico campo : CampoLogico.values()) {
            if (!indices.containsKey(campo)) {
                if (!sb.isEmpty()) {
                    sb.append(", ");
                }
                sb.append(campo.name());
            }
        }
        return sb.toString();
    }
}
