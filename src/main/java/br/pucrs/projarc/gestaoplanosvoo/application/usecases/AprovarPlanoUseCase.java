package br.pucrs.projarc.gestaoplanosvoo.application.usecases;

import br.pucrs.projarc.gestaoplanosvoo.application.dto.response.PlanoResponse;
import br.pucrs.projarc.gestaoplanosvoo.domain.exception.RecursoNaoEncontradoException;
import br.pucrs.projarc.gestaoplanosvoo.domain.model.PlanoAprovadoEvento;
import br.pucrs.projarc.gestaoplanosvoo.domain.model.PlanoDeVoo;
import br.pucrs.projarc.gestaoplanosvoo.domain.repository.PlanoDeVooRepositoryPort;
import br.pucrs.projarc.gestaoplanosvoo.domain.repository.PublicadorAprovacaoPort;
import br.pucrs.projarc.gestaoplanosvoo.domain.service.GestaoReservas;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;

@Service
public class AprovarPlanoUseCase {

    private final PlanoDeVooRepositoryPort planos;
    private final GestaoReservas reservas;
    private final PublicadorAprovacaoPort publicadorAprovacao;
    private final Clock clock;

    public AprovarPlanoUseCase(PlanoDeVooRepositoryPort planos, GestaoReservas reservas,
                               PublicadorAprovacaoPort publicadorAprovacao, Clock clock) {
        this.planos = planos;
        this.reservas = reservas;
        this.publicadorAprovacao = publicadorAprovacao;
        this.clock = clock;
    }

    @Transactional
    public PlanoResponse executar(Long planoId) {
        PlanoDeVoo plano = planos.buscarPorIdParaAtualizacao(planoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Plano " + planoId + " não encontrado."));

        // Revalida com a ocupação do momento; lança PlanoInvalidoException (422) se houver violações.
        plano.aprovar(reservas);
        PlanoDeVoo salvo = planos.salvar(plano);
        reservas.reservar(salvo);
        publicadorAprovacao.publicar(PlanoAprovadoEvento.de(salvo, LocalDateTime.now(clock)));

        return PlanoResponse.de(salvo, reservas.doPlano(planoId));
    }
}
