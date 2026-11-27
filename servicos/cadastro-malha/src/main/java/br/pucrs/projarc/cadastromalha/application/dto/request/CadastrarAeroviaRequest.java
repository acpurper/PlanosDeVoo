package br.pucrs.projarc.cadastromalha.application.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CadastrarAeroviaRequest(
        @Schema(example = "R9") @NotBlank String id,
        @Schema(example = "GRU") @NotBlank String origem,
        @Schema(example = "GIG") @NotBlank String destino,
        @Schema(example = "358") @NotNull @Positive Double distanciaKm) {
}

