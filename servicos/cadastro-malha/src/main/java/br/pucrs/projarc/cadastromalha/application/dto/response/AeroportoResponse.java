package br.pucrs.projarc.cadastromalha.application.dto.response;

import br.pucrs.projarc.cadastromalha.domain.model.Aeroporto;

import java.util.List;

public record AeroportoResponse(String codigo, String nome, int totalVagas, List<VagaResponse> vagas) {

    public static AeroportoResponse de(Aeroporto a) {
        List<VagaResponse> vagas = a.getVagas().stream().map(VagaResponse::de).toList();
        return new AeroportoResponse(a.getCodigo(), a.getNome(), vagas.size(), vagas);
    }
}

