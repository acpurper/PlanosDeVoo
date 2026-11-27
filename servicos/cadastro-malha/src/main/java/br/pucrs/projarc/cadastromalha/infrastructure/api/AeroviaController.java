package br.pucrs.projarc.cadastromalha.infrastructure.api;

import br.pucrs.projarc.cadastromalha.application.dto.request.CadastrarAeroviaRequest;
import br.pucrs.projarc.cadastromalha.application.dto.response.AeroviaResponse;
import br.pucrs.projarc.cadastromalha.application.usecases.CadastrarAeroviaUseCase;
import br.pucrs.projarc.cadastromalha.application.usecases.ConsultarAeroviasUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/aerovias")
@Tag(name = "Aerovias")
public class AeroviaController {

    private final CadastrarAeroviaUseCase cadastrar;
    private final ConsultarAeroviasUseCase consultar;

    public AeroviaController(CadastrarAeroviaUseCase cadastrar, ConsultarAeroviasUseCase consultar) {
        this.cadastrar = cadastrar;
        this.consultar = consultar;
    }

    @PostMapping
    @Operation(summary = "Cadastrar aerovia (imutável após criação)")
    @ApiResponse(responseCode = "201", description = "Aerovia cadastrada")
    @ApiResponse(responseCode = "400", description = "Campos obrigatórios ausentes ou inválidos")
    @ApiResponse(responseCode = "404", description = "Aeroporto de origem ou destino inexistente")
    @ApiResponse(responseCode = "409", description = "Identificador de aerovia já existente")
    @ApiResponse(responseCode = "422", description = "Origem igual ao destino ou distância inválida")
    public ResponseEntity<AeroviaResponse> cadastrar(@Valid @RequestBody CadastrarAeroviaRequest req) {
        AeroviaResponse criada = cadastrar.executar(req);
        URI local = ServletUriComponentsBuilder.fromCurrentRequest().path("/{id}")
                .buildAndExpand(criada.id()).toUri();
        return ResponseEntity.created(local).body(criada);
    }

    @GetMapping
    @Operation(summary = "Listar aerovias, com filtro opcional por origem e/ou destino")
    public List<AeroviaResponse> listar(
            @Parameter(example = "POA") @RequestParam(required = false) String origem,
            @Parameter(example = "GRU") @RequestParam(required = false) String destino) {
        return consultar.listar(origem, destino);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consultar aerovia por identificador")
    @ApiResponse(responseCode = "200", description = "Aerovia encontrada")
    @ApiResponse(responseCode = "404", description = "Aerovia inexistente")
    public AeroviaResponse buscar(@PathVariable String id) {
        return consultar.buscar(id);
    }
}

