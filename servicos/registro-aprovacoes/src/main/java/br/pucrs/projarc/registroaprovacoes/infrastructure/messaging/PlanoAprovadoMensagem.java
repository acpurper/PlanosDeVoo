package br.pucrs.projarc.registroaprovacoes.infrastructure.messaging;

import br.pucrs.projarc.registroaprovacoes.domain.model.RegistroAprovacao;
import br.pucrs.projarc.registroaprovacoes.domain.model.TrechoRegistrado;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public record PlanoAprovadoMensagem(
        UUID eventoId,
        String versaoContrato,
        Long planoId,
        LocalDateTime aprovadoEm,
        String criador,
        PilotoMsg piloto,
        AeronaveMsg aeronave,
        String origemCodigo,
        String origemNome,
        String destinoCodigo,
        String destinoNome,
        LocalDateTime dataHoraPartida,
        LocalDateTime chegadaPrevista,
        List<TrechoMsg> trechos) {

    public record PilotoMsg(Long id, String nome) {
    }

    public record AeronaveMsg(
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

    public record PousoMsg(
            String aeroportoCodigo,
            int vagaNumero,
            int permanenciaMin,
            LocalDateTime fimPermanencia) {
    }

    public record TrechoMsg(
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
            PousoMsg pouso) {
    }

    public RegistroAprovacao paraDominio(LocalDateTime registradoEm) {
        Objects.requireNonNull(eventoId, "eventoId ausente");
        Objects.requireNonNull(planoId, "planoId ausente");
        Objects.requireNonNull(aprovadoEm, "aprovadoEm ausente");
        Objects.requireNonNull(piloto, "piloto ausente");
        Objects.requireNonNull(aeronave, "aeronave ausente");

        List<TrechoRegistrado> lista = trechos == null ? List.of() : trechos.stream()
                .map(t -> new TrechoRegistrado(
                        t.ordem(), t.aeroviaId(), t.origemCodigo(), t.destinoCodigo(),
                        t.distanciaKm(), t.altitudePes(), t.horarioEntrada(), t.duracaoMin(),
                        t.horarioChegada(), t.passagem(),
                        t.pouso() == null ? null : t.pouso().aeroportoCodigo(),
                        t.pouso() == null ? null : t.pouso().vagaNumero(),
                        t.pouso() == null ? null : t.pouso().permanenciaMin(),
                        t.pouso() == null ? null : t.pouso().fimPermanencia()))
                .toList();

        return new RegistroAprovacao(
                null,
                eventoId,
                versaoContrato == null ? "1.0" : versaoContrato,
                planoId,
                aprovadoEm,
                registradoEm,
                (criador == null || criador.isBlank()) ? "nao-informado" : criador,
                piloto.id(),
                piloto.nome(),
                aeronave.prefixo(),
                aeronave.categoria(),
                aeronave.velocidadeCruzeiroKmh(),
                aeronave.autonomiaKm(),
                aeronave.autonomiaSeguraKm(),
                aeronave.empresaManutencao(),
                aeronave.companhiaAerea(),
                aeronave.capacidadePassageiros(),
                aeronave.capacidadeToneladas(),
                origemCodigo,
                origemNome == null ? origemCodigo : origemNome,
                destinoCodigo,
                destinoNome == null ? destinoCodigo : destinoNome,
                dataHoraPartida,
                chegadaPrevista,
                lista);
    }
}
