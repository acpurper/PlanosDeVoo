package br.pucrs.projarc.registroaprovacoes.domain.model;

import java.time.LocalDateTime;

public record TrechoRegistrado(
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
        String pousoAeroportoCodigo,
        Integer pousoVagaNumero,
        Integer pousoPermanenciaMin,
        LocalDateTime pousoFimPermanencia) {
}
