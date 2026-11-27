package br.pucrs.projarc.registroaprovacoes.infrastructure.api;

import br.pucrs.projarc.registroaprovacoes.application.dto.RegistroAprovacaoResponse;
import br.pucrs.projarc.registroaprovacoes.application.usecases.ConsultarRegistrosAprovacaoUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/aprovacoes")
@Tag(name = "Histórico de planos aprovados")
public class RegistroAprovacaoController {

    private final ConsultarRegistrosAprovacaoUseCase consultar;

    public RegistroAprovacaoController(ConsultarRegistrosAprovacaoUseCase consultar) {
        this.consultar = consultar;
    }

    @GetMapping
    @Operation(summary = "Listar registros históricos de planos aprovados")
    public List<RegistroAprovacaoResponse> listar() {
        return consultar.listar();
    }

    @GetMapping("/{planoId}")
    @Operation(summary = "Consultar histórico de aprovação pelo identificador do plano")
    @ApiResponse(responseCode = "200", description = "Registro histórico encontrado")
    @ApiResponse(responseCode = "404", description = "Plano sem aprovação registrada")
    public RegistroAprovacaoResponse buscarPorPlano(@PathVariable Long planoId) {
        return consultar.buscarPorPlano(planoId);
    }
}
