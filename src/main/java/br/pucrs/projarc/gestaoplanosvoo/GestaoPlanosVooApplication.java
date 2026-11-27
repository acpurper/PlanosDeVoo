package br.pucrs.projarc.gestaoplanosvoo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class GestaoPlanosVooApplication {

    public static void main(String[] args) {
        SpringApplication.run(GestaoPlanosVooApplication.class, args);
    }
}
