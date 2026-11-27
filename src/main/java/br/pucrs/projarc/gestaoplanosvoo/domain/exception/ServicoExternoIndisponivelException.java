package br.pucrs.projarc.gestaoplanosvoo.domain.exception;

public class ServicoExternoIndisponivelException extends DominioException {

    public ServicoExternoIndisponivelException(String mensagem) {
        super("SERVICO_INDISPONIVEL", mensagem);
    }

    public ServicoExternoIndisponivelException(String mensagem, Throwable causa) {
        super("SERVICO_INDISPONIVEL", mensagem);
        initCause(causa);
    }
}
