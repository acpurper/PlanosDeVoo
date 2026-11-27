package br.pucrs.projarc.cadastromalha.application.usecases;

import br.pucrs.projarc.cadastromalha.application.dto.response.AeroportoResponse;
import br.pucrs.projarc.cadastromalha.application.dto.response.VagaResponse;
import br.pucrs.projarc.cadastromalha.domain.exception.RecursoNaoEncontradoException;
import br.pucrs.projarc.cadastromalha.domain.model.Aeroporto;
import br.pucrs.projarc.cadastromalha.domain.repository.CadastroMalhaRepositoryPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class ConsultarAeroportosUseCase {

    private final CadastroMalhaRepositoryPort malha;

    public ConsultarAeroportosUseCase(CadastroMalhaRepositoryPort malha) {
        this.malha = malha;
    }

    public List<AeroportoResponse> listar() {
        return malha.listarAeroportos().stream().map(AeroportoResponse::de).toList();
    }

    public AeroportoResponse buscar(String codigo) {
        return AeroportoResponse.de(carregar(codigo));
    }

    public List<VagaResponse> listarVagas(String codigo) {
        return carregar(codigo).getVagas().stream().map(VagaResponse::de).toList();
    }

    private Aeroporto carregar(String codigo) {
        String normalizado = codigo.trim().toUpperCase();
        return malha.buscarAeroporto(normalizado)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Aeroporto " + normalizado + " não encontrado."));
    }
}

