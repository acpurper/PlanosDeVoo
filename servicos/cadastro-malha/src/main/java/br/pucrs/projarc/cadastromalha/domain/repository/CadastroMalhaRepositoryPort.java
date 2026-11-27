package br.pucrs.projarc.cadastromalha.domain.repository;

import br.pucrs.projarc.cadastromalha.domain.model.Aeroporto;
import br.pucrs.projarc.cadastromalha.domain.model.Aerovia;

import java.util.List;
import java.util.Optional;

public interface CadastroMalhaRepositoryPort {

    boolean existeAeroporto(String codigo);

    Aeroporto salvarAeroporto(Aeroporto aeroporto);

    Optional<Aeroporto> buscarAeroporto(String codigo);

    List<Aeroporto> listarAeroportos();

    boolean existeAerovia(String id);

    Aerovia salvarAerovia(Aerovia aerovia);

    Optional<Aerovia> buscarAerovia(String id);

    List<Aerovia> listarAerovias(String origem, String destino);
}

