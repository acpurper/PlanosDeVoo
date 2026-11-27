package br.pucrs.projarc.registroaprovacoes.infrastructure.persistence.adapters;

import br.pucrs.projarc.registroaprovacoes.domain.model.RegistroAprovacao;
import br.pucrs.projarc.registroaprovacoes.domain.model.TrechoRegistrado;
import br.pucrs.projarc.registroaprovacoes.domain.repository.RegistroAprovacaoRepositoryPort;
import br.pucrs.projarc.registroaprovacoes.infrastructure.persistence.entities.RegistroAprovacaoEntity;
import br.pucrs.projarc.registroaprovacoes.infrastructure.persistence.entities.RegistroAprovacaoTrechoEntity;
import br.pucrs.projarc.registroaprovacoes.infrastructure.persistence.repositories.RegistroAprovacaoJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class RegistroAprovacaoRepositoryAdapter implements RegistroAprovacaoRepositoryPort {

    private final RegistroAprovacaoJpaRepository jpa;

    public RegistroAprovacaoRepositoryAdapter(RegistroAprovacaoJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public boolean jaRegistrado(UUID eventoId, Long planoId) {
        return jpa.existsByEventoIdOrPlanoId(eventoId, planoId);
    }

    @Override
    public RegistroAprovacao salvar(RegistroAprovacao r) {
        RegistroAprovacaoEntity entidade = new RegistroAprovacaoEntity(
                r.eventoId(), r.versaoContrato(), r.planoId(), r.aprovadoEm(), r.registradoEm(),
                r.criador(), r.pilotoId(), r.pilotoNome(),
                r.aeronavePrefixo(), r.aeronaveCategoria(), r.aeronaveVelocidadeKmh(),
                r.aeronaveAutonomiaKm(), r.aeronaveAutonomiaSeguraKm(),
                r.aeronaveEmpresaManutencao(), r.aeronaveCompanhiaAerea(),
                r.aeronaveCapacidadePassageiros(), r.aeronaveCapacidadeToneladas(),
                r.origemCodigo(), r.origemNome(), r.destinoCodigo(), r.destinoNome(),
                r.dataHoraPartida(), r.chegadaPrevista());

        for (TrechoRegistrado t : r.trechos()) {
            entidade.getTrechos().add(new RegistroAprovacaoTrechoEntity(
                    entidade, t.ordem(), t.aeroviaId(), t.origemCodigo(), t.destinoCodigo(),
                    t.distanciaKm(), t.altitudePes(), t.horarioEntrada(), t.duracaoMin(),
                    t.horarioChegada(), t.passagem(), t.pousoAeroportoCodigo(),
                    t.pousoVagaNumero(), t.pousoPermanenciaMin(), t.pousoFimPermanencia()));
        }
        return paraDominio(jpa.saveAndFlush(entidade));
    }

    @Override
    public Optional<RegistroAprovacao> buscarPorPlanoId(Long planoId) {
        return jpa.findByPlanoId(planoId).map(RegistroAprovacaoRepositoryAdapter::paraDominio);
    }

    @Override
    public List<RegistroAprovacao> listarTodos() {
        return jpa.findAllByOrderByPlanoIdAsc().stream().map(RegistroAprovacaoRepositoryAdapter::paraDominio).toList();
    }

    private static RegistroAprovacao paraDominio(RegistroAprovacaoEntity e) {
        List<TrechoRegistrado> trechos = e.getTrechos().stream()
                .map(t -> new TrechoRegistrado(
                        t.getOrdem(), t.getAeroviaId(), t.getOrigemCodigo(), t.getDestinoCodigo(),
                        t.getDistanciaKm(), t.getAltitudePes(), t.getHorarioEntrada(), t.getDuracaoMin(),
                        t.getHorarioChegada(), t.getPassagem(), t.getPousoAeroportoCodigo(),
                        t.getPousoVagaNumero(), t.getPousoPermanenciaMin(), t.getPousoFimPermanencia()))
                .toList();

        return new RegistroAprovacao(
                e.getId(), e.getEventoId(), e.getVersaoContrato(), e.getPlanoId(),
                e.getAprovadoEm(), e.getRegistradoEm(), e.getCriador(),
                e.getPilotoId(), e.getPilotoNome(),
                e.getAeronavePrefixo(), e.getAeronaveCategoria(), e.getAeronaveVelocidadeKmh(),
                e.getAeronaveAutonomiaKm(), e.getAeronaveAutonomiaSeguraKm(),
                e.getAeronaveEmpresaManutencao(), e.getAeronaveCompanhiaAerea(),
                e.getAeronaveCapPassageiros(), e.getAeronaveCapToneladas(),
                e.getOrigemCodigo(), e.getOrigemNome(), e.getDestinoCodigo(), e.getDestinoNome(),
                e.getDataHoraPartida(), e.getChegadaPrevista(), trechos);
    }
}
