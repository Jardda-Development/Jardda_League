-- Criação das roles de acesso do jardda_league.
-- Rodar ANTES de politicas_grant.sql, politicas_rls.sql e enable_rls.sql.
--
-- São roles de permissão (NOLOGIN): ninguém conecta direto como elas.
-- A API conecta como api_user (criado no politicas_grant.sql) e assume uma delas
-- por transação com SET LOCAL ROLE.
--
-- Ordem completa: 1) criacao_roles.sql  2) politicas_grant.sql  3) politicas_rls.sql  4) enable_rls.sql

CREATE ROLE normal_user NOLOGIN;
CREATE ROLE admin NOLOGIN;
