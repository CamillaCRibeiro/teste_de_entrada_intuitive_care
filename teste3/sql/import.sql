-- Teste 3 — Importação de CSVs (MySQL 8.0+ / MariaDB 10.4+)
-- Requer: mysql --local-infile=1
-- Ajuste os caminhos abaixo se necessário (barras / no Windows)

USE despesas_ans;

-- Pré-requisito: tabelas finais vazias — rode sql/ddl.sql antes (DROP + CREATE).
-- Staging é truncada a cada bloco abaixo (LOAD DATA acrescenta linhas; staging não tem UNIQUE).

-- ===========================================================================
-- 1. CADOP → operadoras
-- ===========================================================================

TRUNCATE TABLE staging_cadop;

LOAD DATA LOCAL INFILE 'C:/Users/Camilluska/Desktop/testeic/teste3/resources/Relatorio_cadop.csv'
INTO TABLE staging_cadop
CHARACTER SET utf8mb4
FIELDS TERMINATED BY ';'
OPTIONALLY ENCLOSED BY '"'
LINES TERMINATED BY '\n'
IGNORE 1 ROWS
(registro_operadora, cnpj, razao_social, nome_fantasia, modalidade,
 logradouro, numero, complemento, bairro, cidade, uf, cep, ddd, telefone,
 fax, endereco_eletronico, representante, cargo_representante,
 regiao_de_comercializacao, data_registro_ans);

INSERT INTO operadoras (
    registro_ans,
    cnpj,
    razao_social,
    modalidade,
    uf,
    data_registro_ans
)
SELECT
    TRIM(registro_operadora),
    REGEXP_REPLACE(UPPER(TRIM(cnpj)), '[^0-9A-Z]', ''),
    TRIM(razao_social),
    NULLIF(TRIM(modalidade), ''),
    UPPER(TRIM(uf)),
    CASE
        WHEN STR_TO_DATE(TRIM(data_registro_ans), '%Y-%m-%d') IS NOT NULL
             AND TRIM(data_registro_ans) REGEXP '^[0-9]{4}-[0-9]{2}-[0-9]{2}$'
        THEN STR_TO_DATE(TRIM(data_registro_ans), '%Y-%m-%d')
        ELSE NULL
    END
FROM staging_cadop
WHERE TRIM(registro_operadora) <> ''
  AND TRIM(cnpj) <> ''
  AND TRIM(razao_social) <> ''
  AND TRIM(uf) <> '';

TRUNCATE TABLE staging_cadop;

-- ===========================================================================
-- 2. Consolidado → despesas_consolidadas
-- ===========================================================================

TRUNCATE TABLE staging_consolidado;

LOAD DATA LOCAL INFILE 'C:/Users/Camilluska/Desktop/testeic/teste3/resources/consolidado_despesas.csv'
INTO TABLE staging_consolidado
CHARACTER SET utf8mb4
FIELDS TERMINATED BY ','
OPTIONALLY ENCLOSED BY '"'
LINES TERMINATED BY '\n'
IGNORE 1 ROWS
(cnpj, razao_social, trimestre, ano, valor_despesas);

INSERT INTO despesas_consolidadas (
    registro_ans,
    cnpj,
    trimestre,
    ano,
    valor_despesas
)
SELECT
    o.registro_ans,
    REGEXP_REPLACE(TRIM(s.cnpj), '[^0-9A-Z]', ''),
    CAST(NULLIF(TRIM(s.trimestre), '') AS UNSIGNED),
    CAST(NULLIF(TRIM(s.ano), '') AS UNSIGNED),
    CAST(NULLIF(TRIM(s.valor_despesas), '') AS DECIMAL(18,2))
FROM staging_consolidado s
INNER JOIN operadoras o
    ON o.cnpj = REGEXP_REPLACE(TRIM(s.cnpj), '[^0-9A-Z]', '')
WHERE TRIM(s.cnpj) <> ''
  AND TRIM(s.cnpj) NOT LIKE 'Operadora Cancelada%'
  AND NULLIF(TRIM(s.trimestre), '') REGEXP '^[1-4]$'
  AND NULLIF(TRIM(s.ano), '') REGEXP '^[0-9]+$'
  AND CAST(NULLIF(TRIM(s.valor_despesas), '') AS DECIMAL(18,2)) >= 0;

TRUNCATE TABLE staging_consolidado;

-- ===========================================================================
-- 3. Agregadas → despesas_agregadas
-- ===========================================================================

TRUNCATE TABLE staging_agregadas;

LOAD DATA LOCAL INFILE 'C:/Users/Camilluska/Desktop/testeic/teste3/resources/despesas_agregadas.csv'
INTO TABLE staging_agregadas
CHARACTER SET utf8mb4
FIELDS TERMINATED BY ','
OPTIONALLY ENCLOSED BY '"'
LINES TERMINATED BY '\n'
IGNORE 1 ROWS
(razao_social, registro_ans, modalidade, uf, total_despesas, media_despesas_por_trimestre, desvio_padrao_despesas);

INSERT INTO despesas_agregadas (
    razao_social,
    registro_ans,
    modalidade,
    uf,
    total_despesas,
    media_despesas_por_trimestre,
    desvio_padrao_despesas
)
SELECT
    TRIM(razao_social),
    NULLIF(TRIM(registro_ans), ''),
    NULLIF(TRIM(modalidade), ''),
    UPPER(TRIM(uf)),
    CAST(NULLIF(TRIM(total_despesas), '') AS DECIMAL(18,2)),
    CAST(NULLIF(TRIM(media_despesas_por_trimestre), '') AS DECIMAL(18,2)),
    CAST(NULLIF(TRIM(desvio_padrao_despesas), '') AS DECIMAL(18,2))
FROM staging_agregadas
WHERE TRIM(razao_social) <> ''
  AND TRIM(uf) <> ''
  AND NULLIF(TRIM(total_despesas), '') IS NOT NULL;

TRUNCATE TABLE staging_agregadas;

-- ===========================================================================
-- Validação pós-carga
-- ===========================================================================

SELECT 'operadoras' AS tabela, COUNT(*) AS total FROM operadoras
UNION ALL
SELECT 'despesas_consolidadas', COUNT(*) FROM despesas_consolidadas
UNION ALL
SELECT 'despesas_agregadas', COUNT(*) FROM despesas_agregadas;
