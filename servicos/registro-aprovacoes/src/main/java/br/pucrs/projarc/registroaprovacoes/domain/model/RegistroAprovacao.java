package br.pucrs.projarc.registroaprovacoes.domain.model;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record RegistroAprovacao(
        Long id,
        UUID eventoId,
        String versaoContrato,
        Long planoId,
        LocalDateTime aprovadoEm,
        LocalDateTime registradoEm,
        String criador,
        Long pilotoId,
        String pilotoNome,
        String aeronavePrefixo,
        String aeronaveCategoria,
        double aeronaveVelocidadeKmh,
        double aeronaveAutonomiaKm,
        double aeronaveAutonomiaSeguraKm,
        String aeronaveEmpresaManutencao,
        String aeronaveCompanhiaAerea,
        Integer aeronaveCapacidadePassageiros,
        Double aeronaveCapacidadeToneladas,
        String origemCodigo,
        String origemNome,
        String destinoCodigo,
        String destinoNome,
        LocalDateTime dataHoraPartida,
        LocalDateTime chegadaPrevista,
        List<TrechoRegistrado> trechos) {
}
