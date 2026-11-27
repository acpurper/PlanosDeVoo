package br.pucrs.projarc.gestaoplanosvoo.infrastructure.persistence.entities;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "trecho")
public class TrechoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "plano_id")
    private PlanoVooEntity plano;

    private int ordem;

    @Column(name = "aerovia_id", nullable = false)
    private String aeroviaId;

    @Column(name = "altitude_pes")
    private int altitudePes;

    @Column(name = "horario_entrada")
    private LocalDateTime horarioEntrada;

    @Column(name = "pouso_vaga_id")
    private Long pousoVagaId;

    @Column(name = "pouso_aeroporto_codigo")
    private String pousoAeroportoCodigo;

    @Column(name = "pouso_vaga_numero")
    private Integer pousoVagaNumero;

    @Column(name = "pouso_permanencia_min")
    private Integer pousoPermanenciaMin;

    protected TrechoEntity() {
    }

    public TrechoEntity(PlanoVooEntity plano, int ordem, String aeroviaId, int altitudePes,
                        LocalDateTime horarioEntrada, Long pousoVagaId, String pousoAeroportoCodigo,
                        Integer pousoVagaNumero, Integer pousoPermanenciaMin) {
        this.plano = plano;
        this.ordem = ordem;
        this.aeroviaId = aeroviaId;
        this.altitudePes = altitudePes;
        this.horarioEntrada = horarioEntrada;
        this.pousoVagaId = pousoVagaId;
        this.pousoAeroportoCodigo = pousoAeroportoCodigo;
        this.pousoVagaNumero = pousoVagaNumero;
        this.pousoPermanenciaMin = pousoPermanenciaMin;
    }

    public int getOrdem() { return ordem; }
    public String getAeroviaId() { return aeroviaId; }
    public int getAltitudePes() { return altitudePes; }
    public LocalDateTime getHorarioEntrada() { return horarioEntrada; }
    public Long getPousoVagaId() { return pousoVagaId; }
    public String getPousoAeroportoCodigo() { return pousoAeroportoCodigo; }
    public Integer getPousoVagaNumero() { return pousoVagaNumero; }
    public Integer getPousoPermanenciaMin() { return pousoPermanenciaMin; }
}
