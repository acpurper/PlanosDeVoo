package br.pucrs.projarc.gestaoplanosvoo.application.usecases;

import br.pucrs.projarc.gestaoplanosvoo.application.dto.request.CriarPlanoRequest;
import br.pucrs.projarc.gestaoplanosvoo.application.dto.response.PlanoResponse;
import br.pucrs.projarc.gestaoplanosvoo.domain.exception.RecursoNaoEncontradoException;
import br.pucrs.projarc.gestaoplanosvoo.domain.model.Aeroporto;
import br.pucrs.projarc.gestaoplanosvoo.domain.model.Piloto;
import br.pucrs.projarc.gestaoplanosvoo.domain.model.PlanoDeVoo;
import br.pucrs.projarc.gestaoplanosvoo.domain.model.aeronave.Aeronave;
import br.pucrs.projarc.gestaoplanosvoo.domain.repository.FrotaPilotosRepositoryPort;
import br.pucrs.projarc.gestaoplanosvoo.domain.repository.MalhaAereaPort;
import br.pucrs.projarc.gestaoplanosvoo.domain.repository.PlanoDeVooRepositoryPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CriarPlanoUseCase {

    private final MalhaAereaPort malha;
    private final FrotaPilotosRepositoryPort frotaPilotos;
    private final PlanoDeVooRepositoryPort planos;

    public CriarPlanoUseCase(MalhaAereaPort malha, FrotaPilotosRepositoryPort frotaPilotos,
                             PlanoDeVooRepositoryPort planos) {
        this.malha = malha;
        this.frotaPilotos = frotaPilotos;
        this.planos = planos;
    }

    @Transactional
    public PlanoResponse executar(CriarPlanoRequest req) {
        return executar(req, null);
    }

    @Transactional
    public PlanoResponse executar(CriarPlanoRequest req, String usuarioHeader) {
        Piloto piloto = frotaPilotos.buscarPiloto(req.pilotoId())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Piloto " + req.pilotoId() + " não encontrado."));
        Aeronave aeronave = frotaPilotos.buscarAeronave(req.aeronave())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Aeronave " + req.aeronave() + " não encontrada."));
        Aeroporto origem = aeroporto(req.origem());
        Aeroporto destino = aeroporto(req.destino());
        String criador = (req.criador() != null && !req.criador().isBlank()) ? req.criador() : usuarioHeader;
        PlanoDeVoo plano = PlanoDeVoo.criar(criador, piloto, aeronave, origem, destino, req.dataHoraPartida());
        return PlanoResponse.de(planos.salvar(plano));
    }

    private Aeroporto aeroporto(String codigo) {
        return malha.buscarAeroporto(codigo)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Aeroporto " + codigo + " não encontrado."));
    }
}
