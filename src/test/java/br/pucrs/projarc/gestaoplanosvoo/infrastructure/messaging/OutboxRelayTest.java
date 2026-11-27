package br.pucrs.projarc.gestaoplanosvoo.infrastructure.messaging;

import br.pucrs.projarc.gestaoplanosvoo.application.usecases.AprovarPlanoUseCase;
import br.pucrs.projarc.gestaoplanosvoo.domain.exception.PlanoInvalidoException;
import br.pucrs.projarc.gestaoplanosvoo.domain.model.Altitude;
import br.pucrs.projarc.gestaoplanosvoo.domain.model.PlanoAprovadoEvento;
import br.pucrs.projarc.gestaoplanosvoo.domain.model.PlanoDeVoo;
import br.pucrs.projarc.gestaoplanosvoo.domain.model.Pouso;
import br.pucrs.projarc.gestaoplanosvoo.domain.model.SituacaoPlano;
import br.pucrs.projarc.gestaoplanosvoo.domain.repository.PlanoDeVooRepositoryPort;
import br.pucrs.projarc.gestaoplanosvoo.domain.service.GestaoReservas;
import br.pucrs.projarc.gestaoplanosvoo.infrastructure.persistence.entities.EventoAprovacaoOutboxEntity;
import br.pucrs.projarc.gestaoplanosvoo.infrastructure.persistence.entities.StatusOutbox;
import br.pucrs.projarc.gestaoplanosvoo.infrastructure.persistence.repositories.EventoAprovacaoOutboxJpaRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.AmqpConnectException;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionStatus;
import org.springframework.transaction.support.SimpleTransactionStatus;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static br.pucrs.projarc.gestaoplanosvoo.domain.Malha.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class OutboxRelayTest {

    private final Clock clock = Clock.fixed(Instant.parse("2026-11-20T12:00:00Z"), ZoneOffset.UTC);
    private final ObjectMapper json = new ObjectMapper().registerModule(new JavaTimeModule());

    @Test
    void aprovacaoMalsucedidaNaoPublicaEvento() {
        PlanoDeVoo rascunhoVazio = PlanoDeVoo.reconstituir(
                10L, "operador", PILOTO, PASSAGEIROS, POA, GRU, as(8, 0),
                SituacaoPlano.EM_EDICAO, List.of(), 0L);

        PlanoDeVooRepositoryPort planos = mock(PlanoDeVooRepositoryPort.class);
        when(planos.buscarPorIdParaAtualizacao(10L)).thenReturn(Optional.of(rascunhoVazio));
        GestaoReservas reservas = mock(GestaoReservas.class);
        List<PlanoAprovadoEvento> publicados = new ArrayList<>();

        AprovarPlanoUseCase useCase = new AprovarPlanoUseCase(planos, reservas, publicados::add, clock);

        assertThatThrownBy(() -> useCase.executar(10L)).isInstanceOf(PlanoInvalidoException.class);
        assertThat(publicados).isEmpty();
    }

    @Test
    void recuperaPublicacaoAposIndisponibilidadeDoBrokerESoMarcaPublicadoComAck() {
        PlanoDeVoo plano = PlanoDeVoo.reconstituir(
                15L, "operador.poa", PILOTO, PASSAGEIROS, POA, GRU, as(8, 10),
                SituacaoPlano.EM_EDICAO, List.of(), 0L);
        plano.adicionarTrecho(R2, new Altitude(30_000), as(8, 10), new Pouso(vaga(GRU, 1), 60));
        plano.aprovar(TUDO_LIVRE);

        Map<UUID, EventoAprovacaoOutboxEntity> banco = new HashMap<>();
        EventoAprovacaoOutboxJpaRepository repo = mockOutboxRepo(banco);
        OutboxPublicadorAprovacaoAdapter adapter = new OutboxPublicadorAprovacaoAdapter(repo, json);

        PlanoAprovadoEvento evento = PlanoAprovadoEvento.de(plano, as(7, 30));
        adapter.publicar(evento);

        EventoAprovacaoOutboxEntity gravado = banco.get(evento.eventoId());
        assertThat(gravado.getStatus()).isEqualTo(StatusOutbox.PENDENTE);

        RabbitTemplate rabbit = mock(RabbitTemplate.class);
        OutboxRelayScheduler relay = new OutboxRelayScheduler(repo, rabbit, semTransacao(), clock, 500);

        // 1) Broker fora do ar: falha registrada, permanece elegível para retentativa
        doThrow(new AmqpConnectException(new RuntimeException("Connection refused")))
                .when(rabbit).send(anyString(), anyString(), any(Message.class), any(CorrelationData.class));

        assertThat(relay.publicarItem(gravado)).isFalse();
        assertThat(gravado.getStatus()).isEqualTo(StatusOutbox.FALHA_ENVIO);
        assertThat(gravado.getTentativas()).isEqualTo(1);
        assertThat(gravado.getUltimoErro()).contains("AmqpConnectException");

        // 2) Broker volta e confirma (ACK): passa a PUBLICADO
        doAnswer(inv -> {
            CorrelationData cd = inv.getArgument(3);
            cd.getFuture().complete(new CorrelationData.Confirm(true, null));
            return null;
        }).when(rabbit).send(anyString(), anyString(), any(Message.class), any(CorrelationData.class));

        relay.processarPendentes();
        assertThat(gravado.getStatus()).isEqualTo(StatusOutbox.PUBLICADO);
        assertThat(gravado.getTentativas()).isEqualTo(2);
        assertThat(gravado.getPublicadoEm()).isNotNull();
        assertThat(gravado.getUltimoErro()).isNull();
    }

    private static EventoAprovacaoOutboxJpaRepository mockOutboxRepo(Map<UUID, EventoAprovacaoOutboxEntity> banco) {
        EventoAprovacaoOutboxJpaRepository repo = mock(EventoAprovacaoOutboxJpaRepository.class);
        when(repo.existsById(any())).thenAnswer(i -> banco.containsKey(i.getArgument(0)));
        when(repo.findById(any())).thenAnswer(i -> Optional.ofNullable(banco.get(i.getArgument(0))));
        when(repo.save(any())).thenAnswer(i -> {
            EventoAprovacaoOutboxEntity e = i.getArgument(0);
            banco.put(e.getEventoId(), e);
            return e;
        });
        when(repo.findByStatusInOrderByCriadoEmAsc(any())).thenAnswer(i -> {
            @SuppressWarnings("unchecked")
            var filtro = (java.util.Collection<StatusOutbox>) i.getArgument(0);
            return banco.values().stream().filter(e -> filtro.contains(e.getStatus())).toList();
        });
        return repo;
    }

    private static TransactionTemplate semTransacao() {
        PlatformTransactionManager ptm = new PlatformTransactionManager() {
            @Override
            public TransactionStatus getTransaction(org.springframework.transaction.TransactionDefinition d) {
                return new SimpleTransactionStatus();
            }

            @Override
            public void commit(TransactionStatus status) {
            }

            @Override
            public void rollback(TransactionStatus status) {
            }
        };
        return new TransactionTemplate(ptm);
    }
}
