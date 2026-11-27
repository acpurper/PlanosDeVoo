package br.pucrs.projarc.cadastromalha.infrastructure.persistence.mappers;

import br.pucrs.projarc.cadastromalha.domain.model.Aeroporto;
import br.pucrs.projarc.cadastromalha.domain.model.Aerovia;
import br.pucrs.projarc.cadastromalha.domain.model.Vaga;
import br.pucrs.projarc.cadastromalha.infrastructure.persistence.entities.AeroportoEntity;
import br.pucrs.projarc.cadastromalha.infrastructure.persistence.entities.AeroviaEntity;
import br.pucrs.projarc.cadastromalha.infrastructure.persistence.entities.VagaEntity;
import org.springframework.stereotype.Component;

@Component
public class CadastroMalhaMapper {

    public Aeroporto paraDominio(AeroportoEntity e) {
        return new Aeroporto(e.getCodigo(), e.getNome(), e.getVagas().stream().map(this::paraDominio).toList());
    }

    public Vaga paraDominio(VagaEntity e) {
        return new Vaga(e.getId(), e.getAeroportoCodigo(), e.getNumero());
    }

    public Aerovia paraDominio(AeroviaEntity e) {
        return new Aerovia(e.getId(), paraDominio(e.getOrigem()), paraDominio(e.getDestino()), e.getDistanciaKm());
    }
}

