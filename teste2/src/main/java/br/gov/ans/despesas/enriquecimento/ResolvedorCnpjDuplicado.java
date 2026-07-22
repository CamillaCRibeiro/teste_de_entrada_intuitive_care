package br.gov.ans.despesas.enriquecimento;

import br.gov.ans.despesas.cadop.OperadoraCadop;

import java.util.ArrayList;
import java.util.List;

public class ResolvedorCnpjDuplicado {

    private int quantidadeAvisosDuplicado;

    public OperadoraCadop resolver(String cnpj, String razaoSocialConsolidado, List<OperadoraCadop> candidatos) {
        if (candidatos == null || candidatos.isEmpty()) {
            return null;
        }
        if (candidatos.size() == 1) {
            return candidatos.get(0);
        }
        String razaoNormalizada = NormalizadorRazaoSocial.normalizar(razaoSocialConsolidado);
        List<OperadoraCadop> matches = new ArrayList<>();
        for (OperadoraCadop candidato : candidatos) {
            if (NormalizadorRazaoSocial.normalizar(candidato.razaoSocial()).equals(razaoNormalizada)) {
                matches.add(candidato);
            }
        }
        if (matches.size() == 1) {
            return matches.get(0);
        }
        if (matches.size() > 1) {
            List<OperadoraCadop> exactos = matches.stream()
                    .filter(c -> c.razaoSocial().equalsIgnoreCase(razaoSocialConsolidado))
                    .toList();
            if (exactos.size() == 1) {
                return exactos.get(0);
            }
        }
        quantidadeAvisosDuplicado++;
        return candidatos.get(0);
    }

    public int quantidadeAvisosDuplicado() {
        return quantidadeAvisosDuplicado;
    }
}
