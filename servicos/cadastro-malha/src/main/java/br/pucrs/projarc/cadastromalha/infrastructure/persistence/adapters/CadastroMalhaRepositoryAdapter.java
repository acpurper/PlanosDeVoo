package br.pucrs.projarc.cadastromalha.infrastructure.persistence.adapters;

import br.pucrs.projarc.cadastromalha.domain.exception.RecursoDuplicadoException;
import br.pucrs.projarc.cadastromalha.domain.model.Aeroporto;
import br.pucrs.projarc.cadastromalha.domain.model.Aerovia;
import br.pucrs.projarc.cadastromalha.domain.model.Vaga;
import br.pucrs.projarc.cadastromalha.domain.repository.CadastroMalhaRepositoryPort;
import br.pucrs.projarc.cadastromalha.infrastructure.persistence.entities.AeroportoEntity;
import br.pucrs.projarc.cadastromalha.infrastructure.persistence.entities.AeroviaEntity;
import br.pucrs.projarc.cadastromalha.infrastructure.persistence.entities.VagaEntity;
import br.pucrs.projarc.cadastromalha.infrastructure.persistence.mappers.CadastroMalhaMapper;
import br.pucrs.projarc.cadastromalha.infrastructure.persistence.repositories.AeroportoJpaRepository;
import br.pucrs.projarc.cadastromalha.infrastructure.persistence.repositories.AeroviaJpaRepository;
import jakarta.persistence.EntityManager;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class CadastroMalhaRepositoryAdapter implements CadastroMalhaRepositoryPort {

    private final AeroportoJpaRepository aeroportos;
    private final AeroviaJpaRepository aerovias;
    private final CadastroMalhaMapper mapper;
    private final EntityManager em;

    public CadastroMalhaRepositoryAdapter(AeroportoJpaRepository aeroportos, AeroviaJpaRepository aerovias,
                                          CadastroMalhaMapper mapper, EntityManager em) {
        this.aeroportos = aeroportos;
        this.aerovias = aerovias;
        this.mapper = mapper;
        this.em = em;
    }

    @Override
    public boolean existeAeroporto(String codigo) {
        return aeroportos.existsById(codigo);
    }

    @Override
    public Aeroporto salvarAeroporto(Aeroporto aeroporto) {
        AeroportoEntity entidade = new AeroportoEntity(aeroporto.getCodigo(), aeroporto.getNome());
        for (Vaga v : aeroporto.getVagas()) {
            entidade.getVagas().add(new VagaEntity(entidade, v.getNumero()));
        }
        try {
            em.persist(entidade);
            em.flush();
            return mapper.paraDominio(entidade);
        } catch (DataIntegrityViolationException e) {
            throw new RecursoDuplicadoException("Aeroporto com código " + aeroporto.getCodigo() + " já está cadastrado.");
        }
    }

    @Override
    public Optional<Aeroporto> buscarAeroporto(String codigo) {
        return aeroportos.findById(codigo).map(mapper::paraDominio);
    }

    @Override
    public List<Aeroporto> listarAeroportos() {
        return aeroportos.findAll(Sort.by("codigo")).stream().map(mapper::paraDominio).toList();
    }

    @Override
    public boolean existeAerovia(String id) {
        return aerovias.existsById(id);
    }

    @Override
    public Aerovia salvarAerovia(Aerovia aerovia) {
        AeroportoEntity origem = aeroportos.findById(aerovia.getOrigem().getCodigo()).orElseThrow();
        AeroportoEntity destino = aeroportos.findById(aerovia.getDestino().getCodigo()).orElseThrow();
        AeroviaEntity entidade = new AeroviaEntity(aerovia.getId(), origem, destino, aerovia.getDistanciaKm());
        try {
            em.persist(entidade);
            em.flush();
            return mapper.paraDominio(entidade);
        } catch (DataIntegrityViolationException e) {
            throw new RecursoDuplicadoException("Aerovia " + aerovia.getId() + " já está cadastrada.");
        }
    }

    @Override
    public Optional<Aerovia> buscarAerovia(String id) {
        return aerovias.findById(id).map(mapper::paraDominio);
    }

    @Override
    public List<Aerovia> listarAerovias(String origem, String destino) {
        return aerovias.filtrar(origem, destino).stream().map(mapper::paraDominio).toList();
    }
}

