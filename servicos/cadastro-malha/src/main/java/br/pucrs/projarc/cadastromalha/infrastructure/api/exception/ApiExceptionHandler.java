package br.pucrs.projarc.cadastromalha.infrastructure.api.exception;

import br.pucrs.projarc.cadastromalha.domain.exception.DominioException;
import br.pucrs.projarc.cadastromalha.domain.exception.RecursoDuplicadoException;
import br.pucrs.projarc.cadastromalha.domain.exception.RecursoNaoEncontradoException;
import br.pucrs.projarc.cadastromalha.domain.exception.RegraDeNegocioException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.net.URI;
import java.util.Map;

@RestControllerAdvice
public class ApiExceptionHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler(RecursoNaoEncontradoException.class)
    ProblemDetail naoEncontrado(RecursoNaoEncontradoException e) {
        return problema(HttpStatus.NOT_FOUND, "Recurso não encontrado", e);
    }

    @ExceptionHandler(RecursoDuplicadoException.class)
    ProblemDetail duplicado(RecursoDuplicadoException e) {
        return problema(HttpStatus.CONFLICT, "Recurso já cadastrado", e);
    }

    @ExceptionHandler(RegraDeNegocioException.class)
    ProblemDetail regraDeNegocio(RegraDeNegocioException e) {
        return problema(HttpStatus.UNPROCESSABLE_ENTITY, "Regra de negócio violada", e);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    ProblemDetail integridade(DataIntegrityViolationException e) {
        ProblemDetail p = ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT,
                "A operação viola uma restrição de integridade do cadastro.");
        p.setTitle("Conflito de dados");
        p.setProperty("codigo", "CONFLITO_DADOS");
        return p;
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException e, HttpHeaders headers,
                                                                  HttpStatusCode status, WebRequest request) {
        ProblemDetail p = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, "Requisição com campos inválidos.");
        p.setTitle("Requisição inválida");
        p.setProperty("codigo", "REQUISICAO_INVALIDA");
        p.setProperty("campos", e.getBindingResult().getFieldErrors().stream()
                .map(f -> Map.of("campo", f.getField(), "erro", String.valueOf(f.getDefaultMessage())))
                .toList());
        return ResponseEntity.badRequest().body(p);
    }

    private ProblemDetail problema(HttpStatus status, String titulo, DominioException e) {
        ProblemDetail p = ProblemDetail.forStatusAndDetail(status, e.getMessage());
        p.setTitle(titulo);
        p.setType(URI.create("urn:planosvoo:erro:" + e.getCodigo().toLowerCase().replace('_', '-')));
        p.setProperty("codigo", e.getCodigo());
        return p;
    }
}

