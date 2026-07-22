package br.gov.ans.despesas.processamento;

import java.text.Normalizer;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class MapeadorColunas {

    private static final Map<CampoLogico, List<String>> ALIASES = Map.of(
            CampoLogico.REG_ANS, List.of("REG_ANS", "REG ANS", "REGISTRO_OPERADORA", "REGISTRO_ANS"),
            CampoLogico.DESCRICAO, List.of("DESCRICAO", "DESCRIÇÃO", "CONTA"),
            CampoLogico.SALDO_INICIAL, List.of("VL_SALDO_INICIAL", "SALDO_INICIAL"),
            CampoLogico.SALDO_FINAL, List.of("VL_SALDO_FINAL", "SALDO_FINAL")
    );

    public Map<CampoLogico, Integer> resolverIndices(String[] cabecalho) {
        Map<CampoLogico, Integer> indices = new EnumMap<>(CampoLogico.class);
        for (int i = 0; i < cabecalho.length; i++) {
            String normalizado = normalizar(cabecalho[i]);
            for (var entry : ALIASES.entrySet()) {
                if (indices.containsKey(entry.getKey())) {
                    continue;
                }
                for (String alias : entry.getValue()) {
                    if (normalizado.equals(normalizar(alias))) {
                        indices.put(entry.getKey(), i);
                        break;
                    }
                }
            }
        }
        return indices;
    }

    public int contarAliasesReconhecidos(String[] cabecalho) {
        return resolverIndices(cabecalho).size();
    }

    public static String normalizar(String texto) {
        if (texto == null) {
            return "";
        }
        String limpo = texto.replace("\uFEFF", "");
        String semAcento = Normalizer.normalize(limpo, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
        return semAcento.toUpperCase().trim().replaceAll("\\s+", " ");
    }

    public static String fingerprint(String[] cabecalho) {
        StringBuilder sb = new StringBuilder();
        for (String col : cabecalho) {
            sb.append(normalizar(col)).append('|');
        }
        return sb.toString();
    }
}
