package br.pucrs.projarc.gestaoplanosvoo.infrastructure.messaging;

import br.pucrs.projarc.gestaoplanosvoo.domain.model.PlanoAprovadoEvento;
import br.pucrs.projarc.gestaoplanosvoo.domain.repository.PublicadorAprovacaoPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

/** Implementação local da Etapa 1: registra o evento em log até a introdução do RabbitMQ/Outbox. */
@Component
public class PublicadorAprovacaoLogAdapter implements PublicadorAprovacaoPort {

    private static final Logger log = LoggerFactory.getLogger(PublicadorAprovacaoLogAdapter.class);

    @Override
    public void publicar(PlanoAprovadoEvento evento) {
        log.info("Aprovação registrada para publicação futura: eventoId={}, planoId={}, versao={}",
                evento.eventoId(), evento.planoId(), evento.versaoContrato());
    }
}
