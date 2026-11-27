package br.pucrs.projarc.registroaprovacoes.domain.repository;

import br.pucrs.projarc.registroaprovacoes.domain.model.RegistroAprovacao;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RegistroAprovacaoRepositoryPort {

    boolean jaRegistrado(UUID eventoId, Long planoId);

    RegistroAprovacao salvar(RegistroAprovacao registro);

    Optional<RegistroAprovacao> buscarPorPlanoId(Long planoId);

    List<RegistroAprovacao> listarTodos();
}
