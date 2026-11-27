package br.pucrs.projarc.gestaoplanosvoo.application.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.LocalDateTime;
import java.util.UUID;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record OutboxStatusResponse(
        UUID eventoId,
        Long planoId,
        String versaoContrato,
        String status,
        int tentativas,
        LocalDateTime criadoEm,
        LocalDateTime publicadoEm,
        String ultimoErro) {
}
