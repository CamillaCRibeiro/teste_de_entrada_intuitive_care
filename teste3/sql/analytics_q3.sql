-- Query 3

USE despesas_ans;

WITH media_geral AS (
    SELECT AVG(valor_despesas) AS media
    FROM despesas_consolidadas
),
trimestres_acima AS (
    SELECT
        dc.cnpj,
        dc.ano,
        dc.trimestre
    FROM despesas_consolidadas dc
    CROSS JOIN media_geral mg
    WHERE dc.valor_despesas > mg.media
),
operadoras_qualificadas AS (
    SELECT cnpj
    FROM trimestres_acima
    GROUP BY cnpj
    HAVING COUNT(*) >= 2
)
SELECT COUNT(*) AS total_operadoras
FROM operadoras_qualificadas;
