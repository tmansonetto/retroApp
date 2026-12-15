ALTER TABLE retrospectiva
    ADD COLUMN max_votos_por_participante INTEGER NOT NULL DEFAULT 3
        CHECK (max_votos_por_participante >= 1),
    ADD COLUMN cartoes_ocultos BOOLEAN NOT NULL DEFAULT TRUE,
    ADD COLUMN votacao_habilitada BOOLEAN NOT NULL DEFAULT FALSE,
    ADD COLUMN contagem_votos_visivel BOOLEAN NOT NULL DEFAULT FALSE,
    ADD CONSTRAINT ck_retrospectiva_votacao_exige_cartoes_revelados
        CHECK (NOT (votacao_habilitada AND cartoes_ocultos));