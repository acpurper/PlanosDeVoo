package br.pucrs.projarc.cadastromalha.infrastructure.api;

import br.pucrs.projarc.cadastromalha.application.dto.request.CadastrarAeroportoRequest;
import br.pucrs.projarc.cadastromalha.application.dto.response.AeroportoResponse;
import br.pucrs.projarc.cadastromalha.application.dto.response.VagaResponse;
import br.pucrs.projarc.cadastromalha.application.usecases.CadastrarAeroportoUseCase;
import br.pucrs.projarc.cadastromalha.application.usecases.ConsultarAeroportosUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/aeroportos")
@Tag(name = "Aeroportos e vagas")
public class AeroportoController {

    private final CadastrarAeroportoUseCase cadastrar;
    private final ConsultarAeroportosUseCase consultar;

    public AeroportoController(CadastrarAeroportoUseCase cadastrar, ConsultarAeroportosUseCase consultar) {
        this.cadastrar = cadastrar;
        this.consultar = consultar;
    }

    @PostMapping
    @Operation(summary = "Cadastrar aeroporto e suas vagas")
    @ApiResponse(responseCode = "201", description = "Aeroporto cadastrado")
    @ApiResponse(responseCode = "400", description = "Campos obrigatórios ausentes ou inválidos")
    @ApiResponse(responseCode = "409", description = "Código de aeroporto já existente")
    public ResponseEntity<AeroportoResponse> cadastrar(@Valid @RequestBody CadastrarAeroportoRequest req) {
        AeroportoResponse criado = cadastrar.executar(req);
        URI local = ServletUriComponentsBuilder.fromCurrentRequest().path("/{codigo}")
                .buildAndExpand(criado.codigo()).toUri();
        return ResponseEntity.created(local).body(criado);
    }

    @GetMapping
    @Operation(summary = "Listar aeroportos")
    public List<AeroportoResponse> listar() {
        return consultar.listar();
    }

    @GetMapping("/{codigo}")
    @Operation(summary = "Consultar aeroporto por código")
    @ApiResponse(responseCode = "200", description = "Aeroporto encontrado")
    @ApiResponse(responseCode = "404", description = "Aeroporto inexistente")
    public AeroportoResponse buscar(@PathVariable String codigo) {
        return consultar.buscar(codigo);
    }

    @GetMapping("/{codigo}/vagas")
    @Operation(summary = "Listar vagas cadastradas de um aeroporto")
    @ApiResponse(responseCode = "200", description = "Vagas do aeroporto")
    @ApiResponse(responseCode = "404", description = "Aeroporto inexistente")
    public List<VagaResponse> listarVagas(@PathVariable String codigo) {
        return consultar.listarVagas(codigo);
    }
}

