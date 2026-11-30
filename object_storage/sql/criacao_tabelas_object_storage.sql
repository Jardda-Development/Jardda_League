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
