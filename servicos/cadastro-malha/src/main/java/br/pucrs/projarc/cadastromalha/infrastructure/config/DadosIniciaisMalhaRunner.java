package br.pucrs.projarc.cadastromalha.infrastructure.config;

import br.pucrs.projarc.cadastromalha.application.dto.request.CadastrarAeroportoRequest;
import br.pucrs.projarc.cadastromalha.application.dto.request.CadastrarAeroviaRequest;
import br.pucrs.projarc.cadastromalha.application.usecases.CadastrarAeroportoUseCase;
import br.pucrs.projarc.cadastromalha.application.usecases.CadastrarAeroviaUseCase;
import br.pucrs.projarc.cadastromalha.domain.repository.CadastroMalhaRepositoryPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
public class DadosIniciaisMalhaRunner implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(DadosIniciaisMalhaRunner.class);

    private final CadastroMalhaRepositoryPort malha;
    private final CadastrarAeroportoUseCase cadastrarAeroporto;
    private final CadastrarAeroviaUseCase cadastrarAerovia;

    public DadosIniciaisMalhaRunner(CadastroMalhaRepositoryPort malha,
                                    CadastrarAeroportoUseCase cadastrarAeroporto,
                                    CadastrarAeroviaUseCase cadastrarAerovia) {
        this.malha = malha;
        this.cadastrarAeroporto = cadastrarAeroporto;
        this.cadastrarAerovia = cadastrarAerovia;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (!malha.listarAeroportos().isEmpty()) {
            log.info("Malha aérea já inicializada; mantendo dados existentes sem sobrescrita.");
            return;
        }

        cadastrarAeroporto.executar(new CadastrarAeroportoRequest("POA", "Aeroporto Internacional Salgado Filho — Porto Alegre", 41));
        cadastrarAeroporto.executar(new CadastrarAeroportoRequest("FLN", "Aeroporto Internacional de Florianópolis/Hercílio Luz", 16));
        cadastrarAeroporto.executar(new CadastrarAeroportoRequest("CWB", "Aeroporto Internacional Afonso Pena — Curitiba", 26));
        cadastrarAeroporto.executar(new CadastrarAeroportoRequest("GRU", "Aeroporto Internacional de São Paulo/Guarulhos", 115));

        cadastrarAerovia.executar(new CadastrarAeroviaRequest("R1", "POA", "FLN", 363.0));
        cadastrarAerovia.executar(new CadastrarAeroviaRequest("R2", "POA", "GRU", 865.0));
        cadastrarAerovia.executar(new CadastrarAeroviaRequest("R3", "GRU", "POA", 865.0));
        cadastrarAerovia.executar(new CadastrarAeroviaRequest("R4", "FLN", "CWB", 245.0));
        cadastrarAerovia.executar(new CadastrarAeroviaRequest("R5", "CWB", "FLN", 245.0));
        cadastrarAerovia.executar(new CadastrarAeroviaRequest("R6", "CWB", "GRU", 360.0));
        cadastrarAerovia.executar(new CadastrarAeroviaRequest("R7", "GRU", "CWB", 360.0));
        cadastrarAerovia.executar(new CadastrarAeroviaRequest("R8", "FLN", "POA", 363.0));

        log.info("Carga inicial da malha concluída: POA, FLN, CWB, GRU e aerovias R1 a R8.");
    }
}

