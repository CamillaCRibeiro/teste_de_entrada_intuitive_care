# Teste 3

Scripts SQL para estruturar, importar e analisar dados de despesas de operadoras de saúde (ANS), consumindo os CSVs gerados nos Testes 1 e 2.

## Pré-requisitos

Válidos para **Windows, Linux e macOS**.

### Software

- MySQL 8.0+ ou MariaDB 10.4+ (validado com MariaDB 10.4.32 via XAMPP)
- Cliente `mysql` com suporte a `LOAD DATA LOCAL INFILE`
- Servidor MySQL/MariaDB **em execução**

### Dados

CSVs em `resources/` (cópias dos Testes 1 e 2, sem alteração):

- `Relatorio_cadop.csv`
- `consolidado_despesas.csv`
- `despesas_agregadas.csv`

### Configuração

- **Caminhos em** `sql/import.sql`**:** `LOAD DATA LOCAL INFILE` usa caminho absoluto — ajuste para a pasta `teste3/resources/` na sua máquina antes de importar.
- `local_infile`**:** use `--local-infile=1` no cliente; se aparecer *Loading local data is disabled*, rode `SET GLOBAL local_infile = 1;` no servidor antes do `import.sql`.
- **Ordem dos scripts:** `ddl.sql` → `import.sql` → `analytics_q*.sql`. Não rode `import.sql` duas vezes sem `ddl.sql` antes (*Duplicate entry*). Para recarregar: `ddl.sql` + `import.sql` (opcional: `DROP DATABASE despesas_ans` antes).



## Como executar


| Script             | Função                                              |
| ------------------ | --------------------------------------------------- |
| `ddl.sql`          | Cria `despesas_ans` e recria tabelas vazias (reset) |
| `import.sql`       | Carrega os 3 CSVs                                   |
| `analytics_q*.sql` | Queries analíticas                                  |


Execute os comandos a partir do diretório `teste3/`.

### Linux / macOS

Ajuste os caminhos em `sql/import.sql` (ex.: `/home/seu-usuario/testeic/teste3/resources/`).

Se necessário, habilite a importação no servidor:

```bash
mysql -u root -p -e "SET GLOBAL local_infile = 1;"
```

Depois rode, na ordem:

```bash
mysql -u root -p --local-infile=1 < sql/ddl.sql
mysql -u root -p --local-infile=1 < sql/import.sql
mysql -u root -p < sql/analytics_q1.sql
mysql -u root -p < sql/analytics_q2.sql
mysql -u root -p < sql/analytics_q3.sql
```



### Windows (XAMPP + PowerShell)

- MySQL com status *Running* no XAMPP Control Panel
- Ajuste os caminhos em `sql/import.sql` (ex.: `C:/Users/seu-usuario/.../teste3/resources/`)
- Use PowerShell — **não** o prompt `MariaDB>`. No PowerShell, use `Get-Content ... | mysql`; **não** use `<`

Copie e cole no PowerShell:

```powershell
chcp 65001
[Console]::OutputEncoding = [System.Text.UTF8Encoding]::new($false)
$OutputEncoding = [System.Text.UTF8Encoding]::new($false)

$mysql = "C:\xampp\mysql\bin\mysql.exe"
cd "C:\caminho\para\teste3"   # ajuste para o diretório do projeto

& $mysql -u root -e "SET GLOBAL local_infile = 1;"

Get-Content sql\ddl.sql -Raw | & $mysql -u root --local-infile=1 --default-character-set=utf8mb4
Get-Content sql\import.sql -Raw | & $mysql -u root --local-infile=1 --default-character-set=utf8mb4

& $mysql -u root --default-character-set=utf8mb4 -e "USE despesas_ans; SELECT 'operadoras' AS tabela, COUNT(*) AS total FROM operadoras UNION ALL SELECT 'despesas_consolidadas', COUNT(*) FROM despesas_consolidadas UNION ALL SELECT 'despesas_agregadas', COUNT(*) FROM despesas_agregadas;"

Get-Content sql\analytics_q1.sql -Raw | & $mysql -u root --default-character-set=utf8mb4
Get-Content sql\analytics_q2.sql -Raw | & $mysql -u root --default-character-set=utf8mb4
Get-Content sql\analytics_q3.sql -Raw | & $mysql -u root --default-character-set=utf8mb4
```

