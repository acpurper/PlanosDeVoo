package br.pucrs.projarc.registroaprovacoes.domain.exception;

public class RecursoNaoEncontradoException extends DominioException {

    public RecursoNaoEncontradoException(String mensagem) {
        super("NAO_ENCONTRADO", mensagem);
    }
}
