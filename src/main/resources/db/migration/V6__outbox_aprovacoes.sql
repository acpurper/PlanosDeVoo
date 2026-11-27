-- Etapa 4: identificação do criador do plano e tabela de outbox transacional
-- para publicação recuperável das aprovações no RabbitMQ.

ALTER TABLE plano_voo ADD COLUMN criador VARCHAR(120) NOT NULL DEFAULT 'nao-informado';

CREATE TABLE evento_aprovacao_outbox (
    evento_id        UUID         PRIMARY KEY,
    plano_id         BIGINT       NOT NULL UNIQUE REFERENCES plano_voo (id),
    versao_contrato  VARCHAR(20)  NOT NULL,
    payload          TEXT         NOT NULL,
    criado_em        TIMESTAMP    NOT NULL,
    status           VARCHAR(20)  NOT NULL CHECK (status IN ('PENDENTE', 'PUBLICADO', 'FALHA_ENVIO')),
    tentativas       INT          NOT NULL DEFAULT 0,
    publicado_em     TIMESTAMP,
    ultimo_erro      TEXT
);
CREATE INDEX ix_outbox_status_criado ON evento_aprovacao_outbox (status, criado_em);
