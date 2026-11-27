package br.pucrs.projarc.gestaoplanosvoo.domain.repository;

import br.pucrs.projarc.gestaoplanosvoo.domain.model.Piloto;
import br.pucrs.projarc.gestaoplanosvoo.domain.model.aeronave.Aeronave;

import java.util.List;
import java.util.Optional;

/** Porta local de consulta a pilotos e aeronaves. */
public interface FrotaPilotosRepositoryPort {

    Optional<Piloto> buscarPiloto(Long id);

    Optional<Aeronave> buscarAeronave(String prefixo);

    List<Piloto> listarPilotos();

    List<Aeronave> listarAeronaves();
}
