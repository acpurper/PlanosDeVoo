package br.pucrs.projarc.cadastromalha.application.usecases;

import br.pucrs.projarc.cadastromalha.application.dto.request.CadastrarAeroportoRequest;
import br.pucrs.projarc.cadastromalha.application.dto.response.AeroportoResponse;
import br.pucrs.projarc.cadastromalha.domain.exception.RecursoDuplicadoException;
import br.pucrs.projarc.cadastromalha.domain.model.Aeroporto;
import br.pucrs.projarc.cadastromalha.domain.repository.CadastroMalhaRepositoryPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CadastrarAeroportoUseCase {

    private final CadastroMalhaRepositoryPort malha;

    public CadastrarAeroportoUseCase(CadastroMalhaRepositoryPort malha) {
        this.malha = malha;
    }

    @Transactional
    public AeroportoResponse executar(CadastrarAeroportoRequest req) {
        String codigo = req.codigo().trim().toUpperCase();
        if (malha.existeAeroporto(codigo)) {
            throw new RecursoDuplicadoException("Aeroporto com código " + codigo + " já está cadastrado.");
        }
        Aeroporto novo = Aeroporto.novo(codigo, req.nome(), req.quantidadeVagas());
        return AeroportoResponse.de(malha.salvarAeroporto(novo));
    }
}

