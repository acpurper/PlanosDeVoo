package br.pucrs.projarc.cadastromalha.infrastructure.persistence.repositories;

import br.pucrs.projarc.cadastromalha.infrastructure.persistence.entities.AeroviaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface AeroviaJpaRepository extends JpaRepository<AeroviaEntity, String> {

    @Query("""
            select a from AeroviaEntity a
            where (:origem is null or a.origem.codigo = :origem)
              and (:destino is null or a.destino.codigo = :destino)
            order by a.id
            """)
    List<AeroviaEntity> filtrar(@Param("origem") String origem, @Param("destino") String destino);
}

