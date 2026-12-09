# API Vendas BI

API REST de vendas com uma camada de análise feita no próprio banco. A aplicação registra vendas de clientes e produtos, calcula o valor total a partir do preço do produto e expõe um consolidado mensal de faturamento lido de uma view do PostgreSQL, pronto para alimentar um painel de BI.

## Funcionalidades

- Registro de vendas com validação de cliente, produto e quantidade
- Valor total calculado pela API a partir do preço do produto
- Listagem paginada, busca por id, filtro por período e exclusão de vendas
- Consolidado mensal (quantidade de vendas, itens e faturamento) lido da view `vw_vendas_mensal`
- Carga inicial com 5 clientes, produtos e 200 vendas com datas aleatórias, para testar o dashboard sem cadastrar nada
- Erros de validação e de negócio devolvidos como `400` com mensagem

## Tecnologias

Java 21, Spring Boot 4, Spring Data JPA, Bean Validation, PostgreSQL, MapStruct, Lombok e Maven.

## Rodando localmente

Pré-requisitos: Java 21 e PostgreSQL.

1. Crie o banco:

```sql
CREATE DATABASE loja_bi;
```

2. Ajuste usuário e senha em `src/main/resources/application.properties` e suba a aplicação uma vez, para o Hibernate criar as tabelas e a carga inicial rodar:

```powershell
git clone https://github.com/vsalescode/api-vendas-bi.git
cd api-vendas-bi
.\mvnw.cmd spring-boot:run
```

3. Crie a view do consolidado mensal (o Hibernate não gerencia views):

```sql
CREATE OR REPLACE VIEW vw_vendas_mensal AS
SELECT
    MIN(v.id)                       AS id_venda,
    EXTRACT(YEAR  FROM v.data)::int AS ano,
    EXTRACT(MONTH FROM v.data)::int AS mes,
    COUNT(v.id)                     AS total_vendas,
    SUM(v.quantidade)               AS total_quantidade,
    SUM(v.valor_total)              AS total_faturamento
FROM vendas v
GROUP BY EXTRACT(YEAR FROM v.data), EXTRACT(MONTH FROM v.data);
```

A aplicação sobe na porta `8080`.

## Uso

| Método | Rota | Descrição |
|---|---|---|
| `POST` | `/vendas` | Registra uma venda |
| `GET` | `/vendas?page=&size=&sort=` | Lista as vendas com paginação |
| `GET` | `/vendas/{id}` | Busca uma venda |
| `GET` | `/vendas/periodo?dataInicio=&dataFim=` | Lista as vendas entre duas datas (`yyyy-MM-dd`) |
| `DELETE` | `/vendas/{id}` | Remove uma venda |
| `GET` | `/dashboard/mensal` | Consolidado mensal de vendas e faturamento |

Exemplo:

```powershell
Invoke-RestMethod -Method Post http://localhost:8080/vendas -ContentType 'application/json' `
  -Body '{ "clienteId": 1, "produtoId": 2, "quantidade": 3 }'
```

```json
{
  "id": 201,
  "data": "2026-12-09",
  "nomeCliente": "João Silva",
  "cidadeCliente": "Fortaleza",
  "nomeProduto": "Notebook",
  "quantidade": 3,
  "valorTotal": 10500.00
}
```

## Testes

O projeto tem apenas o teste de carregamento do contexto do Spring, que precisa de um PostgreSQL local.

## Decisões de projeto

- **Agregação no banco:** o consolidado mensal é uma view SQL, então a API só lê o resultado e o mesmo dado pode ser consumido direto por uma ferramenta de BI.
- **Índice na data da venda:** a tabela `vendas` tem índice em `data`, que é o filtro do período e o agrupamento do dashboard.
- **DTOs com MapStruct:** a API não expõe as entidades JPA, e o mapeamento é gerado em tempo de compilação.

## Limitações e próximos passos

- Testes de integração com Testcontainers e CI
- View e tabelas criadas por migrations (Flyway), em vez de SQL manual e `ddl-auto=update`
- Credenciais do banco por variáveis de ambiente
- Cadastro de clientes e produtos pela API (hoje eles vêm só da carga inicial)
