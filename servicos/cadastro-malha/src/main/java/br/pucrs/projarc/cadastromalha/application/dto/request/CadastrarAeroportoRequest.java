package br.pucrs.projarc.cadastromalha.application.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CadastrarAeroportoRequest(
        @Schema(example = "GIG") @NotBlank String codigo,
        @Schema(example = "Aeroporto Internacional do Rio de Janeiro/Galeão") @NotBlank String nome,
        @Schema(example = "30") @NotNull @Positive Integer quantidadeVagas) {
}

