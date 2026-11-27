package br.pucrs.projarc.gestaoplanosvoo.infrastructure.persistence.adapters;

import br.pucrs.projarc.gestaoplanosvoo.domain.model.Aeroporto;
import br.pucrs.projarc.gestaoplanosvoo.domain.model.Aerovia;
import br.pucrs.projarc.gestaoplanosvoo.domain.repository.MalhaAereaPort;
import br.pucrs.projarc.gestaoplanosvoo.infrastructure.persistence.mappers.MalhaMapper;
import br.pucrs.projarc.gestaoplanosvoo.infrastructure.persistence.repositories.AeroportoJpaRepository;
import br.pucrs.projarc.gestaoplanosvoo.infrastructure.persistence.repositories.AeroviaJpaRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Component
@Transactional(readOnly = true)
public class MalhaAereaLocalAdapter implements MalhaAereaPort {

    private final AeroportoJpaRepository aeroportos;
    private final AeroviaJpaRepository aerovias;
    private final MalhaMapper mapper;

    public MalhaAereaLocalAdapter(AeroportoJpaRepository aeroportos, AeroviaJpaRepository aerovias, MalhaMapper mapper) {
        this.aeroportos = aeroportos;
        this.aerovias = aerovias;
        this.mapper = mapper;
    }

    @Override
    public Optional<Aeroporto> buscarAeroporto(String codigo) {
        return aeroportos.findById(codigo).map(mapper::paraDominio);
    }

    @Override
    public Optional<Aerovia> buscarAerovia(String id) {
        return aerovias.findById(id).map(mapper::paraDominio);
    }

    @Override
    public List<Aeroporto> listarAeroportos() {
        return aeroportos.findAll(Sort.by("codigo")).stream().map(mapper::paraDominio).toList();
    }

    @Override
    public List<Aerovia> listarAerovias() {
        return aerovias.findAll(Sort.by("id")).stream().map(mapper::paraDominio).toList();
    }
}