**Alternativas no Windows:**

- Sempre use `-u root` no XAMPP (senão o cliente tenta o usuário Windows logado e falha com *Access denied*)
- `chcp 65001` corrige acentos no terminal; os dados no banco ficam corretos mesmo sem isso
- **Workbench:** conectar em `127.0.0.1:3306` (root, senha vazia), rodar `SET GLOBAL local_infile = 1;` e executar os scripts na ordem
- **CMD:** `"C:\xampp\mysql\bin\mysql.exe" -u root --local-infile=1 < sql\ddl.sql` (redirecionamento `<` funciona no CMD, não no PowerShell)



### Validação pós-carga


| Tabela                  | Registros esperados |
| ----------------------- | ------------------- |
| `operadoras`            | 1114                |
| `despesas_consolidadas` | 2292                |
| `despesas_agregadas`    | 879                 |


Query 3 deve retornar **98 operadoras**.

---



## Estrutura DDL — tabelas, chaves e índices

Script: `sql/ddl.sql`. Database `despesas_ans` com `utf8mb4` / `utf8mb4_unicode_ci`. Três tabelas finais + três staging (colunas `VARCHAR` permissivas para `LOAD DATA`, conversão na carga).


| Tabela                  | PK             | Índices / constraints relevantes                                                                                        |
| ----------------------- | -------------- | ----------------------------------------------------------------------------------------------------------------------- |
| `operadoras`            | `registro_ans` | `UNIQUE (cnpj)`; `KEY (uf)`                                                                                             |
| `despesas_consolidadas` | `id` (auto)    | `UNIQUE (cnpj, ano, trimestre)`; `KEY (registro_ans)`, `(cnpj)`, `(ano, trimestre)`; **FK** `registro_ans → operadoras` |
| `despesas_agregadas`    | `id` (auto)    | `KEY (uf)`; `KEY (total_despesas DESC)`                                                                                 |


A `UNIQUE` em `(cnpj, ano, trimestre)` garante um registro por operadora/trimestre. A FK em `registro_ans` exige carregar `operadoras` antes do consolidado.

## Ligações entre tabelas

- `operadoras` **↔** `despesas_consolidadas`**:** FK `despesas_consolidadas.registro_ans → operadoras.registro_ans` (`NOT NULL`). O CSV consolidado não traz `RegistroANS`; o valor é obtido na importação via `INNER JOIN operadoras ON cnpj`. A coluna `cnpj` permanece no fato trimestral (chave natural do CSV e do Teste 1).
- `despesas_agregadas`**:** isolada — o CSV do Teste 2 não traz `CNPJ`; a tabela espelha a saída agregada do Teste 2 (`RegistroANS`, `Modalidade`, `UF`, métricas), sem FK para as demais.



## Trade-off técnico 3.2 - Normalização

Optou-se por **tabelas normalizadas separadas** porque o volume é modesto, então os JOINs das queries analíticas não penalizam desempenho. As **atualizações** são **esporádicas**, em batch trimestral — o cadastro fica em `operadoras` e só entram novas linhas no consolidado, evitando repetir razão social, UF e modalidade a cada trimestre, como ocorreria numa tabela desnormalizada. As **queries analíticas** usam agregações e CTEs previsíveis, com JOIN simples ao cadastro quando precisam de UF ou razão social; não há ganho relevante em juntar tudo numa única tabela. A separação preserva integridade, reduz redundância e mantém o modelo claro, sem complicar as análises.

## Trade-off técnico 3.2 - Tipos de dados



#### Valores monetários


