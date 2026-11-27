package br.pucrs.projarc.gestaoplanosvoo.infrastructure.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.time.Duration;

@Configuration
public class CadastroMalhaHttpConfig {

    @Bean
    @LoadBalanced
    RestClient.Builder cadastroMalhaRestClientBuilder(
            @Value("${app.cadastro-malha.connect-timeout-ms:2000}") int connectTimeoutMs,
            @Value("${app.cadastro-malha.read-timeout-ms:3000}") int readTimeoutMs) {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofMillis(connectTimeoutMs));
        factory.setReadTimeout(Duration.ofMillis(readTimeoutMs));
        return RestClient.builder().requestFactory(factory);
    }
}

