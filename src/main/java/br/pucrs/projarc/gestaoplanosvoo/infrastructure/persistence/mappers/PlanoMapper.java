package br.pucrs.projarc.gestaoplanosvoo.infrastructure.persistence.mappers;

import br.pucrs.projarc.gestaoplanosvoo.domain.exception.RecursoNaoEncontradoException;
import br.pucrs.projarc.gestaoplanosvoo.domain.model.Aeroporto;
import br.pucrs.projarc.gestaoplanosvoo.domain.model.Aerovia;
import br.pucrs.projarc.gestaoplanosvoo.domain.model.Altitude;
import br.pucrs.projarc.gestaoplanosvoo.domain.model.PlanoDeVoo;
import br.pucrs.projarc.gestaoplanosvoo.domain.model.Pouso;
import br.pucrs.projarc.gestaoplanosvoo.domain.model.Trecho;
import br.pucrs.projarc.gestaoplanosvoo.domain.model.Vaga;
import br.pucrs.projarc.gestaoplanosvoo.domain.repository.MalhaAereaPort;
import br.pucrs.projarc.gestaoplanosvoo.infrastructure.persistence.entities.AeronaveEntity;
import br.pucrs.projarc.gestaoplanosvoo.infrastructure.persistence.entities.PilotoEntity;
import br.pucrs.projarc.gestaoplanosvoo.infrastructure.persistence.entities.PlanoVooEntity;
import br.pucrs.projarc.gestaoplanosvoo.infrastructure.persistence.entities.TrechoEntity;
import jakarta.persistence.EntityManager;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class PlanoMapper {

    private final MalhaMapper malhaMapper;
    private final MalhaAereaPort malhaAerea;
    private final EntityManager em;

    public PlanoMapper(MalhaMapper malhaMapper, MalhaAereaPort malhaAerea, EntityManager em) {
        this.malhaMapper = malhaMapper;
        this.malhaAerea = malhaAerea;
        this.em = em;
    }

    public PlanoDeVoo paraDominio(PlanoVooEntity e) {
        Aeroporto origem = resolverAeroporto(e.getOrigemCodigo());
        Aeroporto destino = resolverAeroporto(e.getDestinoCodigo());
        List<Trecho> trechos = e.getTrechos().stream().map(this::paraDominio).toList();
        return PlanoDeVoo.reconstituir(e.getId(),
                e.getCriador(),
                malhaMapper.paraDominio(e.getPiloto()),
                malhaMapper.paraDominio(e.getAeronave()),
                origem,
                destino,
                e.getDataHoraPartida(),
                e.getSituacao(),
                trechos,
                e.getVersao());
    }

    private Trecho paraDominio(TrechoEntity t) {
        Aerovia aerovia = resolverAerovia(t.getAeroviaId());
        Pouso pouso = t.getPousoVagaNumero() == null ? null
                : new Pouso(new Vaga(t.getPousoVagaId(), t.getPousoAeroportoCodigo(), t.getPousoVagaNumero()),
                        t.getPousoPermanenciaMin());
        return new Trecho(t.getOrdem(), aerovia, new Altitude(t.getAltitudePes()),
                t.getHorarioEntrada(), pouso);
    }

    public void copiar(PlanoDeVoo plano, PlanoVooEntity e) {
        e.setCriador(plano.getCriador());
        e.setPiloto(em.getReference(PilotoEntity.class, plano.getPiloto().getId()));
        e.setAeronave(em.getReference(AeronaveEntity.class, plano.getAeronave().getPrefixo()));
        e.setOrigemCodigo(plano.getOrigem().getCodigo());
        e.setDestinoCodigo(plano.getDestino().getCodigo());
        e.setDataHoraPartida(plano.getDataHoraPartida());
        e.setSituacao(plano.getSituacao());
        e.getTrechos().clear();
        for (Trecho t : plano.getTrechos()) {
            Long vagaId = t.getPouso().map(p -> p.vaga().getId()).orElse(null);
            String aeroportoCodigo = t.getPouso().map(p -> p.vaga().getAeroportoCodigo()).orElse(null);
            Integer vagaNumero = t.getPouso().map(p -> p.vaga().getNumero()).orElse(null);
            Integer permanencia = t.getPouso().map(Pouso::permanenciaMin).orElse(null);
            e.getTrechos().add(new TrechoEntity(e, t.getOrdem(), t.getAerovia().getId(),
                    t.getAltitude().pes(), t.getHorarioEntrada(), vagaId, aeroportoCodigo, vagaNumero, permanencia));
        }
    }

    private Aeroporto resolverAeroporto(String codigo) {
        return malhaAerea.buscarAeroporto(codigo)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Aeroporto " + codigo + " não encontrado na malha."));
    }

    private Aerovia resolverAerovia(String id) {
        return malhaAerea.buscarAerovia(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Aerovia " + id + " não encontrada na malha."));
    }
}
