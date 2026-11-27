package br.pucrs.projarc.gestaoplanosvoo.infrastructure.messaging;

import br.pucrs.projarc.gestaoplanosvoo.domain.model.PlanoAprovadoEvento;
import br.pucrs.projarc.gestaoplanosvoo.domain.repository.PublicadorAprovacaoPort;
import br.pucrs.projarc.gestaoplanosvoo.infrastructure.persistence.entities.EventoAprovacaoOutboxEntity;
import br.pucrs.projarc.gestaoplanosvoo.infrastructure.persistence.repositories.EventoAprovacaoOutboxJpaRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Component;

/**
 * Outbox transacional: persiste a intenção de envio na mesma transação local da aprovação do plano.
 * O envio ao RabbitMQ ocorre de forma assíncrona e recuperável pelo {@link OutboxRelayScheduler}.
 */
@Component
public class OutboxPublicadorAprovacaoAdapter implements PublicadorAprovacaoPort {

    private final EventoAprovacaoOutboxJpaRepository outbox;
    private final ObjectMapper json;

    public OutboxPublicadorAprovacaoAdapter(EventoAprovacaoOutboxJpaRepository outbox, ObjectMapper json) {
        this.outbox = outbox;
        this.json = json;
    }

    @Override
    public void publicar(PlanoAprovadoEvento evento) {
        if (outbox.existsById(evento.eventoId())) {
            return;
        }
        try {
            String payload = json.writeValueAsString(evento);
            outbox.save(new EventoAprovacaoOutboxEntity(
                    evento.eventoId(), evento.planoId(), evento.versaoContrato(), payload, evento.aprovadoEm()));
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Falha ao serializar evento de aprovação do plano " + evento.planoId(), e);
        }
    }
}
