package br.pucrs.projarc.gestaoplanosvoo.infrastructure.messaging;

import br.pucrs.projarc.gestaoplanosvoo.infrastructure.config.RabbitAprovacaoConfig;
import br.pucrs.projarc.gestaoplanosvoo.infrastructure.persistence.entities.EventoAprovacaoOutboxEntity;
import br.pucrs.projarc.gestaoplanosvoo.infrastructure.persistence.entities.StatusOutbox;
import br.pucrs.projarc.gestaoplanosvoo.infrastructure.persistence.repositories.EventoAprovacaoOutboxJpaRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageBuilder;
import org.springframework.amqp.core.MessageDeliveryMode;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * Varre o outbox transacional e publica eventos pendentes no RabbitMQ exigindo confirmação
 * explícita do broker (Publisher Confirms). Somente após o ACK do broker o registro passa a PUBLICADO.
 */
@Component
@ConditionalOnProperty(name = "app.outbox.scheduler-enabled", havingValue = "true", matchIfMissing = true)
public class OutboxRelayScheduler {

    private static final Logger log = LoggerFactory.getLogger(OutboxRelayScheduler.class);
    private static final List<StatusOutbox> ELEGIVEIS = List.of(StatusOutbox.PENDENTE, StatusOutbox.FALHA_ENVIO);

    private final EventoAprovacaoOutboxJpaRepository outbox;
    private final RabbitTemplate rabbit;
    private final TransactionTemplate tx;
    private final Clock clock;
    private final long confirmTimeoutMs;

    public OutboxRelayScheduler(EventoAprovacaoOutboxJpaRepository outbox,
                                RabbitTemplate rabbit,
                                TransactionTemplate tx,
                                Clock clock,
                                @Value("${app.outbox.confirm-timeout-ms:3000}") long confirmTimeoutMs) {
        this.outbox = outbox;
        this.rabbit = rabbit;
        this.tx = tx;
        this.clock = clock;
        this.confirmTimeoutMs = confirmTimeoutMs;
    }

    @Scheduled(fixedDelayString = "${app.outbox.intervalo-ms:2000}")
    public void processarPendentes() {
        List<EventoAprovacaoOutboxEntity> pendentes = outbox.findByStatusInOrderByCriadoEmAsc(ELEGIVEIS);
        for (EventoAprovacaoOutboxEntity item : pendentes) {
            publicarItem(item);
        }
    }

    public boolean publicarItem(EventoAprovacaoOutboxEntity item) {
        String id = item.getEventoId().toString();
        CorrelationData correlacao = new CorrelationData(id);
        Message mensagem = MessageBuilder
                .withBody(item.getPayload().getBytes(StandardCharsets.UTF_8))
                .setContentType(MessageProperties.CONTENT_TYPE_JSON)
                .setContentEncoding("UTF-8")
                .setDeliveryMode(MessageDeliveryMode.PERSISTENT)
                .setMessageId(id)
                .setHeader("versaoContrato", item.getVersaoContrato())
                .setHeader("planoId", item.getPlanoId())
                .build();

        try {
            rabbit.send(RabbitAprovacaoConfig.EXCHANGE_APROVACOES, RabbitAprovacaoConfig.ROUTING_KEY_APROVADO,
                    mensagem, correlacao);
            CorrelationData.Confirm confirmacao = correlacao.getFuture().get(confirmTimeoutMs, TimeUnit.MILLISECONDS);
            if (confirmacao != null && confirmacao.isAck() && correlacao.getReturned() == null) {
                tx.executeWithoutResult(s -> outbox.findById(item.getEventoId()).ifPresent(entidade -> {
                    entidade.marcarPublicado(LocalDateTime.now(clock));
                    outbox.save(entidade);
                }));
                log.info("Evento de aprovação confirmado pelo broker: eventoId={}, planoId={}", id, item.getPlanoId());
                return true;
            }
            String motivo = confirmacao == null ? "Sem confirmação do broker"
                    : (correlacao.getReturned() != null ? "Mensagem sem rota para fila" : "NACK: " + confirmacao.getReason());
            registrarFalha(item, motivo);
            return false;
        } catch (Exception e) {
            registrarFalha(item, e.getClass().getSimpleName() + ": " + e.getMessage());
            return false;
        }
    }

    private void registrarFalha(EventoAprovacaoOutboxEntity item, String motivo) {
        tx.executeWithoutResult(s -> outbox.findById(item.getEventoId()).ifPresent(entidade -> {
            entidade.registrarFalha(motivo);
            outbox.save(entidade);
        }));
        log.warn("Falha ao publicar aprovação no RabbitMQ (permanece no outbox para retentativa): planoId={}, motivo={}",
                item.getPlanoId(), motivo);
    }
}
