CREATE TABLE coluna (
    id INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    retrospectiva_id INTEGER NOT NULL REFERENCES retrospectiva(id) ON DELETE CASCADE,
    titulo VARCHAR(100) NOT NULL,
    ordem INTEGER NOT NULL CHECK (ordem >= 1),
    CONSTRAINT uk_coluna_retrospectiva_ordem UNIQUE (retrospectiva_id, ordem)
);
INSERT INTO coluna (retrospectiva_id, titulo, ordem)
SELECT r.id, c.titulo, c.ordem
FROM retrospectiva r
CROSS JOIN (VALUES
    ('O que foi bem', 1),
    ('O que pode melhorar', 2),
    ('Ações', 3)
) AS c(titulo, ordem);
