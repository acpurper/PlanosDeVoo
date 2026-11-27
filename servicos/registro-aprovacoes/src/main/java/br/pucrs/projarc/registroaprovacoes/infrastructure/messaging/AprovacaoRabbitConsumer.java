package br.pucrs.projarc.registroaprovacoes.infrastructure.messaging;

import br.pucrs.projarc.registroaprovacoes.application.usecases.RegistrarAprovacaoUseCase;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.rabbitmq.client.Channel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;

/**
 * Consumidor com confirmação manual (ACK): só confirma a mensagem ao broker depois que a
 * transação de banco concluiu com sucesso. Falhas transitórias de persistência devolvem NACK
 * com requeue=true; mensagens malformadas vão para a DLQ (requeue=false).
 */
@Component
public class AprovacaoRabbitConsumer {

    private static final Logger log = LoggerFactory.getLogger(AprovacaoRabbitConsumer.class);

    private final RegistrarAprovacaoUseCase registrarAprovacao;
    private final ObjectMapper json;

    public AprovacaoRabbitConsumer(RegistrarAprovacaoUseCase registrarAprovacao, ObjectMapper json) {
        this.registrarAprovacao = registrarAprovacao;
        this.json = json;
    }

    @RabbitListener(queues = RabbitTopologyConfig.QUEUE_REGISTRO, ackMode = "MANUAL")
    public void consumir(Message message, Channel channel) throws IOException {
        long tag = message.getMessageProperties().getDeliveryTag();
        String corpo = new String(message.getBody(), StandardCharsets.UTF_8);

        PlanoAprovadoMensagem dto;
        try {
            dto = json.readValue(corpo, PlanoAprovadoMensagem.class);
        } catch (JsonProcessingException | RuntimeException e) {
            log.error("Mensagem de aprovação inválida encaminhada para DLQ: {}", e.getMessage());
            channel.basicNack(tag, false, false);
            return;
        }

        try {
            registrarAprovacao.executar(dto.paraDominio(LocalDateTime.now()));
            channel.basicAck(tag, false);
        } catch (IllegalArgumentException | NullPointerException e) {
            log.error("Contrato incompleto na mensagem de aprovação (encaminhada para DLQ): {}", e.getMessage());
            channel.basicNack(tag, false, false);
        } catch (Exception e) {
            log.error("Falha ao persistir aprovação do plano {}; mensagem não confirmada (requeue=true): {}",
                    dto.planoId(), e.getMessage());
            channel.basicNack(tag, false, true);
        }
    }
}
