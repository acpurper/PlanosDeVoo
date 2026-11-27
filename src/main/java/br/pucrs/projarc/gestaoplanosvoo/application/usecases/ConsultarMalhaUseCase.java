package br.pucrs.projarc.gestaoplanosvoo.application.usecases;

import br.pucrs.projarc.gestaoplanosvoo.application.dto.response.AeronaveDetalheResponse;
import br.pucrs.projarc.gestaoplanosvoo.application.dto.response.AeroportoResponse;
import br.pucrs.projarc.gestaoplanosvoo.application.dto.response.AeroviaResponse;
import br.pucrs.projarc.gestaoplanosvoo.application.dto.response.PilotoResponse;
import br.pucrs.projarc.gestaoplanosvoo.domain.exception.RecursoNaoEncontradoException;
import br.pucrs.projarc.gestaoplanosvoo.domain.repository.FrotaPilotosRepositoryPort;
import br.pucrs.projarc.gestaoplanosvoo.domain.repository.MalhaAereaPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class ConsultarMalhaUseCase {

    private final MalhaAereaPort malha;
    private final FrotaPilotosRepositoryPort frotaPilotos;

    public ConsultarMalhaUseCase(MalhaAereaPort malha, FrotaPilotosRepositoryPort frotaPilotos) {
        this.malha = malha;
        this.frotaPilotos = frotaPilotos;
    }

    public List<AeroportoResponse> aeroportos() {
        return malha.listarAeroportos().stream().map(AeroportoResponse::de).toList();
    }

    public AeroportoResponse aeroporto(String codigo) {
        return malha.buscarAeroporto(codigo).map(AeroportoResponse::de)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Aeroporto " + codigo + " não encontrado."));
    }

    public List<AeroviaResponse> aerovias() {
        return malha.listarAerovias().stream().map(AeroviaResponse::de).toList();
    }

    public AeroviaResponse aerovia(String id) {
        return malha.buscarAerovia(id).map(AeroviaResponse::de)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Aerovia " + id + " não encontrada."));
    }

    public List<PilotoResponse> pilotos() {
        return frotaPilotos.listarPilotos().stream().map(PilotoResponse::de).toList();
    }

    public List<AeronaveDetalheResponse> aeronaves() {
        return frotaPilotos.listarAeronaves().stream().map(AeronaveDetalheResponse::de).toList();
    }

    public AeronaveDetalheResponse aeronave(String prefixo) {
        return frotaPilotos.buscarAeronave(prefixo).map(AeronaveDetalheResponse::de)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Aeronave " + prefixo + " não encontrada."));
    }
}
