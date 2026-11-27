package br.pucrs.projarc.gestaoplanosvoo.infrastructure.messaging;

import br.pucrs.projarc.gestaoplanosvoo.application.dto.response.OutboxStatusResponse;
import br.pucrs.projarc.gestaoplanosvoo.infrastructure.persistence.repositories.EventoAprovacaoOutboxJpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class ConsultarOutboxService {

    private final EventoAprovacaoOutboxJpaRepository outbox;

    public ConsultarOutboxService(EventoAprovacaoOutboxJpaRepository outbox) {
        this.outbox = outbox;
    }

    public List<OutboxStatusResponse> listar() {
        return outbox.findAllByOrderByCriadoEmAsc().stream()
                .map(e -> new OutboxStatusResponse(
                        e.getEventoId(),
                        e.getPlanoId(),
                        e.getVersaoContrato(),
                        e.getStatus().name(),
                        e.getTentativas(),
                        e.getCriadoEm(),
                        e.getPublicadoEm(),
                        e.getUltimoErro()))
                .toList();
    }
}
