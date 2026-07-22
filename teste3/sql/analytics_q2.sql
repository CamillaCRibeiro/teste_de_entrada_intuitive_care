-- Query 2

USE despesas_ans;

WITH despesas_por_uf AS (
    SELECT
        o.uf,
        SUM(dc.valor_despesas) AS total_despesas_uf,
        COUNT(DISTINCT dc.cnpj) AS qtd_operadoras,
        ROUND(
            SUM(dc.valor_despesas) / COUNT(DISTINCT dc.cnpj),
            2
        ) AS media_por_operadora
    FROM despesas_consolidadas dc
    INNER JOIN operadoras o ON o.cnpj = dc.cnpj
    GROUP BY o.uf
)
SELECT
    uf,
    total_despesas_uf,
    qtd_operadoras,
    media_por_operadora
FROM despesas_por_uf
ORDER BY total_despesas_uf DESC
LIMIT 5;
