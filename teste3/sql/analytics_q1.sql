-- Query 1

USE despesas_ans;

WITH periodos AS (
    SELECT
        ano,
        trimestre,
        ROW_NUMBER() OVER (ORDER BY ano, trimestre) AS ordem,
        COUNT(*) OVER () AS total_periodos
    FROM (
        SELECT DISTINCT ano, trimestre
        FROM despesas_consolidadas
    ) p
),
primeiro_periodo AS (
    SELECT ano, trimestre
    FROM periodos
    WHERE ordem = 1
),
ultimo_periodo AS (
    SELECT ano, trimestre
    FROM periodos
    WHERE ordem = total_periodos
),
valores_extremos AS (
    SELECT
        dc.cnpj,
        MAX(CASE WHEN dc.ano = pp.ano AND dc.trimestre = pp.trimestre
                 THEN dc.valor_despesas END) AS valor_primeiro,
        MAX(CASE WHEN dc.ano = up.ano AND dc.trimestre = up.trimestre
                 THEN dc.valor_despesas END) AS valor_ultimo
    FROM despesas_consolidadas dc
    CROSS JOIN primeiro_periodo pp
    CROSS JOIN ultimo_periodo up
    GROUP BY dc.cnpj
),
crescimento AS (
    SELECT
        ve.cnpj,
        o.razao_social,
        pp.trimestre AS trimestre_primeiro,
        pp.ano AS ano_primeiro,
        up.trimestre AS trimestre_ultimo,
        up.ano AS ano_ultimo,
        ve.valor_primeiro,
        ve.valor_ultimo,
        ROUND(
            (ve.valor_ultimo - ve.valor_primeiro) / ve.valor_primeiro * 100,
            2
        ) AS crescimento_percentual
    FROM valores_extremos ve
    CROSS JOIN primeiro_periodo pp
    CROSS JOIN ultimo_periodo up
    INNER JOIN operadoras o ON o.cnpj = ve.cnpj
    WHERE ve.valor_primeiro IS NOT NULL
      AND ve.valor_ultimo IS NOT NULL
      AND ve.valor_primeiro > 0
)
SELECT
    cnpj,
    razao_social,
    CONCAT('T', trimestre_primeiro, '/', ano_primeiro) AS periodo_inicial,
    CONCAT('T', trimestre_ultimo, '/', ano_ultimo) AS periodo_final,
    valor_primeiro,
    valor_ultimo,
    crescimento_percentual
FROM crescimento
ORDER BY crescimento_percentual DESC
LIMIT 5;
