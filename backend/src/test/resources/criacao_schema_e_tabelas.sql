-- 0 - Roles (no Neon ficam em arquivo separado, com senha)
CREATE ROLE normal_user NOLOGIN;
CREATE ROLE admin NOLOGIN;
CREATE ROLE api_user LOGIN PASSWORD 'test' NOINHERIT;
GRANT normal_user, admin TO api_user;

-- 1 - Schema e tabelas
CREATE SCHEMA jardda_league;

CREATE TABLE jardda_league.pais(
	pais_id SERIAL PRIMARY KEY,
	nome_pais varchar(50) NOT NULL UNIQUE,
	sigla CHAR(3) NOT NULL UNIQUE
);

CREATE TABLE jardda_league.cidade(
	cidade_id SERIAL PRIMARY KEY,
	pais_cidade INTEGER NOT NULL,
	nome_cidade varchar(50) NOT NULL,
	UNIQUE(nome_cidade, pais_cidade),
	CONSTRAINT fk_pais_cidade FOREIGN KEY (pais_cidade) REFERENCES jardda_league.pais(pais_id)
);

CREATE TABLE jardda_league.clube(
	clube_id SERIAL PRIMARY KEY,
	nome_clube TEXT NOT NULL UNIQUE,
	cidade_clube INTEGER NOT NULL,
	versao BIGINT NOT NULL DEFAULT 0,
	CONSTRAINT fk_cidade_clube FOREIGN KEY (cidade_clube) REFERENCES jardda_league.cidade(cidade_id)
);

CREATE TABLE jardda_league.liga(
	liga_id SERIAL PRIMARY KEY,
	nome_liga TEXT NOT NULL UNIQUE,
	pais_liga INTEGER,
    categoria_liga VARCHAR(20) CHECK(categoria_liga IN('municipal', 'estadual', 'regional', 'nacional', 'internacional')),
	estilo_liga VARCHAR(20) NOT NULL CHECK(estilo_liga IN ('mata_mata', 'pontos_corridos', 'amistoso', 'tira_teima', 'misto', 'grupos')),
	CONSTRAINT fk_pais_liga FOREIGN KEY (pais_liga) REFERENCES jardda_league.pais(pais_id)
);

CREATE TABLE jardda_league.estadio(
	estadio_id SERIAL PRIMARY KEY,
	nome_estadio TEXT NOT NULL UNIQUE,
	cidade_estadio INTEGER NOT NULL,
	clube_id INTEGER,
	CONSTRAINT fk_clube_id FOREIGN KEY (clube_id) REFERENCES jardda_league.clube(clube_id),
	CONSTRAINT fk_cidade_estadio FOREIGN KEY (cidade_estadio) REFERENCES jardda_league.cidade(cidade_id)
);

CREATE TABLE jardda_league.tecnico(
	tecnico_id SERIAL PRIMARY KEY,
	nome_tecnico TEXT NOT NULL,
	aniversario_tecnico DATE NOT NULL CHECK(aniversario_tecnico >= '1900-01-01' AND aniversario_tecnico <= CURRENT_DATE),
	pais_tecnico INTEGER NOT NULL,
	versao BIGINT NOT NULL DEFAULT 0,
	CONSTRAINT fk_pais_tecnico FOREIGN KEY (pais_tecnico) REFERENCES jardda_league.pais(pais_id)
);

CREATE TABLE jardda_league.jogador(
	jogador_id SERIAL PRIMARY KEY,
	nome_jogador TEXT NOT NULL,
	pais_jogador INTEGER NOT NULL,
	aniversario_jogador DATE NOT NULL CHECK(aniversario_jogador >= '1900-01-01' AND aniversario_jogador <= CURRENT_DATE),
	posicao CHAR(3) NOT NULL CHECK(posicao IN ('ZAG', 'GOL', 'ATC', 'MEI', 'LAT', 'VOL')),
	lesionado BOOLEAN DEFAULT FALSE NOT NULL,
	versao BIGINT NOT NULL DEFAULT 0,
	CONSTRAINT fk_pais_jogador FOREIGN KEY (pais_jogador) REFERENCES jardda_league.pais(pais_id)
);

