-- Retira do normal_user o SELECT das tabelas de contrato
-- Apenas o admin acessa clube_liga, clube_jogador e clube_tecnico.
--
-- Atenção ao ALTER DEFAULT PRIVILEGES do arquivo de GRANT: ele dá SELECT ao normal_user
-- em tabelas FUTURAS. Se criar outra tabela sensível, rode um REVOKE nela também.

-- Pela forma do grant, caso seja criada uma nova tabela de contrato é preciso dar um revoke nela também

REVOKE SELECT ON jardda_league.clube_liga     FROM normal_user;
REVOKE SELECT ON jardda_league.clube_jogador  FROM normal_user;
REVOKE SELECT ON jardda_league.clube_tecnico  FROM normal_user;
