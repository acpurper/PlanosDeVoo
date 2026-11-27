package br.pucrs.projarc.cadastromalha.application.usecases;

import br.pucrs.projarc.cadastromalha.application.dto.request.CadastrarAeroviaRequest;
import br.pucrs.projarc.cadastromalha.application.dto.response.AeroviaResponse;
import br.pucrs.projarc.cadastromalha.domain.exception.RecursoDuplicadoException;
import br.pucrs.projarc.cadastromalha.domain.exception.RecursoNaoEncontradoException;
import br.pucrs.projarc.cadastromalha.domain.model.Aeroporto;
import br.pucrs.projarc.cadastromalha.domain.model.Aerovia;
import br.pucrs.projarc.cadastromalha.domain.repository.CadastroMalhaRepositoryPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CadastrarAeroviaUseCase {

    private final CadastroMalhaRepositoryPort malha;

    public CadastrarAeroviaUseCase(CadastroMalhaRepositoryPort malha) {
        this.malha = malha;
    }

    @Transactional
    public AeroviaResponse executar(CadastrarAeroviaRequest req) {
        String id = req.id().trim();
        if (malha.existeAerovia(id)) {
            throw new RecursoDuplicadoException("Aerovia " + id + " já está cadastrada.");
        }
        String codOrigem = req.origem().trim().toUpperCase();
        String codDestino = req.destino().trim().toUpperCase();

        Aeroporto origem = malha.buscarAeroporto(codOrigem)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Aeroporto de origem " + codOrigem + " não encontrado."));
        Aeroporto destino = malha.buscarAeroporto(codDestino)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Aeroporto de destino " + codDestino + " não encontrado."));

        Aerovia nova = new Aerovia(id, origem, destino, req.distanciaKm());
        return AeroviaResponse.de(malha.salvarAerovia(nova));
    }
}

