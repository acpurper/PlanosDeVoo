package br.pucrs.projarc.cadastromalha.domain.exception;

public class RecursoDuplicadoException extends DominioException {

    public RecursoDuplicadoException(String mensagem) {
        super("RECURSO_DUPLICADO", mensagem);
    }
}

