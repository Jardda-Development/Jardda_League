-- Privilégios do jardda_league via GRANT (criação das roles normal_user e admin em arquivo separado)
--   neondb_owner: dono das tabelas (ignora o RLS, não usar na API)
--   api_user:     login da API; sem privilégios próprios, assume normal_user ou admin por transação
--   normal_user:  somente leitura em todas as tabelas
--   admin:        todos os privilégios nas tabelas (e nas sequences)
--
-- GRANT diz O QUE cada role pode fazer na tabela; o RLS (politicas_rls.sql) diz EM QUAIS LINHAS.
-- Os dois precisam liberar para o acesso funcionar.
--
-- Ordem: 1) criacao_roles.sql  2) politicas_grant.sql  3) politicas_rls.sql  4) enable_rls.sql
--
-- ATENÇÃO: troque <SENHA> por uma senha forte ANTES de rodar no Neon.
--          Nunca commitar este arquivo com a senha real.

-- 0 - Login da API (precisa existir antes do passo 5)
CREATE ROLE api_user LOGIN PASSWORD '<SENHA>' NOINHERIT;

-- 1 - Acesso ao schema
GRANT USAGE ON SCHEMA jardda_league TO normal_user, admin;

-- 2 - normal_user - só leitura
GRANT SELECT ON ALL TABLES IN SCHEMA jardda_league TO normal_user;

-- 3 - admin - tudo nas tabelas
GRANT ALL PRIVILEGES ON ALL TABLES IN SCHEMA jardda_league TO admin;
GRANT ALL PRIVILEGES ON ALL SEQUENCES IN SCHEMA jardda_league TO admin;

-- 4 - Privilégios padrão para tabelas FUTURAS criadas pelo neondb_owner
--     (obs.: tabela nova também precisa de política de RLS, senão ninguém além do dono a lê depois do ENABLE)
ALTER DEFAULT PRIVILEGES FOR ROLE neondb_owner IN SCHEMA jardda_league
    GRANT SELECT ON TABLES TO normal_user;

ALTER DEFAULT PRIVILEGES FOR ROLE neondb_owner IN SCHEMA jardda_league
    GRANT ALL PRIVILEGES ON TABLES TO admin;

ALTER DEFAULT PRIVILEGES FOR ROLE neondb_owner IN SCHEMA jardda_league
    GRANT ALL PRIVILEGES ON SEQUENCES TO admin;

-- 5 - API: a cada transação o Spring faz SET LOCAL ROLE para normal_user (leitura) ou admin (escrita)
GRANT normal_user, admin TO api_user;
