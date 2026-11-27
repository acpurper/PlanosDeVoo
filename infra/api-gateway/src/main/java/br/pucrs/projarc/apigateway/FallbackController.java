package br.pucrs.projarc.apigateway;

import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ServerWebExchange;

import java.net.URI;
import java.util.concurrent.TimeoutException;

import static org.springframework.cloud.gateway.support.ServerWebExchangeUtils.CIRCUITBREAKER_EXECUTION_EXCEPTION_ATTR;

/**
 * Resposta do gateway quando o serviço de destino não responde. Segue o mesmo formato RFC 7807
 * (com {@code codigo}) usado pelas APIs de negócio, para que o cliente trate os erros de forma uniforme.
 */
@RestController
public class FallbackController {

    @RequestMapping("/fallback/{servico}")
    public ResponseEntity<ProblemDetail> servicoIndisponivel(@PathVariable String servico, ServerWebExchange exchange) {
        Throwable causa = exchange.getAttribute(CIRCUITBREAKER_EXECUTION_EXCEPTION_ATTR);
        Motivo motivo = Motivo.de(causa);

        ProblemDetail p = ProblemDetail.forStatusAndDetail(motivo.status, motivo.detalhe(servico));
        p.setTitle("Serviço indisponível");
        p.setType(URI.create("urn:planosvoo:erro:servico-indisponivel"));
        p.setProperty("codigo", "SERVICO_INDISPONIVEL");
        p.setProperty("servico", servico);
        p.setProperty("motivo", motivo.name());
        return ResponseEntity.status(motivo.status).body(p);
    }

    private enum Motivo {
        TEMPO_ESGOTADO(HttpStatus.GATEWAY_TIMEOUT, "não respondeu dentro do tempo limite"),
        CIRCUITO_ABERTO(HttpStatus.SERVICE_UNAVAILABLE, "falhou repetidamente; o gateway suspendeu temporariamente o encaminhamento"),
        SEM_CONEXAO(HttpStatus.SERVICE_UNAVAILABLE, "não tem instância registrada ou recusou a conexão");

        private final HttpStatus status;
        private final String explicacao;

        Motivo(HttpStatus status, String explicacao) {
            this.status = status;
            this.explicacao = explicacao;
        }

        String detalhe(String servico) {
            return "O serviço " + servico + " " + explicacao + ". Tente novamente em instantes.";
        }

        static Motivo de(Throwable causa) {
            if (causa instanceof TimeoutException) {
                return TEMPO_ESGOTADO;
            }
            if (causa instanceof CallNotPermittedException) {
                return CIRCUITO_ABERTO;
            }
            return SEM_CONEXAO;
        }
    }
}
