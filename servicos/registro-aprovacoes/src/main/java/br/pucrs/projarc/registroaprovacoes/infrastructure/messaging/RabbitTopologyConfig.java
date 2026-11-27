package br.pucrs.projarc.registroaprovacoes.infrastructure.messaging;

import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Declarables;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitTopologyConfig {

    public static final String EXCHANGE_APROVACOES = "planos.aprovacoes.exchange";
    public static final String ROUTING_KEY_APROVADO = "plano.aprovado";
    public static final String QUEUE_REGISTRO = "planos.aprovacoes.registro.queue";

    public static final String DLX_APROVACOES = "planos.aprovacoes.dlx";
    public static final String ROUTING_KEY_DLQ = "plano.aprovado.dlq";
    public static final String DLQ_REGISTRO = "planos.aprovacoes.registro.dlq";

    @Bean
    Declarables topologiaRabbitAprovacoes() {
        DirectExchange exchange = new DirectExchange(EXCHANGE_APROVACOES, true, false);
        DirectExchange dlx = new DirectExchange(DLX_APROVACOES, true, false);

        Queue filaPrincipal = QueueBuilder.durable(QUEUE_REGISTRO)
                .withArgument("x-dead-letter-exchange", DLX_APROVACOES)
                .withArgument("x-dead-letter-routing-key", ROUTING_KEY_DLQ)
                .build();
        Queue dlq = QueueBuilder.durable(DLQ_REGISTRO).build();

        return new Declarables(
                exchange,
                dlx,
                filaPrincipal,
                dlq,
                BindingBuilder.bind(filaPrincipal).to(exchange).with(ROUTING_KEY_APROVADO),
                BindingBuilder.bind(dlq).to(dlx).with(ROUTING_KEY_DLQ));
    }
}
