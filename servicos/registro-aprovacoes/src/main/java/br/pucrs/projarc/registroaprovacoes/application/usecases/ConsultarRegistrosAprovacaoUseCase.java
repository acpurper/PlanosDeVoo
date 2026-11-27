package br.pucrs.projarc.registroaprovacoes.application.usecases;

import br.pucrs.projarc.registroaprovacoes.application.dto.RegistroAprovacaoResponse;
import br.pucrs.projarc.registroaprovacoes.domain.exception.RecursoNaoEncontradoException;
import br.pucrs.projarc.registroaprovacoes.domain.repository.RegistroAprovacaoRepositoryPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class ConsultarRegistrosAprovacaoUseCase {

    private final RegistroAprovacaoRepositoryPort registros;

    public ConsultarRegistrosAprovacaoUseCase(RegistroAprovacaoRepositoryPort registros) {
        this.registros = registros;
    }

    public List<RegistroAprovacaoResponse> listar() {
        return registros.listarTodos().stream().map(RegistroAprovacaoResponse::de).toList();
    }

    public RegistroAprovacaoResponse buscarPorPlano(Long planoId) {
        return registros.buscarPorPlanoId(planoId)
                .map(RegistroAprovacaoResponse::de)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Nenhum registro de aprovação encontrado para o plano " + planoId + "."));
    }
}
