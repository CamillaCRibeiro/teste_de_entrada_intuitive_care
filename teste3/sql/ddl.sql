-- Teste 3 — DDL (MySQL 8.0+)
-- Database: despesas_ans | charset: utf8mb4

CREATE DATABASE IF NOT EXISTS despesas_ans
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE despesas_ans;

-- ---------------------------------------------------------------------------
-- Tabelas finais
-- ---------------------------------------------------------------------------

DROP TABLE IF EXISTS despesas_consolidadas;
DROP TABLE IF EXISTS despesas_agregadas;
DROP TABLE IF EXISTS operadoras;

CREATE TABLE operadoras (
    registro_ans      VARCHAR(10)  NOT NULL,
    cnpj              VARCHAR(14)  NOT NULL,
    razao_social      TEXT         NOT NULL,
    modalidade        TEXT         NULL,
    uf                CHAR(2)      NOT NULL,
    data_registro_ans DATE         NULL,
    PRIMARY KEY (registro_ans),
    UNIQUE KEY uk_operadoras_cnpj (cnpj),
    KEY idx_operadoras_uf (uf)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE despesas_consolidadas (
    id              BIGINT        NOT NULL AUTO_INCREMENT,
    registro_ans    VARCHAR(10)   NOT NULL,
    cnpj            VARCHAR(14)   NOT NULL,
    trimestre       TINYINT       NOT NULL,
    ano             SMALLINT      NOT NULL,
    valor_despesas  DECIMAL(18,2) NOT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_consolidado_cnpj_periodo (cnpj, ano, trimestre),
    KEY idx_consolidado_registro_ans (registro_ans),
    KEY idx_consolidado_cnpj (cnpj),
    KEY idx_consolidado_periodo (ano, trimestre),
    CONSTRAINT fk_consolidado_operadora
        FOREIGN KEY (registro_ans) REFERENCES operadoras (registro_ans)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE despesas_agregadas (
    id                           BIGINT        NOT NULL AUTO_INCREMENT,
    razao_social                 TEXT          NOT NULL,
    registro_ans                 VARCHAR(10)   NULL,
    modalidade                   TEXT          NULL,
    uf                           CHAR(2)       NOT NULL,
    total_despesas               DECIMAL(18,2) NOT NULL,
    media_despesas_por_trimestre DECIMAL(18,2) NOT NULL,
    desvio_padrao_despesas       DECIMAL(18,2) NOT NULL,
    PRIMARY KEY (id),
    KEY idx_agregadas_uf (uf),
    KEY idx_agregadas_total (total_despesas DESC)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- ---------------------------------------------------------------------------
-- Staging (colunas permissivas para LOAD DATA + conversão)
-- ---------------------------------------------------------------------------

DROP TABLE IF EXISTS staging_consolidado;
DROP TABLE IF EXISTS staging_cadop;
DROP TABLE IF EXISTS staging_agregadas;

CREATE TABLE staging_consolidado (
    cnpj            VARCHAR(255),
    razao_social    VARCHAR(500),
    trimestre       VARCHAR(10),
    ano             VARCHAR(10),
    valor_despesas  VARCHAR(50)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE staging_cadop (
    registro_operadora      VARCHAR(20),
    cnpj                    VARCHAR(50),
    razao_social            VARCHAR(500),
    nome_fantasia           VARCHAR(500),
    modalidade              VARCHAR(255),
    logradouro              VARCHAR(500),
    numero                  VARCHAR(50),
    complemento             VARCHAR(255),
    bairro                  VARCHAR(255),
    cidade                  VARCHAR(255),
    uf                      VARCHAR(10),
    cep                     VARCHAR(20),
    ddd                     VARCHAR(10),
    telefone                VARCHAR(50),
    fax                     VARCHAR(50),
    endereco_eletronico     VARCHAR(255),
    representante           VARCHAR(255),
    cargo_representante     VARCHAR(255),
    regiao_de_comercializacao VARCHAR(20),
    data_registro_ans       VARCHAR(20)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

CREATE TABLE staging_agregadas (
    razao_social                 VARCHAR(500),
    registro_ans                 VARCHAR(20),
    modalidade                   VARCHAR(255),
    uf                           VARCHAR(10),
    total_despesas               VARCHAR(50),
    media_despesas_por_trimestre VARCHAR(50),
    desvio_padrao_despesas       VARCHAR(50)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;
