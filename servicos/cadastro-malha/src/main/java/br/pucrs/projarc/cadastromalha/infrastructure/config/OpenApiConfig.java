package br.pucrs.projarc.cadastromalha.infrastructure.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    OpenAPI openApi() {
        return new OpenAPI().info(new Info()
                .title("Microsserviço de Cadastro da Rede Aérea")
                .version("0.1.0")
                .description("Cadastro e consulta de aeroportos, vagas e aerovias."));
    }
}

