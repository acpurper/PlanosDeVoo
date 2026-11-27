package br.pucrs.projarc.gestaoplanosvoo.infrastructure.persistence.repositories;

import br.pucrs.projarc.gestaoplanosvoo.infrastructure.persistence.entities.EventoAprovacaoOutboxEntity;
import br.pucrs.projarc.gestaoplanosvoo.infrastructure.persistence.entities.StatusOutbox;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

public interface EventoAprovacaoOutboxJpaRepository extends JpaRepository<EventoAprovacaoOutboxEntity, UUID> {

    List<EventoAprovacaoOutboxEntity> findByStatusInOrderByCriadoEmAsc(Collection<StatusOutbox> status);

    List<EventoAprovacaoOutboxEntity> findAllByOrderByCriadoEmAsc();
}
