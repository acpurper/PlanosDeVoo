package br.pucrs.projarc.gestaoplanosvoo.infrastructure.persistence.adapters;

import br.pucrs.projarc.gestaoplanosvoo.domain.exception.ConflitoReservaException;
import br.pucrs.projarc.gestaoplanosvoo.domain.exception.RecursoNaoEncontradoException;
import br.pucrs.projarc.gestaoplanosvoo.domain.model.Aerovia;
import br.pucrs.projarc.gestaoplanosvoo.domain.model.Altitude;
import br.pucrs.projarc.gestaoplanosvoo.domain.model.SlotHorario;
import br.pucrs.projarc.gestaoplanosvoo.domain.model.Vaga;
import br.pucrs.projarc.gestaoplanosvoo.domain.model.reserva.Reserva;
import br.pucrs.projarc.gestaoplanosvoo.domain.model.reserva.ReservaAerovia;
import br.pucrs.projarc.gestaoplanosvoo.domain.model.reserva.ReservaVaga;
import br.pucrs.projarc.gestaoplanosvoo.domain.repository.MalhaAereaPort;
import br.pucrs.projarc.gestaoplanosvoo.domain.repository.ReservaRepositoryPort;
import br.pucrs.projarc.gestaoplanosvoo.infrastructure.persistence.entities.ReservaAeroviaEntity;
import br.pucrs.projarc.gestaoplanosvoo.infrastructure.persistence.entities.ReservaVagaEntity;
import br.pucrs.projarc.gestaoplanosvoo.infrastructure.persistence.repositories.ReservaAeroviaJpaRepository;
import br.pucrs.projarc.gestaoplanosvoo.infrastructure.persistence.repositories.ReservaVagaJpaRepository;
import jakarta.persistence.EntityManager;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Component
public class ReservaRepositoryAdapter implements ReservaRepositoryPort {

    private final ReservaAeroviaJpaRepository reservasAerovia;
    private final ReservaVagaJpaRepository reservasVaga;
    private final MalhaAereaPort malhaAerea;
    private final EntityManager em;

    public ReservaRepositoryAdapter(ReservaAeroviaJpaRepository reservasAerovia, ReservaVagaJpaRepository reservasVaga,
                                    MalhaAereaPort malhaAerea, EntityManager em) {
        this.reservasAerovia = reservasAerovia;
        this.reservasVaga = reservasVaga;
        this.malhaAerea = malhaAerea;
        this.em = em;
    }

    @Override
    public boolean altitudeOcupada(String aeroviaId, Altitude altitude, SlotHorario slot) {
        return reservasAerovia.existsByAeroviaIdAndAltitudePesAndSlotInicio(aeroviaId, altitude.pes(), slot.inicio());
    }

    @Override
    public boolean vagaOcupada(Vaga vaga, SlotHorario slot) {
        return reservasVaga.existsByAeroportoCodigoAndVagaNumeroAndSlotInicio(
                vaga.getAeroportoCodigo(), vaga.getNumero(), slot.inicio());
    }

    @Override
    public void salvarTodas(List<Reserva> reservas) {
        List<ReservaAeroviaEntity> aerovias = new ArrayList<>();
        List<ReservaVagaEntity> vagas = new ArrayList<>();
        for (Reserva r : reservas) {
            switch (r) {
                case ReservaAerovia a -> aerovias.add(new ReservaAeroviaEntity(
                        a.getPlanoId(), a.getAerovia().getId(), a.getAltitude().pes(), a.getSlot().inicio()));
                case ReservaVaga v -> vagas.add(new ReservaVagaEntity(
                        v.getPlanoId(), v.getVaga().getId(), v.getVaga().getAeroportoCodigo(),
                        v.getVaga().getNumero(), v.getSlot().inicio()));
                default -> throw new IllegalStateException("Tipo de reserva sem mapeamento: " + r.getClass());
            }
        }
        try {
            reservasAerovia.saveAll(aerovias);
            reservasVaga.saveAll(vagas);
            em.flush();
        } catch (DataIntegrityViolationException e) {
            throw new ConflitoReservaException(
                    "Outro plano reservou um dos recursos deste plano durante a aprovação. Nenhuma reserva foi mantida.");
        }
    }

    @Override
    public void removerDoPlano(Long planoId) {
        reservasAerovia.apagarDoPlano(planoId);
        reservasVaga.apagarDoPlano(planoId);
    }

    @Override
    public List<Reserva> listarDoPlano(Long planoId) {
        List<Reserva> reservas = new ArrayList<>();
        reservasAerovia.findByPlanoIdOrderBySlotInicio(planoId).forEach(e -> reservas.add(paraDominio(e)));
        reservasVaga.findByPlanoIdOrderBySlotInicio(planoId).forEach(e -> reservas.add(paraDominio(e)));
        reservas.sort(Comparator.comparing((Reserva r) -> r.getSlot().inicio()));
        return reservas;
    }

    @Override
    public List<ReservaAerovia> listarDaAerovia(String aeroviaId, LocalDateTime inicio, LocalDateTime fim) {
        return reservasAerovia
                .findByAeroviaIdAndSlotInicioGreaterThanEqualAndSlotInicioLessThanOrderBySlotInicio(aeroviaId, inicio, fim)
                .stream().map(this::paraDominio).toList();
    }

    @Override
    public List<ReservaVaga> listarDoAeroporto(String aeroportoCodigo, LocalDateTime inicio, LocalDateTime fim) {
        return reservasVaga
                .findByAeroportoCodigoAndSlotInicioGreaterThanEqualAndSlotInicioLessThanOrderBySlotInicio(aeroportoCodigo, inicio, fim)
                .stream().map(this::paraDominio).toList();
    }

    private ReservaAerovia paraDominio(ReservaAeroviaEntity e) {
        Aerovia aerovia = malhaAerea.buscarAerovia(e.getAeroviaId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Aerovia " + e.getAeroviaId() + " não encontrada."));
        return new ReservaAerovia(e.getId(), e.getPlanoId(), new SlotHorario(e.getSlotInicio()),
                aerovia, new Altitude(e.getAltitudePes()));
    }

    private ReservaVaga paraDominio(ReservaVagaEntity e) {
        return new ReservaVaga(e.getId(), e.getPlanoId(), new SlotHorario(e.getSlotInicio()),
                new Vaga(e.getVagaId(), e.getAeroportoCodigo(), e.getVagaNumero()));
    }
}
