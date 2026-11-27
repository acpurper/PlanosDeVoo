package br.pucrs.projarc.gestaoplanosvoo.infrastructure.persistence.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "reserva_vaga")
public class ReservaVagaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "plano_id")
    private Long planoId;

    @Column(name = "vaga_id")
    private Long vagaId;

    @Column(name = "aeroporto_codigo", nullable = false)
    private String aeroportoCodigo;

    @Column(name = "vaga_numero", nullable = false)
    private int vagaNumero;

    @Column(name = "slot_inicio")
    private LocalDateTime slotInicio;

    protected ReservaVagaEntity() {
    }

    public ReservaVagaEntity(Long planoId, Long vagaId, String aeroportoCodigo, int vagaNumero, LocalDateTime slotInicio) {
        this.planoId = planoId;
        this.vagaId = vagaId;
        this.aeroportoCodigo = aeroportoCodigo;
        this.vagaNumero = vagaNumero;
        this.slotInicio = slotInicio;
    }

    public Long getId() { return id; }
    public Long getPlanoId() { return planoId; }
    public Long getVagaId() { return vagaId; }
    public String getAeroportoCodigo() { return aeroportoCodigo; }
    public int getVagaNumero() { return vagaNumero; }
    public LocalDateTime getSlotInicio() { return slotInicio; }
}
