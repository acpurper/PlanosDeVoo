package br.pucrs.projarc.cadastromalha.infrastructure.persistence.repositories;

import br.pucrs.projarc.cadastromalha.infrastructure.persistence.entities.AeroportoEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AeroportoJpaRepository extends JpaRepository<AeroportoEntity, String> {
}