CREATE TABLE jardda_league.clube_liga(
	clube_liga_id SERIAL PRIMARY KEY,
	clube_id INTEGER NOT NULL,
	liga_id INTEGER NOT NULL,
	periodo_entrada DATE NOT NULL CHECK(periodo_entrada >= '1900-01-01' AND periodo_entrada <= CURRENT_DATE), -- pode mudar
	periodo_saida DATE CHECK(periodo_saida > periodo_entrada AND periodo_saida <= CURRENT_DATE), -- pode mudar
	versao BIGINT NOT NULL DEFAULT 0,
	CONSTRAINT fk_liga_id FOREIGN KEY (liga_id) REFERENCES jardda_league.liga(liga_id),
	CONSTRAINT fk_clube_id FOREIGN KEY (clube_id) REFERENCES jardda_league.clube(clube_id)
);

CREATE TABLE jardda_league.clube_jogador(
	clube_jogador_id SERIAL PRIMARY KEY,
	clube_id INTEGER NOT NULL,
	jogador_id INTEGER NOT NULL,
	tipo_contrato_jogador VARCHAR(20) NOT NULL CHECK(tipo_contrato_jogador IN('emprestimo', 'definitivo', 'formacao')),
	clube_dono INTEGER CHECK((tipo_contrato_jogador = 'emprestimo' AND clube_dono <> clube_id AND clube_dono IS NOT NULL) OR (tipo_contrato_jogador <> 'emprestimo' AND clube_dono IS NULL)),
	inicio_contrato_jogador DATE NOT NULL CHECK(inicio_contrato_jogador >= '1900-01-01' AND inicio_contrato_jogador <= CURRENT_DATE),
	previsao_contrato_jogador DATE NOT NULL CHECK(previsao_contrato_jogador >= inicio_contrato_jogador AND previsao_contrato_jogador <= inicio_contrato_jogador + INTERVAL '10 YEARS'),
	termino_contrato_jogador DATE CHECK(termino_contrato_jogador > inicio_contrato_jogador AND termino_contrato_jogador <= CURRENT_DATE),
	valor_salario_jogador NUMERIC(10, 2) NOT NULL CHECK(valor_salario_jogador >= 0), -- valor anual em dólares $
	versao BIGINT NOT NULL DEFAULT 0,
	CONSTRAINT fk_clube_dono FOREIGN KEY (clube_dono) REFERENCES jardda_league.clube(clube_id),
	CONSTRAINT fk_clube_id FOREIGN KEY (clube_id) REFERENCES jardda_league.clube(clube_id),
	CONSTRAINT fk_jogador_id FOREIGN KEY (jogador_id) REFERENCES jardda_league.jogador(jogador_id)
);

CREATE TABLE jardda_league.clube_tecnico(
	clube_tecnico_id SERIAL PRIMARY KEY,
	clube_id INTEGER NOT NULL,
	tecnico_id INTEGER NOT NULL,
	tipo_contrato_tecnico VARCHAR(20) NOT NULL CHECK(tipo_contrato_tecnico IN('definitivo', 'interino')),
	inicio_contrato_tecnico DATE NOT NULL CHECK(inicio_contrato_tecnico >= '1900-01-01' AND inicio_contrato_tecnico <= CURRENT_DATE),
	previsao_contrato_tecnico DATE NOT NULL CHECK(previsao_contrato_tecnico >= inicio_contrato_tecnico AND previsao_contrato_tecnico <= inicio_contrato_tecnico + INTERVAL '10 YEARS' ),
	termino_contrato_tecnico DATE CHECK(termino_contrato_tecnico > inicio_contrato_tecnico AND termino_contrato_tecnico <= CURRENT_DATE),
	valor_salario_tecnico NUMERIC(10, 2) NOT NULL CHECK(valor_salario_tecnico >= 0), -- valor anual em dólares $
	versao BIGINT NOT NULL DEFAULT 0,
	CONSTRAINT fk_clube_id FOREIGN KEY (clube_id) REFERENCES jardda_league.clube(clube_id),
	CONSTRAINT fk_tecnico_id FOREIGN KEY (tecnico_id) REFERENCES jardda_league.tecnico(tecnico_id)
);

