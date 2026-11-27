package br.pucrs.projarc.apigateway;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.reactive.server.WebTestClient;

/**
 * Sem Eureka: a descoberta é simulada pelo SimpleDiscoveryClient, com a única instância apontando para uma
 * porta onde nada escuta. Verifica que o gateway responde com o erro padronizado em vez de um 500 genérico.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
        "eureka.client.enabled=false",
        "spring.cloud.discovery.client.simple.instances.gestaoplanosvoo[0].uri=http://localhost:1",
        "spring.cloud.discovery.client.simple.instances.cadastromalha[0].uri=http://localhost:1",
        "spring.cloud.discovery.client.simple.instances.registroaprovacoes[0].uri=http://localhost:1"
})
@AutoConfigureWebTestClient
class RotaGestaoIndisponivelTest {

    @Autowired
    WebTestClient http;

    @Test
    void destinoForaDoArRespondeProblemDetail503() {
        http.get().uri("/api/gestao/planos/1")
                .exchange()
                .expectStatus().isEqualTo(HttpStatus.SERVICE_UNAVAILABLE)
                .expectBody()
                .jsonPath("$.codigo").isEqualTo("SERVICO_INDISPONIVEL")
                .jsonPath("$.servico").isEqualTo("gestaoplanosvoo")
                .jsonPath("$.status").isEqualTo(503);
    }

    @Test
    void cadastroForaDoArRespondeProblemDetail503() {
        http.get().uri("/api/cadastro/aeroportos")
                .exchange()
                .expectStatus().isEqualTo(HttpStatus.SERVICE_UNAVAILABLE)
                .expectBody()
                .jsonPath("$.codigo").isEqualTo("SERVICO_INDISPONIVEL")
                .jsonPath("$.servico").isEqualTo("cadastromalha")
                .jsonPath("$.status").isEqualTo(503);
    }

    @Test
    void registroForaDoArRespondeProblemDetail503() {
        http.get().uri("/api/registro/aprovacoes")
                .exchange()
                .expectStatus().isEqualTo(HttpStatus.SERVICE_UNAVAILABLE)
                .expectBody()
                .jsonPath("$.codigo").isEqualTo("SERVICO_INDISPONIVEL")
                .jsonPath("$.servico").isEqualTo("registroaprovacoes")
                .jsonPath("$.status").isEqualTo(503);
    }

    @Test
    void erroDeOutroMetodoTambemCaiNoFallback() {
        http.post().uri("/api/gestao/planos/1/aprovacao")
                .exchange()
                .expectStatus().isEqualTo(HttpStatus.SERVICE_UNAVAILABLE)
                .expectBody().jsonPath("$.codigo").isEqualTo("SERVICO_INDISPONIVEL");
    }

    @Test
    void caminhoForaDasRotasNaoEhEncaminhado() {
        http.get().uri("/planos/1").exchange().expectStatus().isNotFound();
    }
}
