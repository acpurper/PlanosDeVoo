package br.pucrs.projarc.gestaoplanosvoo.infrastructure.http;

import br.pucrs.projarc.gestaoplanosvoo.domain.exception.ServicoExternoIndisponivelException;
import br.pucrs.projarc.gestaoplanosvoo.domain.model.Aeroporto;
import br.pucrs.projarc.gestaoplanosvoo.domain.model.Aerovia;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.time.Duration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class MalhaAereaHttpAdapterTest {

    private CadastroMalhaStubServer stub;
    private MalhaAereaHttpAdapter adapter;

    @BeforeEach
    void iniciar() {
        stub = new CadastroMalhaStubServer();
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(Duration.ofMillis(300));
        factory.setReadTimeout(Duration.ofMillis(300));
        adapter = new MalhaAereaHttpAdapter(RestClient.builder().requestFactory(factory), stub.baseUrl());
    }

    @AfterEach
    void encerrar() {
        stub.close();
    }

    @Test
    void consultaAeroportoVagasEAeroviaPorHttp() {
        Aeroporto poa = adapter.buscarAeroporto("POA").orElseThrow();
        assertThat(poa.getVagas()).hasSize(41);

        Aerovia r2 = adapter.buscarAerovia("R2").orElseThrow();
        assertThat(r2.getOrigem().getCodigo()).isEqualTo("POA");
        assertThat(r2.getDestino().getCodigo()).isEqualTo("GRU");
        assertThat(r2.getDistanciaKm()).isEqualTo(865.0);

        assertThat(adapter.listarAeroportos()).hasSize(4);
        assertThat(adapter.listarAerovias()).hasSize(8);
    }

    @Test
    void distingueRecursoNaoEncontradoDeIndisponibilidadeETimeout() {
        assertThat(adapter.buscarAeroporto("INEXISTENTE")).isEmpty();
        assertThat(adapter.buscarAerovia("R999")).isEmpty();

        stub.setForcarErro503(true);
        assertThatThrownBy(() -> adapter.buscarAeroporto("POA"))
                .isInstanceOf(ServicoExternoIndisponivelException.class);
        assertThatThrownBy(() -> adapter.buscarAerovia("R1"))
                .isInstanceOf(ServicoExternoIndisponivelException.class);

        stub.setForcarErro503(false);
        stub.setAtrasoMs(600);
        assertThatThrownBy(() -> adapter.buscarAerovia("R1"))
                .isInstanceOf(ServicoExternoIndisponivelException.class);
    }

    @Test
    void enxergaNovoAeroportoEAeroviaSemAlterarCodigoDaGestao() {
        stub.cadastrarAeroporto("GIG", "Galeão", 10);
        stub.cadastrarAerovia("R9", "GRU", "GIG", 358);

        Aerovia r9 = adapter.buscarAerovia("R9").orElseThrow();
        assertThat(r9.getDestino().getCodigo()).isEqualTo("GIG");
        assertThat(r9.getDestino().getVagas()).hasSize(10);
    }
}

