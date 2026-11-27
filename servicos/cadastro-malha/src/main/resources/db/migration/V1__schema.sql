CREATE TABLE aeroporto (
    codigo  VARCHAR(10)  PRIMARY KEY,
    nome    VARCHAR(200) NOT NULL
);

CREATE TABLE vaga (
    id                BIGSERIAL   PRIMARY KEY,
    aeroporto_codigo  VARCHAR(10) NOT NULL REFERENCES aeroporto (codigo),
    numero            INT         NOT NULL CHECK (numero > 0),
    CONSTRAINT uk_vaga_aeroporto_numero UNIQUE (aeroporto_codigo, numero)
);

CREATE TABLE aerovia (
    id           VARCHAR(20)   PRIMARY KEY,
    origem       VARCHAR(10)   NOT NULL REFERENCES aeroporto (codigo),
    destino      VARCHAR(10)   NOT NULL REFERENCES aeroporto (codigo),
    distancia_km NUMERIC(10,2) NOT NULL CHECK (distancia_km > 0),
    CONSTRAINT ck_aerovia_orientada CHECK (origem <> destino)
);
CREATE INDEX ix_aerovia_origem_destino ON aerovia (origem, destino);