| Critério        | `DECIMAL(18,2)`                                                 | `FLOAT`                                            | `INTEGER` (centavos)                        |
| --------------- | --------------------------------------------------------------- | -------------------------------------------------- | ------------------------------------------- |
| **Precisão**    | Exata, duas casas decimais                                      | Erro de arredondamento em `SUM`/`AVG`              | Exata, mas em centavos                      |
| **Performance** | Adequada (~2,3 mil linhas)                                      | Ligeiramente mais rápido; irrelevante neste volume | Similar                                     |
| **Uso futuro**  | Alinha ao `BigDecimal` dos Testes 1–2; agregações e API diretas | Risco em comparações financeiras                   | Exige `/100` em toda query, relatório e API |




#### Datas


| Critério        | `DATE`                                                                                | `VARCHAR`                         | `TIMESTAMP`                                    |
| --------------- | ------------------------------------------------------------------------------------- | --------------------------------- | ---------------------------------------------- |
| **Precisão**    | Data válida, sem componente horário                                                   | Sem validação de formato          | Hora e fuso desnecessários para registro CADOP |
| **Performance** | Compacto; ordenação e índices nativos                                                 | Ordenação/comparação incorretas   | Overhead de timezone                           |
| **Uso futuro**  | Filtros e funções nativas (`YEAR`, intervalos); parse na importação com `STR_TO_DATE` | Conversão manual em toda consulta | Complexidade sem benefício para campo opcional |




## Trade-off técnico 3.4

Optou-se por resolver a Query 3 por **CTEs +** `GROUP BY`**/**`HAVING`: a primeira CTE (`media_geral`) calcula a média sobre todas as linhas de `despesas_consolidadas`; a segunda (`trimestres_acima`) marca cada `(cnpj, ano, trimestre)` cujo valor supera essa média; a terceira (`operadoras_qualificadas`) agrupa por CNPJ e filtra quem tem **≥ 2** trimestres acima; o `SELECT` final apenas conta.

Em **performance**, a query lê `despesas_consolidadas` mais de uma vez (~2.300 linhas); nesse volume o tempo é desprezível, e subquery correlacionada ou window functions não trariam ganho prático. Em **manutenibilidade**, cada etapa da regra de negócio fica isolada sem reescrever a query inteira. Em **legibilidade**, cada CTE corresponde a um passo — calcular a média, identificar os trimestres acima dela, filtrar operadoras com pelo menos 2 e contar o total — o que torna o SQL fácil de seguir sem conhecer funções de janela ou subqueries aninhadas.

## Análise crítica

Importação em `sql/import.sql` com `CHARACTER SET utf8mb4`.


| Abordagem                                                                                                                                                     | Justificativa                                                                                 |
| ------------------------------------------------------------------------------------------------------------------------------------------------------------- | --------------------------------------------------------------------------------------------- |
| **Valores NULL em campos obrigatórios** — **rejeitar** a linha no `WHERE`                                                                                     | Garante integridade mínima e compatibilidade com FK `registro_ans NOT NULL`                   |
| **Strings em campos numéricos** — **converter** com `NULLIF(TRIM(...), '')` antes do `CAST`; trimestre e ano só entram se passarem em regex (`1-4` e dígitos) | Staging recebe texto do CSV; a conversão evita erro de carga e descarta valores não numéricos |
| **Datas em formatos inconsistentes** — **converter** com `STR_TO_DATE` e validação do padrão `YYYY-MM-DD`; se inválido, grava `NULL`                          | `data_registro_ans` é opcional — não bloqueia a carga por uma data malformada                 |




## Desafio

Além do total por estado, a **Query 2** (`analytics_q2.sql`) calcula a média de despesas por operadora em cada UF.

## Desafio adicional

A soma de tudo que foi reportado na UF dividida pelo número de operadoras distintas. Operadoras com mais trimestres no consolidado contribuem com mais linhas para o numerador, mas o denominador continua sendo a contagem de CNPJs únicos na UF.