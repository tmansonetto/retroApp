CREATE TABLE participante (
    id INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    retrospectiva_id INTEGER NOT NULL REFERENCES retrospectiva(id) ON DELETE CASCADE,
    identificador_secreto UUID NOT NULL,
    apelido VARCHAR(30),
    data_criacao TIMESTAMPTZ NOT NULL DEFAULT now(),
    CONSTRAINT uk_participante_identificador_secreto UNIQUE (identificador_secreto)
);

CREATE TABLE cartao (
    id INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    coluna_id INTEGER NOT NULL REFERENCES coluna(id) ON DELETE CASCADE,
    participante_id INTEGER NOT NULL REFERENCES participante(id) ON DELETE CASCADE,
    texto VARCHAR(300) NOT NULL,
    data_criacao TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_cartao_coluna ON cartao (coluna_id);
CREATE INDEX idx_cartao_participante ON cartao (participante_id);
CREATE INDEX idx_participante_retrospectiva ON participante (retrospectiva_id);