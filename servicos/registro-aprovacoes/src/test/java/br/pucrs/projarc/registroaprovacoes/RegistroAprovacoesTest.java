package br.pucrs.projarc.registroaprovacoes;

import br.pucrs.projarc.registroaprovacoes.infrastructure.messaging.AprovacaoRabbitConsumer;
import com.rabbitmq.client.Channel;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
        "eureka.client.enabled=false",
        "spring.rabbitmq.listener.simple.auto-startup=false",
        "spring.datasource.url=jdbc:h2:mem:registroaprovacoes;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DEFAULT_NULL_ORDERING=HIGH",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password="
})
class RegistroAprovacoesTest {

    @Autowired
    AprovacaoRabbitConsumer consumer;

    @Autowired
    TestRestTemplate http;

    @Test
    void consomeMensagemPersisteHistoricoCompletoEEhIdempotenteEmReentrega() throws Exception {
        UUID eventoId = UUID.nameUUIDFromBytes("plano-aprovado-101".getBytes(StandardCharsets.UTF_8));
        String json = """
                {
                  "eventoId": "%s",
                  "versaoContrato": "1.0",
                  "planoId": 101,
                  "aprovadoEm": "2026-11-20T10:15:00",
                  "criador": "despachante.sul",
                  "piloto": { "id": 1, "nome": "Carlos Andrade" },
                  "aeronave": {
                    "prefixo": "PR-AZA",
                    "categoria": "PASSAGEIROS",
                    "velocidadeCruzeiroKmh": 850.0,
                    "autonomiaKm": 5000.0,
                    "autonomiaSeguraKm": 4250.0,
                    "companhiaAerea": "Aerosul Linhas Aéreas",
                    "capacidadePassageiros": 186
                  },
                  "origemCodigo": "POA",
                  "origemNome": "Aeroporto Internacional Salgado Filho",
                  "destinoCodigo": "GRU",
                  "destinoNome": "Aeroporto Internacional de Guarulhos",
                  "dataHoraPartida": "2026-12-01T08:10:00",
                  "chegadaPrevista": "2026-12-01T09:12:00",
                  "trechos": [
                    {
                      "ordem": 1,
                      "aeroviaId": "R2",
                      "origemCodigo": "POA",
                      "destinoCodigo": "GRU",
                      "distanciaKm": 865.0,
                      "altitudePes": 30000,
                      "horarioEntrada": "2026-12-01T08:10:00",
                      "duracaoMin": 62,
                      "horarioChegada": "2026-12-01T09:12:00",
                      "passagem": "POUSO",
                      "pouso": {
                        "aeroportoCodigo": "GRU",
                        "vagaNumero": 1,
                        "permanenciaMin": 60,
                        "fimPermanencia": "2026-12-01T10:12:00"
                      }
                    }
                  ]
                }
                """.formatted(eventoId);

        Channel channel = mock(Channel.class);
        consumer.consumir(mensagem(json, 1L), channel);
        // Reentrega da mesma mensagem pelo broker: deve confirmar sem duplicar registro
        consumer.consumir(mensagem(json, 2L), channel);

        verify(channel, times(1)).basicAck(1L, false);
        verify(channel, times(1)).basicAck(2L, false);

        var lista = http.exchange("/aprovacoes", HttpMethod.GET, null,
                new ParameterizedTypeReference<List<Map<String, Object>>>() {});
        assertThat(lista.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(lista.getBody()).hasSize(1);

        var detalhe = http.getForEntity("/aprovacoes/101", Map.class);
        assertThat(detalhe.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(detalhe.getBody())
                .containsEntry("planoId", 101)
                .containsEntry("criador", "despachante.sul")
                .containsEntry("versaoContrato", "1.0");
    }

    @Test
    void mensagemMalformadaRecebeNackSemConfirmarConsumoERecursoInexistenteDa404() throws Exception {
        Channel channel = mock(Channel.class);
        consumer.consumir(mensagem("{json-invalido", 9L), channel);
        verify(channel).basicNack(9L, false, false);

        assertThat(http.getForEntity("/aprovacoes/999", Map.class).getStatusCode())
                .isEqualTo(HttpStatus.NOT_FOUND);
    }

    private static Message mensagem(String corpo, long deliveryTag) {
        MessageProperties props = new MessageProperties();
        props.setDeliveryTag(deliveryTag);
        props.setContentType(MessageProperties.CONTENT_TYPE_JSON);
        return new Message(corpo.getBytes(StandardCharsets.UTF_8), props);
    }
}
