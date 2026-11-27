package br.pucrs.projarc.registroaprovacoes.infrastructure.persistence.repositories;

import br.pucrs.projarc.registroaprovacoes.infrastructure.persistence.entities.RegistroAprovacaoEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RegistroAprovacaoJpaRepository extends JpaRepository<RegistroAprovacaoEntity, Long> {

    boolean existsByEventoIdOrPlanoId(UUID eventoId, Long planoId);

    Optional<RegistroAprovacaoEntity> findByPlanoId(Long planoId);

    List<RegistroAprovacaoEntity> findAllByOrderByPlanoIdAsc();
}
