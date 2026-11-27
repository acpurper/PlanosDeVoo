package br.pucrs.projarc.gestaoplanosvoo.infrastructure.persistence.adapters;

import br.pucrs.projarc.gestaoplanosvoo.domain.model.Piloto;
import br.pucrs.projarc.gestaoplanosvoo.domain.model.aeronave.Aeronave;
import br.pucrs.projarc.gestaoplanosvoo.domain.repository.FrotaPilotosRepositoryPort;
import br.pucrs.projarc.gestaoplanosvoo.infrastructure.persistence.mappers.MalhaMapper;
import br.pucrs.projarc.gestaoplanosvoo.infrastructure.persistence.repositories.AeronaveJpaRepository;
import br.pucrs.projarc.gestaoplanosvoo.infrastructure.persistence.repositories.PilotoJpaRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Component
@Transactional(readOnly = true)
public class FrotaPilotosRepositoryAdapter implements FrotaPilotosRepositoryPort {

    private final PilotoJpaRepository pilotos;
    private final AeronaveJpaRepository aeronaves;
    private final MalhaMapper mapper;

    public FrotaPilotosRepositoryAdapter(PilotoJpaRepository pilotos, AeronaveJpaRepository aeronaves, MalhaMapper mapper) {
        this.pilotos = pilotos;
        this.aeronaves = aeronaves;
        this.mapper = mapper;
    }

    @Override
    public Optional<Piloto> buscarPiloto(Long id) {
        return pilotos.findById(id).map(mapper::paraDominio);
    }

    @Override
    public Optional<Aeronave> buscarAeronave(String prefixo) {
        return aeronaves.findById(prefixo).map(mapper::paraDominio);
    }

    @Override
    public List<Piloto> listarPilotos() {
        return pilotos.findAll(Sort.by("id")).stream().map(mapper::paraDominio).toList();
    }

    @Override
    public List<Aeronave> listarAeronaves() {
        return aeronaves.findAll(Sort.by("prefixo")).stream().map(mapper::paraDominio).toList();
    }
}
