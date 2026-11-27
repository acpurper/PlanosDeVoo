package br.pucrs.projarc.gestaoplanosvoo.domain.repository;

import br.pucrs.projarc.gestaoplanosvoo.domain.model.PlanoAprovadoEvento;

/** Porta para registrar/publicar a aprovação efetivada de um plano de voo. */
public interface PublicadorAprovacaoPort {

    void publicar(PlanoAprovadoEvento evento);
}
