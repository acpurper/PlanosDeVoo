-- Banco exclusivo do microsserviço registro-aprovacoes.
-- As restrições UNIQUE em evento_id e plano_id garantem idempotência contra reentregas.

CREATE TABLE registro_aprovacao (
    id                           BIGSERIAL     PRIMARY KEY,
    evento_id                    UUID          NOT NULL UNIQUE,
    versao_contrato              VARCHAR(20)   NOT NULL,
    plano_id                     BIGINT        NOT NULL UNIQUE,
    aprovado_em                  TIMESTAMP     NOT NULL,
    registrado_em                TIMESTAMP     NOT NULL,
    criador                      VARCHAR(120)  NOT NULL,
    piloto_id                    BIGINT        NOT NULL,
    piloto_nome                  VARCHAR(200)  NOT NULL,
    aeronave_prefixo             VARCHAR(10)   NOT NULL,
    aeronave_categoria           VARCHAR(30)   NOT NULL,
    aeronave_velocidade_kmh      NUMERIC(10,2) NOT NULL,
    aeronave_autonomia_km        NUMERIC(10,2) NOT NULL,
    aeronave_autonomia_segura_km NUMERIC(10,2) NOT NULL,
    aeronave_empresa_manutencao  VARCHAR(200),
    aeronave_companhia_aerea     VARCHAR(200),
    aeronave_cap_passageiros     INT,
    aeronave_cap_toneladas       NUMERIC(10,2),
    origem_codigo                VARCHAR(10)   NOT NULL,
    origem_nome                  VARCHAR(200)  NOT NULL,
    destino_codigo               VARCHAR(10)   NOT NULL,
    destino_nome                 VARCHAR(200)  NOT NULL,
    data_hora_partida            TIMESTAMP     NOT NULL,
    chegada_prevista             TIMESTAMP
);

CREATE TABLE registro_aprovacao_trecho (
    id                      BIGSERIAL     PRIMARY KEY,
    registro_id             BIGINT        NOT NULL REFERENCES registro_aprovacao (id) ON DELETE CASCADE,
    ordem                   INT           NOT NULL,
    aerovia_id              VARCHAR(20)   NOT NULL,
    origem_codigo           VARCHAR(10)   NOT NULL,
    destino_codigo          VARCHAR(10)   NOT NULL,
    distancia_km            NUMERIC(10,2) NOT NULL,
    altitude_pes            INT           NOT NULL,
    horario_entrada         TIMESTAMP     NOT NULL,
    duracao_min             BIGINT        NOT NULL,
    horario_chegada         TIMESTAMP     NOT NULL,
    passagem                VARCHAR(20)   NOT NULL,
    pouso_aeroporto_codigo  VARCHAR(10),
    pouso_vaga_numero       INT,
    pouso_permanencia_min   INT,
    pouso_fim_permanencia   TIMESTAMP
);
CREATE INDEX ix_registro_trecho_registro ON registro_aprovacao_trecho (registro_id);