CREATE TABLE jardda_league.partida(
	partida_id SERIAL PRIMARY KEY,
	time_1_id INTEGER NOT NULL,
	time_2_id INTEGER NOT NULL CHECK(time_2_id <> time_1_id),
	liga_partida INTEGER NOT NULL,
	estadio_id INTEGER, -- pode ser null se o estádio não for cadastrado
	data_partida DATE NOT NULL CHECK(data_partida >= '1900-01-01' AND data_partida <= CURRENT_DATE),
	publico_partida INTEGER NOT NULL CHECK(publico_partida >= 0),
	rodada_partida INTEGER, -- pode ser null se for amistoso ou tira-teima
	versao BIGINT NOT NULL DEFAULT 0,
	UNIQUE(time_1_id, time_2_id, data_partida),
	CONSTRAINT fk_time_1_id FOREIGN KEY (time_1_id) REFERENCES jardda_league.clube(clube_id),
	CONSTRAINT fk_time_2_id FOREIGN KEY (time_2_id) REFERENCES jardda_league.clube(clube_id),
	CONSTRAINT fk_liga_partida FOREIGN KEY (liga_partida) REFERENCES jardda_league.liga(liga_id),
	CONSTRAINT fk_estadio_id FOREIGN KEY (estadio_id) REFERENCES jardda_league.estadio(estadio_id)
);

CREATE TABLE jardda_league.estatistica_partida(
	partida_id INTEGER PRIMARY KEY,
	time_1_gols INTEGER NOT NULL CHECK(time_1_gols >= 0),
	time_2_gols INTEGER NOT NULL CHECK(time_2_gols >= 0),
	time_1_cartoes INTEGER NOT NULL CHECK(time_1_cartoes >= 0),
	time_2_cartoes INTEGER NOT NULL CHECK(time_2_cartoes >= 0),
	time_1_chutes INTEGER NOT NULL CHECK(time_1_chutes >= 0),
	time_2_chutes INTEGER NOT NULL CHECK(time_2_chutes >= 0),
	versao BIGINT NOT NULL DEFAULT 0,
	CONSTRAINT fk_partida_id FOREIGN KEY (partida_id) REFERENCES jardda_league.partida(partida_id)
);

CREATE UNIQUE INDEX jogador_contrato_ativo ON jardda_league.clube_jogador(jogador_id)
WHERE termino_contrato_jogador IS NULL AND tipo_contrato_jogador <> 'emprestimo';

CREATE UNIQUE INDEX jogador_emprestimo_ativo ON jardda_league.clube_jogador(jogador_id)
WHERE termino_contrato_jogador IS NULL AND tipo_contrato_jogador =  'emprestimo';

CREATE UNIQUE INDEX tecnico_contrato_ativo ON jardda_league.clube_tecnico(tecnico_id)
WHERE termino_contrato_tecnico IS NULL;

CREATE UNIQUE INDEX clube_tecnico_ativo ON jardda_league.clube_tecnico(clube_id)
WHERE termino_contrato_tecnico IS NULL;

CREATE UNIQUE INDEX clube_liga_ativo ON jardda_league.clube_liga(clube_id, liga_id)
WHERE periodo_saida IS NULL;

-- 2 - Tabelas do object storage
CREATE TABLE jardda_league.midia(
	midia_id SERIAL PRIMARY KEY,
	chave VARCHAR(500) NOT NULL UNIQUE,
	tamanho_bytes BIGINT NOT NULL CHECK(tamanho_bytes > 0), -- em bytes
	data_criacao_midia DATE CHECK(data_criacao_midia >= '1900-01-01' AND data_criacao_midia <= CURRENT_DATE), -- aqui a ideia é ser a data que foi tirada a mídia, não que foi subida no banco
	data_registro DATE NOT NULL DEFAULT CURRENT_DATE CHECK(data_registro >= '1900-01-01' AND data_registro <= CURRENT_DATE)
	);

CREATE TABLE jardda_league.clube_imagem(
	clube_imagem_id SERIAL PRIMARY KEY,
	midia_id INTEGER NOT NULL UNIQUE,
	clube_id INTEGER NOT NULL,
	midia_sendo_utilizada BOOLEAN DEFAULT TRUE NOT NULL,
	CONSTRAINT fk_midia_id FOREIGN KEY (midia_id) REFERENCES jardda_league.midia(midia_id),
	CONSTRAINT fk_clube_id FOREIGN KEY (clube_id) REFERENCES jardda_league.clube(clube_id)
);

CREATE UNIQUE INDEX imagem_atual_clube ON jardda_league.clube_imagem(clube_id) WHERE midia_sendo_utilizada IS true;

-- 3 - Grants (sem o ALTER DEFAULT PRIVILEGES: a role neondb_owner não existe no teste)
GRANT USAGE ON SCHEMA jardda_league TO normal_user, admin;
GRANT SELECT ON ALL TABLES IN SCHEMA jardda_league TO normal_user;
GRANT ALL PRIVILEGES ON ALL TABLES IN SCHEMA jardda_league TO admin;
GRANT ALL PRIVILEGES ON ALL SEQUENCES IN SCHEMA jardda_league TO admin;

