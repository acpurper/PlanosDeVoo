package br.pucrs.projarc.registroaprovacoes.infrastructure.api.exception;

import br.pucrs.projarc.registroaprovacoes.domain.exception.DominioException;
import br.pucrs.projarc.registroaprovacoes.domain.exception.RecursoNaoEncontradoException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.net.URI;

@RestControllerAdvice
public class ApiExceptionHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler(RecursoNaoEncontradoException.class)
    ProblemDetail naoEncontrado(RecursoNaoEncontradoException e) {
        ProblemDetail p = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.getMessage());
        p.setTitle("Recurso não encontrado");
        p.setType(URI.create("urn:planosvoo:erro:" + e.getCodigo().toLowerCase().replace('_', '-')));
        p.setProperty("codigo", e.getCodigo());
        return p;
    }
}
