CREATE TABLE retrospectiva(
    id INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    titulo VARCHAR(120) NOT NULL,
    descricao VARCHAR(500),
    status VARCHAR(20) NOT NULL DEFAULT 'ABERTA'
        CHECK (status IN ('ABERTA', 'ENCERRADA')),
    data_criacao TIMESTAMPTZ NOT NULL DEFAULT now(),
    data_encerramento TIMESTAMPTZ
);