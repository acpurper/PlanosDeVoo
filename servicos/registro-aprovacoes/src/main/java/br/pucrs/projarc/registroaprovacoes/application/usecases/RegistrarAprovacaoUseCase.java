package br.pucrs.projarc.registroaprovacoes.application.usecases;

import br.pucrs.projarc.registroaprovacoes.domain.model.RegistroAprovacao;
import br.pucrs.projarc.registroaprovacoes.domain.repository.RegistroAprovacaoRepositoryPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Persiste o snapshot histórico de um plano aprovado de forma idempotente:
 * reenvios do mesmo evento ou aprovações do mesmo plano são ignorados sem duplicar linhas.
 */
@Service
public class RegistrarAprovacaoUseCase {

    private static final Logger log = LoggerFactory.getLogger(RegistrarAprovacaoUseCase.class);

    private final RegistroAprovacaoRepositoryPort registros;

    public RegistrarAprovacaoUseCase(RegistroAprovacaoRepositoryPort registros) {
        this.registros = registros;
    }

    @Transactional
    public boolean executar(RegistroAprovacao novo) {
        if (registros.jaRegistrado(novo.eventoId(), novo.planoId())) {
            log.info("Mensagem duplicada ignorada por idempotência: eventoId={}, planoId={}",
                    novo.eventoId(), novo.planoId());
            return false;
        }
        try {
            registros.salvar(novo);
            log.info("Aprovação registrada com sucesso: eventoId={}, planoId={}", novo.eventoId(), novo.planoId());
            return true;
        } catch (DataIntegrityViolationException e) {
            log.info("Concorrência de reentrega absorvida por restrição UNIQUE: eventoId={}, planoId={}",
                    novo.eventoId(), novo.planoId());
            return false;
        }
    }
}
