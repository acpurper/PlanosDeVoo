package br.pucrs.projarc.cadastromalha.application.usecases;

import br.pucrs.projarc.cadastromalha.application.dto.response.AeroviaResponse;
import br.pucrs.projarc.cadastromalha.domain.exception.RecursoNaoEncontradoException;
import br.pucrs.projarc.cadastromalha.domain.repository.CadastroMalhaRepositoryPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class ConsultarAeroviasUseCase {

    private final CadastroMalhaRepositoryPort malha;

    public ConsultarAeroviasUseCase(CadastroMalhaRepositoryPort malha) {
        this.malha = malha;
    }

    public List<AeroviaResponse> listar(String origem, String destino) {
        String codOrigem = normalizar(origem);
        String codDestino = normalizar(destino);
        return malha.listarAerovias(codOrigem, codDestino).stream().map(AeroviaResponse::de).toList();
    }

    public AeroviaResponse buscar(String id) {
        return malha.buscarAerovia(id.trim()).map(AeroviaResponse::de)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Aerovia " + id + " não encontrada."));
    }

    private static String normalizar(String codigo) {
        return (codigo == null || codigo.isBlank()) ? null : codigo.trim().toUpperCase();
    }
}

