# Teste 1

Integração em Java que acessa a API de Dados Abertos da ANS, baixa as demonstrações contábeis dos 3 trimestres mais recentes e o arquivo CSV de Dados Cadastrais das Operadoras Ativas, filtra despesas com Eventos/Sinistros e gera `consolidado_despesas.zip`.

## Requisitos

- Java 17+
- Maven 3.9+ (ou use `./mvnw` após gerar o wrapper)

## Como executar

```bash
mvn clean package
java -jar target/despesas-eventos-sinistros-1.0.0.jar
```

Ou:

```bash
mvn clean compile exec:java
```

Saída gerada em `target/output/`:

- `consolidado_despesas.csv`
- `consolidado_despesas.zip`

## Testes

Para executar os testes:

```bash
mvn test
```

Os testes são unitários (JUnit 5), organizados por pacote espelhando o código de produção e rodam offline.

## Trade-off técnico 1.2

Optou-se por streaming linha a linha em vez de carregar os CSVs inteiros em memória: cada demonstração contábil tem por volta de 900 mil linhas, e processar 3 trimestres de uma vez exigiria mais RAM com risco de OOM comparado a processar incrementalmente.

## Análise crítica

- Para tratar inconsistências de CNPJs duplicados com razões sociais diferentes, a junção entre as demonstrações contábeis e o cadastro é feita pelo REG_ANS, a regra é manter o primeiro registro, descartar os demais repetidos e gerar um aviso no log.
- Os estornos e ausências de movimentação no trimestre são situações legítimas, por isso, valores zerados ou negativos não são filtrados nem marcados como erro.
- Para trimestres com formatos de data inconsistentes dentro dos arquivos contábeis, a abordagem foi ignorar a coluna de data do CSV. Trimestre e ano vêm do nome do ZIP.
- Operadoras que aparecem nas demonstrações mas não no CADOP de ativas recebem CNPJ vazio e razão "Operadora Cancelada REG {código}" e o total é informado no log ao final.

## Desafio

Cada arquivo extraído do ZIP passa por `LeitorArquivoDespesa`, que encaminha por extensão para `LeitorCsvTxt` ou `LeitorXlsx`. Ambos leem a primeira linha como cabeçalho e delegam ao `IdentificadorEsquema`. Se o esquema não for reconhecido, o arquivo é ignorado com aviso no log.

## Observações

- Para preservar a coesão do código e facilitar a compreensão rápida do escopo do sistema, foi utilizada estrutura por feature.
- A resiliência do código a variações de múltiplos arquivos ou estrutura de diretório diferentes está em três passos: descobrir trimestres na API, extrair/processar tudo que vier dentro de cada ZIP, e interpretar cada arquivo sem depender de layout fixo, com o delimitador (;, ,, tab), aliases de coluna, CSV/TXT/XLSX, e skip se cabeçalho irreconhecido.
- A partir de julho de 2026 a Receita Federal passou a emitir CNPJ alfanumérico para novas inscrições, por isso o código tem um validador que cobre ambos os formatos de forma defensiva.
- Fórmula para os valores das despesas: ValorDespesas = VL_SALDO_FINAL − VL_SALDO_INICIAL

