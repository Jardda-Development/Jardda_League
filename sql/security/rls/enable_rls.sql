-- Ativa o RLS. Rodar por último.
-- Ordem: 1) criacao_roles.sql  2) politicas_grant.sql  3) politicas_rls.sql  4) enable_rls.sql
--
-- Atenção: o dono das tabelas (neondb_owner) ignora o RLS.
-- Para o RLS valer na API, o DB_USER precisa ser normal_user ou admin.

ALTER TABLE jardda_league.pais ENABLE ROW LEVEL SECURITY;
ALTER TABLE jardda_league.cidade ENABLE ROW LEVEL SECURITY;
ALTER TABLE jardda_league.clube ENABLE ROW LEVEL SECURITY;
ALTER TABLE jardda_league.liga ENABLE ROW LEVEL SECURITY;
ALTER TABLE jardda_league.estadio ENABLE ROW LEVEL SECURITY;
ALTER TABLE jardda_league.tecnico ENABLE ROW LEVEL SECURITY;
ALTER TABLE jardda_league.jogador ENABLE ROW LEVEL SECURITY;
ALTER TABLE jardda_league.clube_liga ENABLE ROW LEVEL SECURITY;
ALTER TABLE jardda_league.clube_jogador ENABLE ROW LEVEL SECURITY;
ALTER TABLE jardda_league.clube_tecnico ENABLE ROW LEVEL SECURITY;
ALTER TABLE jardda_league.partida ENABLE ROW LEVEL SECURITY;
ALTER TABLE jardda_league.estatistica_partida ENABLE ROW LEVEL SECURITY;
ALTER TABLE jardda_league.midia ENABLE ROW LEVEL SECURITY;
ALTER TABLE jardda_league.clube_imagem ENABLE ROW LEVEL SECURITY;
