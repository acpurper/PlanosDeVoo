package br.pucrs.projarc.cadastromalha;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT, properties = {
        "eureka.client.enabled=false",
        "spring.datasource.url=jdbc:h2:mem:cadastromalha;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DEFAULT_NULL_ORDERING=HIGH",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password="
})
class CadastroMalhaApiTest {

    @Autowired
    TestRestTemplate http;

    @Test
    void cargaInicialContemQuatroAeroportosEOitoAerovias() {
        var aeroportos = http.exchange("/aeroportos", HttpMethod.GET, null,
                new ParameterizedTypeReference<List<Map<String, Object>>>() {});
        assertThat(aeroportos.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(aeroportos.getBody()).extracting(m -> m.get("codigo"))
                .contains("CWB", "FLN", "GRU", "POA");

        var vagasPoa = http.exchange("/aeroportos/POA/vagas", HttpMethod.GET, null,
                new ParameterizedTypeReference<List<Map<String, Object>>>() {});
        assertThat(vagasPoa.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(vagasPoa.getBody()).hasSize(41);

        var aerovias = http.exchange("/aerovias", HttpMethod.GET, null,
                new ParameterizedTypeReference<List<Map<String, Object>>>() {});
        assertThat(aerovias.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(aerovias.getBody()).hasSizeGreaterThanOrEqualTo(8);
    }

    @Test
    void cadastraNovoAeroportoENovaAeroviaEFiltraPorOrigemEDestino() {
        ResponseEntity<Map> novoAeroporto = http.postForEntity("/aeroportos",
                Map.of("codigo", "GIG", "nome", "Galeão — Rio de Janeiro", "quantidadeVagas", 12), Map.class);
        assertThat(novoAeroporto.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(novoAeroporto.getBody()).containsEntry("codigo", "GIG").containsEntry("totalVagas", 12);

        ResponseEntity<Map> novaAerovia = http.postForEntity("/aerovias",
                Map.of("id", "R9", "origem", "GRU", "destino", "GIG", "distanciaKm", 358.0), Map.class);
        assertThat(novaAerovia.getStatusCode()).isEqualTo(HttpStatus.CREATED);

        var filtradas = http.exchange("/aerovias?origem=GRU&destino=GIG", HttpMethod.GET, null,
                new ParameterizedTypeReference<List<Map<String, Object>>>() {});
        assertThat(filtradas.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(filtradas.getBody()).singleElement()
                .satisfies(a -> assertThat(a).containsEntry("id", "R9"));
    }

    @Test
    void rejeitaDuplicidadeAeroportoInexistenteEOrigemIgualDestino() {
        ResponseEntity<Map> dupAeroporto = http.postForEntity("/aeroportos",
                Map.of("codigo", "POA", "nome", "Duplicado", "quantidadeVagas", 5), Map.class);
        assertThat(dupAeroporto.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(dupAeroporto.getBody()).containsEntry("codigo", "RECURSO_DUPLICADO");

        ResponseEntity<Map> dupAerovia = http.postForEntity("/aerovias",
                Map.of("id", "R1", "origem", "POA", "destino", "GRU", "distanciaKm", 500.0), Map.class);
        assertThat(dupAerovia.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);

        ResponseEntity<Map> aeroportoInexistente = http.postForEntity("/aerovias",
                Map.of("id", "R99", "origem", "POA", "destino", "XYZ", "distanciaKm", 500.0), Map.class);
        assertThat(aeroportoInexistente.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);

        ResponseEntity<Map> mesmaOrigemDestino = http.postForEntity("/aerovias",
                Map.of("id", "R98", "origem", "POA", "destino", "POA", "distanciaKm", 100.0), Map.class);
        assertThat(mesmaOrigemDestino.getStatusCode()).isEqualTo(HttpStatus.UNPROCESSABLE_ENTITY);
    }

    @Test
    void consultaRecursoInexistenteResponde404() {
        assertThat(http.getForEntity("/aeroportos/NAOEXISTE", Map.class).getStatusCode())
                .isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(http.getForEntity("/aeroportos/NAOEXISTE/vagas", Map.class).getStatusCode())
                .isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(http.getForEntity("/aerovias/R404", Map.class).getStatusCode())
                .isEqualTo(HttpStatus.NOT_FOUND);
    }
}

