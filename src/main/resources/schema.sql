-- Consolidado mensal de vendas, usado pelo endpoint /dashboard/mensal e por ferramentas de BI.
-- Roda depois do Hibernate criar as tabelas (spring.jpa.defer-datasource-initialization=true).
-- id_venda é a menor venda do mês, só para dar uma chave única a cada linha.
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
