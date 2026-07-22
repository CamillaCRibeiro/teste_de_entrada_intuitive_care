# Teste 4

API Python (FastAPI) e interface Vue.js para consultar operadoras e despesas, consumindo o banco `despesas_ans` criado no [Teste 3](../teste3/).

## Requisitos

- Python 3.11+
- Node.js 18+ (LTS) — inclui `npm` de linha de comando
- MariaDB/MySQL 8.0+ com banco `despesas_ans` populado — execute `ddl.sql` → `import.sql` do Teste 3 antes de subir a API

## Como executar

Pré-requisito: banco `despesas_ans` já carregado (Teste 3).

### Backend

```powershell
cd teste4\backend
python -m venv .venv
.venv\Scripts\Activate.ps1
pip install -r requirements.txt
copy .env.example .env    # ajuste DB_HOST, DB_USER, DB_PASSWORD, DB_NAME
uvicorn app.main:app --reload --port 8000
```



### Frontend (outro terminal)

```powershell
cd teste4\frontend
npm install
npm run dev
```


| Serviço  | URL                                                      |
| -------- | -------------------------------------------------------- |
| API      | [http://localhost:8000](http://localhost:8000)           |
| Swagger  | [http://localhost:8000/docs](http://localhost:8000/docs) |
| Frontend | [http://localhost:5173](http://localhost:5173)           |


**Windows — PowerShell bloqueia scripts:** use `Set-ExecutionPolicy -ExecutionPolicy Bypass -Scope Process` na sessão, ou invoque `.venv\Scripts\uvicorn.exe` e `npm.cmd` diretamente.

## Testes

Backend (pytest, com mocks):

```powershell
cd teste4\backend
.venv\Scripts\Activate.ps1
pytest
```

Frontend (Vitest):

```powershell
cd teste4\frontend
npm test
```



## Rotas da API


| Método | Rota                              | Descrição                                             |
| ------ | --------------------------------- | ----------------------------------------------------- |
| GET    | `/api/operadoras`                 | Listagem paginada (`page`, `limit`) + busca (`busca`) |
| GET    | `/api/operadoras/{cnpj}`          | Detalhe cadastral da operadora                        |
| GET    | `/api/operadoras/{cnpj}/despesas` | Histórico trimestral de despesas                      |
| GET    | `/api/estatisticas`               | Total, média, distribuição por UF e top 5 operadoras  |


CNPJ na URL: string alfanumérica de até 14 caracteres, sem máscara (alinhado ao `VARCHAR(14)` do Teste 3).

## Postman

Coleção em `postman/despesas_ans_api.postman_collection.json` com as 4 rotas e variável `base_url = http://localhost:8000`.

1. Abra o Postman Desktop
2. **Import** → **Upload Files** → selecione o JSON acima
3. Execute os requests com o backend rodando

Exemplos de respostas esperadas estão em `postman/respostas_api.json`.

---



## Trade-off técnico 4.2.1

Foi escolhido **FastAPI** pois possui validação nativa (`page`, `limit`, `busca`), schemas Pydantic, Swagger em `/docs`; volume e complexidade do projeto não exigem micro-otimizações de Flask
Para quatro rotas REST com paginação e respostas tipadas, FastAPI reduz código repetitivo e facilita manutenção e documentação.

## Trade-off técnico 4.2.2

Foi decidido **Offset-based** pois o dataset cabe confortavelmente em offset; a listagem exige ordenação estável (`ORDER BY razao_social`) e navegação por número de página no frontend.

## Trade-off técnico 4.2.3

**Calcular na hora** é a melhor opção considerando que os dados são atualizados esporadicamente (batch trimestral) e Cache TTL ou tabela pré-calculada seria complexidade desnecessária neste volume seguindo o KISS.

## Trade-off técnico 4.2.4

Retornar **Dados + metadados** foi escolhido pois Metadados permitem montar paginação e contadores sem chamadas adicionais e com apenas array o Frontend precisaria de request extra para saber total de páginas.

## Trade-off técnico 4.3.1

Foi escolhida **busca no servidor** pois a paginação offset no backend exige que o filtro também ocorra no backend. A abordagem híbrida não traz ganho claro com ~1.114 registros, já que o filtro está integrado à query SQL. A busca usa `LIKE` parcial em `razao_social` e `cnpj`;

## Trade-off técnico 4.3.2

Optou-se por **composables** sem Pinia/Vuex: props/events são insuficientes para paginação, busca e fetch assíncrono entre componentes, enquanto uma store global seria excesso para uma app de duas telas e quatro endpoints, com estado pouco compartilhado entre rotas. Os composables encapsulam fetch, paginação, busca, loading e erro com reutilização local.

## Trade-off técnico 4.3.3

Foi adotada **paginação server-side** (20 itens por página). Virtual scroll e renderização de milhares de linhas são desnecessários quando o PRD já exige paginação e a API entrega páginas pequenas. A tabela renderiza apenas o lote atual, mantendo o DOM leve e a UX previsível.

## Trade-off técnico 4.3.4

Durante o loading, exibe-se “Carregando…” e a paginação fica desabilitada. Erros de rede e falhas de banco (500) recebem mensagem genérica ao usuário, com detalhe apenas no log do backend. Quando a API informa a causa — 404 de operadora ou 422 de parâmetros inválidos — a mensagem exibida é específica (`detail` da API), com link para voltar no caso de 404. Lista vazia com filtro ativo informa o termo buscado; sem filtro, exibe “Nenhuma operadora cadastrada”. Preferem-se mensagens específicas quando a API esclarece o problema e genéricas para falhas de infraestrutura, evitando expor detalhes internos.

## Análise crítica

- A API consulta `despesas_consolidadas` por `cnpj`; o Teste 3 inclui `registro_ans NOT NULL` com FK para `operadoras` — nenhuma alteração de schema é necessária para este teste.
- CNPJ alfanumérico (norma RFB jul/2026+) é tratado como string; o dataset ANS atual permanece 100% numérico.
- PyMySQL + SQL direto (sem ORM): volume modesto, alinha ao DDL do Teste 3 e mantém queries explícitas nas rotas analíticas.
- CORS habilitado para `http://localhost:5173` — frontend e API rodam em origens diferentes em desenvolvimento.
- Gráfico de distribuição por UF usa **Chart.js** + **vue-chartjs** (bar chart), alimentado por `/api/estatisticas`.

