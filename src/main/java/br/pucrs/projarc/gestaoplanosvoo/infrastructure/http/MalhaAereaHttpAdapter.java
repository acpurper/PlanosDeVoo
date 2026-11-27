package br.pucrs.projarc.gestaoplanosvoo.infrastructure.http;

import br.pucrs.projarc.gestaoplanosvoo.domain.exception.ServicoExternoIndisponivelException;
import br.pucrs.projarc.gestaoplanosvoo.domain.model.Aeroporto;
import br.pucrs.projarc.gestaoplanosvoo.domain.model.Aerovia;
import br.pucrs.projarc.gestaoplanosvoo.domain.model.Vaga;
import br.pucrs.projarc.gestaoplanosvoo.domain.repository.MalhaAereaPort;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class MalhaAereaHttpAdapter implements MalhaAereaPort {

    private final RestClient http;

    public MalhaAereaHttpAdapter(@LoadBalanced RestClient.Builder builder,
                                 @Value("${app.cadastro-malha.base-url:http://cadastromalha}") String baseUrl) {
        this.http = builder.baseUrl(baseUrl).build();
    }

    @Override
    public Optional<Aeroporto> buscarAeroporto(String codigo) {
        try {
            AeroportoDto dto = http.get()
                    .uri("/aeroportos/{codigo}", codigo)
                    .retrieve()
                    .body(AeroportoDto.class);
            return Optional.ofNullable(dto).map(MalhaAereaHttpAdapter::paraDominio);
        } catch (HttpClientErrorException.NotFound e) {
            return Optional.empty();
        } catch (RestClientException | IllegalStateException e) {
            throw indisponivel("consultar aeroporto " + codigo, e);
        }
    }

    @Override
    public Optional<Aerovia> buscarAerovia(String id) {
        try {
            AeroviaDto dto = http.get()
                    .uri("/aerovias/{id}", id)
                    .retrieve()
                    .body(AeroviaDto.class);
            if (dto == null) {
                return Optional.empty();
            }
            Aeroporto origem = buscarAeroporto(dto.origem())
                    .orElseThrow(() -> new ServicoExternoIndisponivelException(
                            "Aeroporto de origem " + dto.origem() + " da aerovia " + id + " não retornado pelo cadastro."));
            Aeroporto destino = buscarAeroporto(dto.destino())
                    .orElseThrow(() -> new ServicoExternoIndisponivelException(
                            "Aeroporto de destino " + dto.destino() + " da aerovia " + id + " não retornado pelo cadastro."));
            return Optional.of(new Aerovia(dto.id(), origem, destino, dto.distanciaKm()));
        } catch (HttpClientErrorException.NotFound e) {
            return Optional.empty();
        } catch (RestClientException | IllegalStateException e) {
            throw indisponivel("consultar aerovia " + id, e);
        }
    }

    @Override
    public List<Aeroporto> listarAeroportos() {
        try {
            List<AeroportoDto> dtos = http.get()
                    .uri("/aeroportos")
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {});
            return dtos == null ? List.of() : dtos.stream().map(MalhaAereaHttpAdapter::paraDominio).toList();
        } catch (RestClientException | IllegalStateException e) {
            throw indisponivel("listar aeroportos", e);
        }
    }

    @Override
    public List<Aerovia> listarAerovias() {
        try {
            Map<String, Aeroporto> porCodigo = listarAeroportos().stream()
                    .collect(Collectors.toMap(Aeroporto::getCodigo, Function.identity()));
            List<AeroviaDto> dtos = http.get()
                    .uri("/aerovias")
                    .retrieve()
                    .body(new ParameterizedTypeReference<>() {});
            if (dtos == null) {
                return List.of();
            }
            return dtos.stream().map(dto -> {
                Aeroporto origem = porCodigo.get(dto.origem());
                Aeroporto destino = porCodigo.get(dto.destino());
                if (origem == null || destino == null) {
                    throw new ServicoExternoIndisponivelException(
                            "Dados inconsistentes na malha remota para a aerovia " + dto.id() + ".");
                }
                return new Aerovia(dto.id(), origem, destino, dto.distanciaKm());
            }).toList();
        } catch (RestClientException | IllegalStateException e) {
            throw indisponivel("listar aerovias", e);
        }
    }

    private static Aeroporto paraDominio(AeroportoDto dto) {
        List<Vaga> vagas = dto.vagas() == null ? List.of()
                : dto.vagas().stream()
                        .map(v -> new Vaga(v.id(), v.aeroportoCodigo(), v.numero()))
                        .toList();
        return new Aeroporto(dto.codigo(), dto.nome(), vagas);
    }

    private static ServicoExternoIndisponivelException indisponivel(String acao, Exception causa) {
        return new ServicoExternoIndisponivelException(
                "Não foi possível " + acao + ": o serviço de cadastro da malha aérea está indisponível.", causa);
    }

    record VagaDto(Long id, String aeroportoCodigo, int numero) {
    }

    record AeroportoDto(String codigo, String nome, int totalVagas, List<VagaDto> vagas) {
    }

    record AeroviaDto(String id, String origem, String destino, double distanciaKm) {
    }
}

