package br.gov.ans.despesas.busca;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DescobridorTrimestresTest {

    @Test
    void deveSelecionarTresTrimestresMaisRecentes() {
        String html = """
                <html><body>
                <a href="2024/1T2024.zip">1T2024.zip</a>
                <a href="2025/3T2025.zip">3T2025.zip</a>
                <a href="2025/4T2025.zip">4T2025.zip</a>
                <a href="2026/1T2026.zip">1T2026.zip</a>
                </body></html>
                """;
        ClienteHttpAns cliente = new ClienteHttpAns("https://exemplo.gov.br/");
        DescobridorTrimestres descobridor = new DescobridorTrimestres(cliente, "https://exemplo.gov.br/demo/");
        List<TrimestreRef> todos = descobridor.parsearHtml(html, "https://exemplo.gov.br/demo/2025/");

        List<TrimestreRef> ordenados = todos.stream()
                .sorted(java.util.Comparator.comparingInt(TrimestreRef::ano).reversed()
                        .thenComparing(java.util.Comparator.comparingInt(TrimestreRef::trimestre).reversed()))
                .limit(3)
                .toList();

        assertEquals(3, ordenados.size());
        assertEquals(2026, ordenados.get(0).ano());
        assertEquals(1, ordenados.get(0).trimestre());
        assertEquals(2025, ordenados.get(1).ano());
        assertEquals(4, ordenados.get(1).trimestre());
        assertEquals(2025, ordenados.get(2).ano());
        assertEquals(3, ordenados.get(2).trimestre());
    }
}
