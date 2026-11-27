package br.pucrs.projarc.registroaprovacoes.application.dto;

import br.pucrs.projarc.registroaprovacoes.domain.model.RegistroAprovacao;
import br.pucrs.projarc.registroaprovacoes.domain.model.TrechoRegistrado;
import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record RegistroAprovacaoResponse(
        Long id,
        UUID eventoId,
        String versaoContrato,
        Long planoId,
        LocalDateTime aprovadoEm,
        LocalDateTime registradoEm,
        String criador,
        PilotoDto piloto,
        AeronaveDto aeronave,
        AeroportoDto origem,
        AeroportoDto destino,
        LocalDateTime dataHoraPartida,
        LocalDateTime chegadaPrevista,
        List<TrechoDto> trechos) {

    public record PilotoDto(Long id, String nome) {
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record AeronaveDto(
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

    public record AeroportoDto(String codigo, String nome) {
    }

    public record PousoDto(
            String aeroportoCodigo,
            int vagaNumero,
            int permanenciaMin,
            LocalDateTime fimPermanencia) {
    }

    @JsonInclude(JsonInclude.Include.NON_NULL)
    public record TrechoDto(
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
            PousoDto pouso) {
    }

    public static RegistroAprovacaoResponse de(RegistroAprovacao r) {
        List<TrechoDto> trechos = r.trechos().stream().map(RegistroAprovacaoResponse::trecho).toList();
        return new RegistroAprovacaoResponse(
                r.id(),
                r.eventoId(),
                r.versaoContrato(),
                r.planoId(),
                r.aprovadoEm(),
                r.registradoEm(),
                r.criador(),
                new PilotoDto(r.pilotoId(), r.pilotoNome()),
                new AeronaveDto(
                        r.aeronavePrefixo(),
                        r.aeronaveCategoria(),
                        r.aeronaveVelocidadeKmh(),
                        r.aeronaveAutonomiaKm(),
                        r.aeronaveAutonomiaSeguraKm(),
                        r.aeronaveEmpresaManutencao(),
                        r.aeronaveCompanhiaAerea(),
                        r.aeronaveCapacidadePassageiros(),
                        r.aeronaveCapacidadeToneladas()),
                new AeroportoDto(r.origemCodigo(), r.origemNome()),
                new AeroportoDto(r.destinoCodigo(), r.destinoNome()),
                r.dataHoraPartida(),
                r.chegadaPrevista(),
                trechos);
    }

    private static TrechoDto trecho(TrechoRegistrado t) {
        PousoDto pouso = t.pousoVagaNumero() == null ? null
                : new PousoDto(t.pousoAeroportoCodigo(), t.pousoVagaNumero(),
                        t.pousoPermanenciaMin(), t.pousoFimPermanencia());
        return new TrechoDto(
                t.ordem(),
                t.aeroviaId(),
                t.origemCodigo(),
                t.destinoCodigo(),
                t.distanciaKm(),
                t.altitudePes(),
                t.horarioEntrada(),
                t.duracaoMin(),
                t.horarioChegada(),
                t.passagem(),
                pouso);
    }
}
