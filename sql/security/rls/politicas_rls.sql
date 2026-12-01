-- Políticas de RLS do jardda_league
--   admin:       todos os comandos, todas as linhas
--   normal_user: só SELECT, todas as linhas (inclusive clube_liga, clube_jogador e clube_tecnico,
--                pois elenco, contratos e clubes de uma liga são informação pública)
--
-- Ordem: 1) criacao_roles.sql  2) politicas_grant.sql  3) politicas_rls.sql  4) enable_rls.sql
-- Rodar depois de criar as tabelas (inclusive midia e clube_imagem).

BEGIN;

-- pais
DROP POLICY IF EXISTS pais_admin_all ON jardda_league.pais;
CREATE POLICY pais_admin_all ON jardda_league.pais
    FOR ALL TO admin
    USING (true) WITH CHECK (true);

DROP POLICY IF EXISTS pais_normal_user_select ON jardda_league.pais;
CREATE POLICY pais_normal_user_select ON jardda_league.pais
    FOR SELECT TO normal_user
    USING (true);

-- cidade
DROP POLICY IF EXISTS cidade_admin_all ON jardda_league.cidade;
CREATE POLICY cidade_admin_all ON jardda_league.cidade
    FOR ALL TO admin
    USING (true) WITH CHECK (true);

DROP POLICY IF EXISTS cidade_normal_user_select ON jardda_league.cidade;
CREATE POLICY cidade_normal_user_select ON jardda_league.cidade
    FOR SELECT TO normal_user
    USING (true);

-- clube
DROP POLICY IF EXISTS clube_admin_all ON jardda_league.clube;
CREATE POLICY clube_admin_all ON jardda_league.clube
    FOR ALL TO admin
    USING (true) WITH CHECK (true);

DROP POLICY IF EXISTS clube_normal_user_select ON jardda_league.clube;
CREATE POLICY clube_normal_user_select ON jardda_league.clube
    FOR SELECT TO normal_user
    USING (true);

-- liga
DROP POLICY IF EXISTS liga_admin_all ON jardda_league.liga;
CREATE POLICY liga_admin_all ON jardda_league.liga
    FOR ALL TO admin
    USING (true) WITH CHECK (true);

DROP POLICY IF EXISTS liga_normal_user_select ON jardda_league.liga;
CREATE POLICY liga_normal_user_select ON jardda_league.liga
    FOR SELECT TO normal_user
    USING (true);

-- estadio
DROP POLICY IF EXISTS estadio_admin_all ON jardda_league.estadio;
CREATE POLICY estadio_admin_all ON jardda_league.estadio
    FOR ALL TO admin
    USING (true) WITH CHECK (true);

DROP POLICY IF EXISTS estadio_normal_user_select ON jardda_league.estadio;
CREATE POLICY estadio_normal_user_select ON jardda_league.estadio
    FOR SELECT TO normal_user
    USING (true);

-- tecnico
DROP POLICY IF EXISTS tecnico_admin_all ON jardda_league.tecnico;
CREATE POLICY tecnico_admin_all ON jardda_league.tecnico
    FOR ALL TO admin
    USING (true) WITH CHECK (true);

DROP POLICY IF EXISTS tecnico_normal_user_select ON jardda_league.tecnico;
CREATE POLICY tecnico_normal_user_select ON jardda_league.tecnico
    FOR SELECT TO normal_user
    USING (true);

-- jogador
DROP POLICY IF EXISTS jogador_admin_all ON jardda_league.jogador;
CREATE POLICY jogador_admin_all ON jardda_league.jogador
    FOR ALL TO admin
    USING (true) WITH CHECK (true);

DROP POLICY IF EXISTS jogador_normal_user_select ON jardda_league.jogador;
CREATE POLICY jogador_normal_user_select ON jardda_league.jogador
    FOR SELECT TO normal_user
    USING (true);

-- clube_liga
DROP POLICY IF EXISTS clube_liga_admin_all ON jardda_league.clube_liga;
CREATE POLICY clube_liga_admin_all ON jardda_league.clube_liga
    FOR ALL TO admin
    USING (true) WITH CHECK (true);

DROP POLICY IF EXISTS clube_liga_normal_user_select ON jardda_league.clube_liga;
CREATE POLICY clube_liga_normal_user_select ON jardda_league.clube_liga
    FOR SELECT TO normal_user
    USING (true);

-- clube_jogador
DROP POLICY IF EXISTS clube_jogador_admin_all ON jardda_league.clube_jogador;
CREATE POLICY clube_jogador_admin_all ON jardda_league.clube_jogador
    FOR ALL TO admin
    USING (true) WITH CHECK (true);

DROP POLICY IF EXISTS clube_jogador_normal_user_select ON jardda_league.clube_jogador;
CREATE POLICY clube_jogador_normal_user_select ON jardda_league.clube_jogador
    FOR SELECT TO normal_user
    USING (true);

-- clube_tecnico
DROP POLICY IF EXISTS clube_tecnico_admin_all ON jardda_league.clube_tecnico;
CREATE POLICY clube_tecnico_admin_all ON jardda_league.clube_tecnico
    FOR ALL TO admin
    USING (true) WITH CHECK (true);

DROP POLICY IF EXISTS clube_tecnico_normal_user_select ON jardda_league.clube_tecnico;
CREATE POLICY clube_tecnico_normal_user_select ON jardda_league.clube_tecnico
    FOR SELECT TO normal_user
    USING (true);

-- partida
DROP POLICY IF EXISTS partida_admin_all ON jardda_league.partida;
CREATE POLICY partida_admin_all ON jardda_league.partida
    FOR ALL TO admin
    USING (true) WITH CHECK (true);

DROP POLICY IF EXISTS partida_normal_user_select ON jardda_league.partida;
CREATE POLICY partida_normal_user_select ON jardda_league.partida
    FOR SELECT TO normal_user
    USING (true);

-- estatistica_partida
DROP POLICY IF EXISTS estatistica_partida_admin_all ON jardda_league.estatistica_partida;
CREATE POLICY estatistica_partida_admin_all ON jardda_league.estatistica_partida
    FOR ALL TO admin
    USING (true) WITH CHECK (true);

DROP POLICY IF EXISTS estatistica_partida_normal_user_select ON jardda_league.estatistica_partida;
CREATE POLICY estatistica_partida_normal_user_select ON jardda_league.estatistica_partida
    FOR SELECT TO normal_user
    USING (true);

-- midia
DROP POLICY IF EXISTS midia_admin_all ON jardda_league.midia;
CREATE POLICY midia_admin_all ON jardda_league.midia
    FOR ALL TO admin
    USING (true) WITH CHECK (true);

DROP POLICY IF EXISTS midia_normal_user_select ON jardda_league.midia;
CREATE POLICY midia_normal_user_select ON jardda_league.midia
    FOR SELECT TO normal_user
    USING (true);

-- clube_imagem
DROP POLICY IF EXISTS clube_imagem_admin_all ON jardda_league.clube_imagem;
CREATE POLICY clube_imagem_admin_all ON jardda_league.clube_imagem
    FOR ALL TO admin
    USING (true) WITH CHECK (true);

DROP POLICY IF EXISTS clube_imagem_normal_user_select ON jardda_league.clube_imagem;
CREATE POLICY clube_imagem_normal_user_select ON jardda_league.clube_imagem
    FOR SELECT TO normal_user
    USING (true);

COMMIT;
