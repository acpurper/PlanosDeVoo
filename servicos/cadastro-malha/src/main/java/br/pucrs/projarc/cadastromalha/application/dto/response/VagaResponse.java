package br.pucrs.projarc.cadastromalha.application.dto.response;

import br.pucrs.projarc.cadastromalha.domain.model.Vaga;

public record VagaResponse(Long id, String aeroportoCodigo, int numero) {

    public static VagaResponse de(Vaga v) {
        return new VagaResponse(v.getId(), v.getAeroportoCodigo(), v.getNumero());
    }
}

