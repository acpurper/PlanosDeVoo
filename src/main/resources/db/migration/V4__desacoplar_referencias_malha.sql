-- Etapa 1: desacopla as tabelas de planos e reservas das tabelas de malha aérea
-- (aeroporto, vaga e aerovia), substituindo FKs por identificadores lógicos.

ALTER TABLE plano_voo DROP CONSTRAINT plano_voo_origem_fkey;
ALTER TABLE plano_voo DROP CONSTRAINT plano_voo_destino_fkey;

ALTER TABLE trecho DROP CONSTRAINT trecho_aerovia_id_fkey;
ALTER TABLE trecho DROP CONSTRAINT trecho_pouso_vaga_id_fkey;
ALTER TABLE trecho DROP CONSTRAINT ck_trecho_pouso;
ALTER TABLE trecho ADD COLUMN pouso_aeroporto_codigo VARCHAR(10);
ALTER TABLE trecho ADD COLUMN pouso_vaga_numero INT;

UPDATE trecho t
SET pouso_aeroporto_codigo = v.aeroporto_codigo,
    pouso_vaga_numero = v.numero
FROM vaga v
WHERE t.pouso_vaga_id = v.id;

ALTER TABLE trecho ADD CONSTRAINT ck_trecho_pouso CHECK (
    (pouso_aeroporto_codigo IS NULL) = (pouso_vaga_numero IS NULL)
    AND (pouso_vaga_numero IS NULL) = (pouso_permanencia_min IS NULL)
);

ALTER TABLE reserva_aerovia DROP CONSTRAINT reserva_aerovia_aerovia_id_fkey;

ALTER TABLE reserva_vaga DROP CONSTRAINT reserva_vaga_vaga_id_fkey;
ALTER TABLE reserva_vaga DROP CONSTRAINT uk_reserva_vaga_slot;
ALTER TABLE reserva_vaga ALTER COLUMN vaga_id DROP NOT NULL;
ALTER TABLE reserva_vaga ADD COLUMN aeroporto_codigo VARCHAR(10);
ALTER TABLE reserva_vaga ADD COLUMN vaga_numero INT;

UPDATE reserva_vaga rv
SET aeroporto_codigo = v.aeroporto_codigo,
    vaga_numero = v.numero
FROM vaga v
WHERE rv.vaga_id = v.id;

ALTER TABLE reserva_vaga ALTER COLUMN aeroporto_codigo SET NOT NULL;
ALTER TABLE reserva_vaga ALTER COLUMN vaga_numero SET NOT NULL;
ALTER TABLE reserva_vaga ADD CONSTRAINT uk_reserva_vaga_slot UNIQUE (aeroporto_codigo, vaga_numero, slot_inicio);
CREATE INDEX ix_reserva_vaga_aeroporto_slot ON reserva_vaga (aeroporto_codigo, slot_inicio);
