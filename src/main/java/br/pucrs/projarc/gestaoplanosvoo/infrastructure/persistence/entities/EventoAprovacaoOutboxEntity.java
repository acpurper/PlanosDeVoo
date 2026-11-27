package br.pucrs.projarc.gestaoplanosvoo.infrastructure.persistence.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "evento_aprovacao_outbox")
public class EventoAprovacaoOutboxEntity {

    @Id
    @Column(name = "evento_id")
    private UUID eventoId;

    @Column(name = "plano_id", nullable = false, unique = true)
    private Long planoId;

    @Column(name = "versao_contrato", nullable = false)
    private String versaoContrato;

    @Column(name = "payload", nullable = false, columnDefinition = "TEXT")
    private String payload;

    @Column(name = "criado_em", nullable = false)
    private LocalDateTime criadoEm;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private StatusOutbox status;

    @Column(name = "tentativas", nullable = false)
    private int tentativas;

    @Column(name = "publicado_em")
    private LocalDateTime publicadoEm;

    @Column(name = "ultimo_erro", columnDefinition = "TEXT")
    private String ultimoErro;

    protected EventoAprovacaoOutboxEntity() {
    }

    public EventoAprovacaoOutboxEntity(UUID eventoId, Long planoId, String versaoContrato,
                                       String payload, LocalDateTime criadoEm) {
        this.eventoId = eventoId;
        this.planoId = planoId;
        this.versaoContrato = versaoContrato;
        this.payload = payload;
        this.criadoEm = criadoEm;
        this.status = StatusOutbox.PENDENTE;
        this.tentativas = 0;
    }

    public void marcarPublicado(LocalDateTime instante) {
        this.tentativas++;
        this.status = StatusOutbox.PUBLICADO;
        this.publicadoEm = instante;
        this.ultimoErro = null;
    }

    public void registrarFalha(String erro) {
        this.tentativas++;
        this.status = StatusOutbox.FALHA_ENVIO;
        this.ultimoErro = erro;
    }

    public UUID getEventoId() { return eventoId; }
    public Long getPlanoId() { return planoId; }
    public String getVersaoContrato() { return versaoContrato; }
    public String getPayload() { return payload; }
    public LocalDateTime getCriadoEm() { return criadoEm; }
    public StatusOutbox getStatus() { return status; }
    public int getTentativas() { return tentativas; }
    public LocalDateTime getPublicadoEm() { return publicadoEm; }
    public String getUltimoErro() { return ultimoErro; }
}