-- 4 - Políticas de RLS

-- pais
CREATE POLICY pais_admin_all ON jardda_league.pais
    FOR ALL TO admin
    USING (true) WITH CHECK (true);

CREATE POLICY pais_normal_user_select ON jardda_league.pais
    FOR SELECT TO normal_user
    USING (true);

-- cidade
CREATE POLICY cidade_admin_all ON jardda_league.cidade
    FOR ALL TO admin
    USING (true) WITH CHECK (true);

CREATE POLICY cidade_normal_user_select ON jardda_league.cidade
    FOR SELECT TO normal_user
    USING (true);

-- clube
CREATE POLICY clube_admin_all ON jardda_league.clube
    FOR ALL TO admin
    USING (true) WITH CHECK (true);

CREATE POLICY clube_normal_user_select ON jardda_league.clube
    FOR SELECT TO normal_user
    USING (true);

-- liga
CREATE POLICY liga_admin_all ON jardda_league.liga
    FOR ALL TO admin
    USING (true) WITH CHECK (true);

CREATE POLICY liga_normal_user_select ON jardda_league.liga
    FOR SELECT TO normal_user
    USING (true);

-- estadio
CREATE POLICY estadio_admin_all ON jardda_league.estadio
    FOR ALL TO admin
    USING (true) WITH CHECK (true);

CREATE POLICY estadio_normal_user_select ON jardda_league.estadio
    FOR SELECT TO normal_user
    USING (true);

-- tecnico
CREATE POLICY tecnico_admin_all ON jardda_league.tecnico
    FOR ALL TO admin
    USING (true) WITH CHECK (true);

CREATE POLICY tecnico_normal_user_select ON jardda_league.tecnico
    FOR SELECT TO normal_user
    USING (true);

-- jogador
CREATE POLICY jogador_admin_all ON jardda_league.jogador
    FOR ALL TO admin
    USING (true) WITH CHECK (true);

CREATE POLICY jogador_normal_user_select ON jardda_league.jogador
    FOR SELECT TO normal_user
    USING (true);

-- clube_liga
CREATE POLICY clube_liga_admin_all ON jardda_league.clube_liga
    FOR ALL TO admin
    USING (true) WITH CHECK (true);

CREATE POLICY clube_liga_normal_user_select ON jardda_league.clube_liga
    FOR SELECT TO normal_user
    USING (true);

-- clube_jogador
CREATE POLICY clube_jogador_admin_all ON jardda_league.clube_jogador
    FOR ALL TO admin
    USING (true) WITH CHECK (true);

CREATE POLICY clube_jogador_normal_user_select ON jardda_league.clube_jogador
    FOR SELECT TO normal_user
    USING (true);

-- clube_tecnico
CREATE POLICY clube_tecnico_admin_all ON jardda_league.clube_tecnico
    FOR ALL TO admin
    USING (true) WITH CHECK (true);

CREATE POLICY clube_tecnico_normal_user_select ON jardda_league.clube_tecnico
    FOR SELECT TO normal_user
    USING (true);

-- partida
CREATE POLICY partida_admin_all ON jardda_league.partida
    FOR ALL TO admin
    USING (true) WITH CHECK (true);

CREATE POLICY partida_normal_user_select ON jardda_league.partida
    FOR SELECT TO normal_user
    USING (true);

-- estatistica_partida
CREATE POLICY estatistica_partida_admin_all ON jardda_league.estatistica_partida
    FOR ALL TO admin
    USING (true) WITH CHECK (true);

CREATE POLICY estatistica_partida_normal_user_select ON jardda_league.estatistica_partida
    FOR SELECT TO normal_user
    USING (true);

-- midia
CREATE POLICY midia_admin_all ON jardda_league.midia
    FOR ALL TO admin
    USING (true) WITH CHECK (true);

CREATE POLICY midia_normal_user_select ON jardda_league.midia
    FOR SELECT TO normal_user
    USING (true);

-- clube_imagem
CREATE POLICY clube_imagem_admin_all ON jardda_league.clube_imagem
    FOR ALL TO admin
    USING (true) WITH CHECK (true);

CREATE POLICY clube_imagem_normal_user_select ON jardda_league.clube_imagem
    FOR SELECT TO normal_user
    USING (true);


-- 5 - Ativa o RLS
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
