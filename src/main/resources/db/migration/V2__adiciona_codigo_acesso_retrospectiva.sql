ALTER TABLE retrospectiva ADD COLUMN codigo_acesso uuid;

UPDATE retrospectiva SET codigo_acesso = gen_random_uuid() WHERE codigo_acesso IS NULL;

ALTER TABLE retrospectiva ALTER COLUMN codigo_acesso SET NOT NULL;

ALTER TABLE retrospectiva ADD CONSTRAINT uk_retrospectiva_codigo_acesso UNIQUE (codigo_acesso);