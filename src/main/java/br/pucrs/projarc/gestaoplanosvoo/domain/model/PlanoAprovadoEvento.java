package br.pucrs.projarc.gestaoplanosvoo.domain.model;

import br.pucrs.projarc.gestaoplanosvoo.domain.model.aeronave.Aeronave;
import br.pucrs.projarc.gestaoplanosvoo.domain.model.aeronave.AeronaveCarga;
import br.pucrs.projarc.gestaoplanosvoo.domain.model.aeronave.AeronaveParticular;
import br.pucrs.projarc.gestaoplanosvoo.domain.model.aeronave.AeronavePassageiros;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record PlanoAprovadoEvento(
        UUID eventoId,
        String versaoContrato,
        Long planoId,
        LocalDateTime aprovadoEm,
        PilotoSnapshot piloto,
        AeronaveSnapshot aeronave,
        String origemCodigo,
        String origemNome,
        String destinoCodigo,
        String destinoNome,
        LocalDateTime dataHoraPartida,
        LocalDateTime chegadaPrevista,
        List<TrechoSnapshot> trechos) {

    public static final String VERSAO_ATUAL = "1.0";

    public record PilotoSnapshot(Long id, String nome) {
    }

    public record AeronaveSnapshot(
            String prefixo,
            String categoria,
            double velocidadeCruzeiroKmh,
            double autonomiaKm,
            double autonomiaSeguraKm,
            String empresaManutencao,
            String companhiaAerea,
            Integer capacidadePassageiros,
            Double capacidadeToneladas) {
    }

    public record PousoSnapshot(
            String aeroportoCodigo,
            int vagaNumero,
            int permanenciaMin,
            LocalDateTime fimPermanencia) {
    }

    public record TrechoSnapshot(
            int ordem,
            String aeroviaId,
            String origemCodigo,
            String destinoCodigo,
            double distanciaKm,
            int altitudePes,
            LocalDateTime horarioEntrada,
            long duracaoMin,
            LocalDateTime horarioChegada,
            String passagem,
            PousoSnapshot pouso) {
    }

    /**
     * Gera o snapshot imutável do plano aprovado. O {@code eventoId} é determinístico a partir do
     * {@code planoId} para garantir idempotência mesmo em reenvios ou reinicializações.
     */
    public static PlanoAprovadoEvento de(PlanoDeVoo plano, LocalDateTime aprovadoEm) {
        UUID eventoId = UUID.nameUUIDFromBytes(("plano-aprovado-" + plano.getId()).getBytes(StandardCharsets.UTF_8));
        Aeronave a = plano.getAeronave();
        double vel = a.getVelocidadeCruzeiroKmh();

        AeronaveSnapshot aeronave = switch (a) {
            case AeronaveParticular p -> new AeronaveSnapshot(
                    p.getPrefixo(), p.categoria(), vel, p.getAutonomiaKm(), p.autonomiaSegura(),
                    p.getEmpresaManutencao(), null, null, null);
            case AeronavePassageiros p -> new AeronaveSnapshot(
                    p.getPrefixo(), p.categoria(), vel, p.getAutonomiaKm(), p.autonomiaSegura(),
                    null, p.getCompanhiaAerea(), p.getCapacidadePassageiros(), null);
            case AeronaveCarga c -> new AeronaveSnapshot(
                    c.getPrefixo(), c.categoria(), vel, c.getAutonomiaKm(), c.autonomiaSegura(),
                    null, c.getCompanhiaAerea(), null, c.getCapacidadeToneladas());
            default -> new AeronaveSnapshot(
                    a.getPrefixo(), a.categoria(), vel, a.getAutonomiaKm(), a.autonomiaSegura(),
                    null, null, null, null);
        };

        List<TrechoSnapshot> trechos = plano.getTrechos().stream().map(t -> {
            LocalDateTime chegada = t.horarioChegada(vel);
            PousoSnapshot pouso = t.getPouso()
                    .map(po -> new PousoSnapshot(po.vaga().getAeroportoCodigo(), po.vaga().getNumero(),
                            po.permanenciaMin(), po.fimPermanencia(chegada)))
                    .orElse(null);
            return new TrechoSnapshot(
                    t.getOrdem(),
                    t.getAerovia().getId(),
                    t.getAerovia().getOrigem().getCodigo(),
                    t.getAerovia().getDestino().getCodigo(),
                    t.getAerovia().getDistanciaKm(),
                    t.getAltitude().pes(),
                    t.getHorarioEntrada(),
                    t.duracao(vel).toMinutes(),
                    chegada,
                    t.temPouso() ? "POUSO" : "SOBREVOO",
                    pouso);
        }).toList();

        LocalDateTime chegadaPrevista = plano.getTrechos().isEmpty()
                ? null
                : plano.getTrechos().getLast().horarioChegada(vel);

        return new PlanoAprovadoEvento(
                eventoId,
                VERSAO_ATUAL,
                plano.getId(),
                aprovadoEm,
                new PilotoSnapshot(plano.getPiloto().getId(), plano.getPiloto().getNome()),
                aeronave,
                plano.getOrigem().getCodigo(),
                plano.getOrigem().getNome(),
                plano.getDestino().getCodigo(),
                plano.getDestino().getNome(),
                plano.getDataHoraPartida(),
                chegadaPrevista,
                trechos);
    }
}
