package br.pucrs.projarc.gestaoplanosvoo.domain;

import br.pucrs.projarc.gestaoplanosvoo.domain.model.Altitude;
import br.pucrs.projarc.gestaoplanosvoo.domain.model.PlanoAprovadoEvento;
import br.pucrs.projarc.gestaoplanosvoo.domain.model.PlanoDeVoo;
import br.pucrs.projarc.gestaoplanosvoo.domain.model.Pouso;
import org.junit.jupiter.api.Test;

import static br.pucrs.projarc.gestaoplanosvoo.domain.Malha.*;
import static org.assertj.core.api.Assertions.assertThat;

class PlanoAprovadoEventoTest {

    @Test
    void geraSnapshotCompletoComEventoIdDeterministico() {
        PlanoDeVoo plano = PlanoDeVoo.reconstituir(
                42L, PILOTO, PASSAGEIROS, POA, GRU, as(8, 10),
                br.pucrs.projarc.gestaoplanosvoo.domain.model.SituacaoPlano.EM_EDICAO,
                java.util.List.of(), 0L);
        plano.adicionarTrecho(R2, new Altitude(30_000), as(8, 10), new Pouso(vaga(GRU, 1), 60));
        plano.aprovar(TUDO_LIVRE);

        PlanoAprovadoEvento e1 = PlanoAprovadoEvento.de(plano, as(7, 0));
        PlanoAprovadoEvento e2 = PlanoAprovadoEvento.de(plano, as(7, 5));

        assertThat(e1.eventoId()).isEqualTo(e2.eventoId());
        assertThat(e1.versaoContrato()).isEqualTo(PlanoAprovadoEvento.VERSAO_ATUAL);
        assertThat(e1.planoId()).isEqualTo(42L);
        assertThat(e1.piloto().nome()).isEqualTo(PILOTO.getNome());
        assertThat(e1.aeronave().prefixo()).isEqualTo(PASSAGEIROS.getPrefixo());
        assertThat(e1.aeronave().categoria()).isEqualTo("PASSAGEIROS");
        assertThat(e1.origemCodigo()).isEqualTo("POA");
        assertThat(e1.destinoCodigo()).isEqualTo("GRU");
        assertThat(e1.trechos()).singleElement().satisfies(t -> {
            assertThat(t.aeroviaId()).isEqualTo("R2");
            assertThat(t.altitudePes()).isEqualTo(30_000);
            assertThat(t.passagem()).isEqualTo("POUSO");
            assertThat(t.pouso().aeroportoCodigo()).isEqualTo("GRU");
            assertThat(t.pouso().vagaNumero()).isEqualTo(1);
            assertThat(t.pouso().permanenciaMin()).isEqualTo(60);
        });
    }
}
