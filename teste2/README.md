# Teste 2

Pipeline Java 17 que consome o consolidado do Teste 1, valida dados, enriquece com CADOP (join por CNPJ) e gera `despesas_agregadas.csv` compactado em `Teste_Camilla_Ribeiro.zip`.

## Requisitos

- Java 17+
- Maven 3.9+

## Como executar

```bash
cd teste2
mvn clean package
java -jar target/despesas-transformacao-validacao-1.0.0.jar
```

Entrada (classpath):

- `src/main/resources/consolidado_despesas.csv`
- `src/main/resources/cadop/Relatorio_cadop.csv`

Saída em `target/output/`:

- `despesas_agregadas.csv`
- `Teste_Camilla_Ribeiro.zip`

## Testes

Para executar os testes: 

```bash
mvn test
```

Os testes são unitários (JUnit 5), organizados por pacote espelhando o código de produção e rodam offline.

## Trade-off técnico 2.1


| Decisão                                  | Justificativa                                                                                       | Prós                                                                                   | Contras                                                                           |
| ---------------------------------------- | --------------------------------------------------------------------------------------------------- | -------------------------------------------------------------------------------------- | --------------------------------------------------------------------------------- |
| Excluir operadoras canceladas via regexp | CNPJ vazio significa operadora cancelada; razão social já sinaliza cancelamento                     | Remove linhas sem chave de join; regra simples e determinística                        | Depende do padrão fixo na razão social; despesas de canceladas somem do agregado  |
| CNPJ inválido → descartar + count        | Validação estrita: PRD pede CNPJ válido; normalizar máscara antes de validar DV                     | Chave confiável para join por CNPJ; pipeline sem registros órfãos; count no log enxuto | Perda de linhas; log não lista quais CNPJs falharam                               |
| Aceitar valor >= 0; rejeitar negativos   | PRD pede positivos; zero = trimestre sem movimentação; negativos são estorno contábil               | Zero preservado; não distorce estornos com `abs()`; alinhado ao PRD                    | ~17 linhas de estorno descartadas; totais podem ficar acima da realidade contábil |
| Razão social vazia → descartar + count   | PRD pede razão social não vazia; linha sem identificação de operadora                               | Impede grupos anônimos na agregação; count no log                                      | Perda de linhas com dados numéricos mas sem nome                                  |
| CNPJ alfanumérico                        | Formatos coexistem; `ValidadorCnpj` usa ASCII−48 + módulo 11; dataset ANS atual ainda 100% numérico | Pronto para norma RFB jul/2026+; um validador cobre numérico e alfanumérico            | Validador mais complexo; benefício ainda não visível no dataset atual             |


## Trade-off técnico 2.2

O CADOP de operadoras ativas vem dos dados abertos da ANS e fica em `src/main/resources/cadop/Relatorio_cadop.csv` — sem download em runtime, para manter o escopo offline e reprodutível.

Optou-se por **join em memória por hash**: o CADOP é carregado uma vez em um índice e cada linha validada do consolidado faz lookup O(1). Pelo tamanho e pela forma dos dados, ambos cabem em RAM, ideal para hash join, sem particionamento, banco externo ou processamento distribuído.

O join adiciona ao fluxo as colunas **RegistroANS**, **Modalidade** e **UF** (vindas do CADOP), usadas na agregação final.

## Trade-off 2.3

O `AgregadorDespesas` agrupa por RazaoSocial + UF e calcula o total de despesas como a soma dos valores de todos os trimestres distintos do grupo.

A ordenação ocorre após a agregação, em memória (`List.sort`), por total de despesas decrescente com desempate por RazaoSocial crescente. Como a saída agregada tem apenas centenas de linhas, a ordenação in-memory é simples e eficiente.

## Análise crítica

- Registros sem match no CADOP são descartados, porque Modalidade e UF só existem no cadastro de ativas. CNPJ duplicado no CADOP é resolvido por cascata (normalizar razão → match exato → fallback no primeiro + count)

## Desafio adicional

O `AgregadorDespesas` agrupa as linhas enriquecidas por RazaoSocial + UF e, dentro de cada grupo, consolida os valores por par (Trimestre, Ano) — se houver mais de uma linha no mesmo trimestre, os valores são somados antes do cálculo.

**Total de despesas:** soma dos valores de todos os trimestres distintos do grupo.

**Média de despesas por trimestre:** soma dos valores trimestrais ÷ número de trimestres distintos. Trimestres com valor zero entram na conta.

**Desvio padrão:** mede a variação entre trimestres para identificar operadoras com despesas instáveis. Usa desvio amostral (divide por n−1); com apenas 1 trimestre, retorna 0.