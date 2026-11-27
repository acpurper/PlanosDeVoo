package br.pucrs.projarc.gestaoplanosvoo.domain.repository;

import br.pucrs.projarc.gestaoplanosvoo.domain.model.Aeroporto;
import br.pucrs.projarc.gestaoplanosvoo.domain.model.Aerovia;

import java.util.List;
import java.util.Optional;

/** Porta de consulta à rede aérea (aeroportos, vagas e aerovias). */
public interface MalhaAereaPort {

    Optional<Aeroporto> buscarAeroporto(String codigo);

    Optional<Aerovia> buscarAerovia(String id);

    List<Aeroporto> listarAeroportos();

    List<Aerovia> listarAerovias();
}
