package br.pucrs.projarc.gestaoplanosvoo.infrastructure.persistence.mappers;

import br.pucrs.projarc.gestaoplanosvoo.domain.model.Piloto;
import br.pucrs.projarc.gestaoplanosvoo.domain.model.aeronave.Aeronave;
import br.pucrs.projarc.gestaoplanosvoo.domain.model.aeronave.AeronaveCarga;
import br.pucrs.projarc.gestaoplanosvoo.domain.model.aeronave.AeronaveParticular;
import br.pucrs.projarc.gestaoplanosvoo.domain.model.aeronave.AeronavePassageiros;
import br.pucrs.projarc.gestaoplanosvoo.infrastructure.persistence.entities.AeronaveCargaEntity;
import br.pucrs.projarc.gestaoplanosvoo.infrastructure.persistence.entities.AeronaveEntity;
import br.pucrs.projarc.gestaoplanosvoo.infrastructure.persistence.entities.AeronaveParticularEntity;
import br.pucrs.projarc.gestaoplanosvoo.infrastructure.persistence.entities.AeronavePassageirosEntity;
import br.pucrs.projarc.gestaoplanosvoo.infrastructure.persistence.entities.PilotoEntity;
import org.springframework.stereotype.Component;

@Component
public class MalhaMapper {

    public Piloto paraDominio(PilotoEntity e) {
        return new Piloto(e.getId(), e.getNome());
    }

    public Aeronave paraDominio(AeronaveEntity e) {
        return switch (e) {
            case AeronaveParticularEntity p -> new AeronaveParticular(
                    p.getPrefixo(), p.getVelocidadeCruzeiroKmh(), p.getAutonomiaKm(), p.getEmpresaManutencao());
            case AeronavePassageirosEntity p -> new AeronavePassageiros(
                    p.getPrefixo(), p.getVelocidadeCruzeiroKmh(), p.getAutonomiaKm(),
                    p.getCompanhiaAerea(), p.getCapacidadePassageiros());
            case AeronaveCargaEntity c -> new AeronaveCarga(
                    c.getPrefixo(), c.getVelocidadeCruzeiroKmh(), c.getAutonomiaKm(),
                    c.getCompanhiaAerea(), c.getCapacidadeToneladas());
            default -> throw new IllegalStateException("Categoria de aeronave sem mapeamento: " + e.getClass());
        };
    }
}
