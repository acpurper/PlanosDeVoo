package br.pucrs.projarc.registroaprovacoes.infrastructure.persistence.entities;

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
@Table(name = "registro_aprovacao_trecho")
public class RegistroAprovacaoTrechoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "registro_id")
    private RegistroAprovacaoEntity registro;

    private int ordem;

    @Column(name = "aerovia_id", nullable = false)
    private String aeroviaId;

    @Column(name = "origem_codigo", nullable = false)
    private String origemCodigo;

    @Column(name = "destino_codigo", nullable = false)
    private String destinoCodigo;

    @Column(name = "distancia_km", nullable = false, columnDefinition = "numeric(10,2)")
    private double distanciaKm;

    @Column(name = "altitude_pes", nullable = false)
    private int altitudePes;

    @Column(name = "horario_entrada", nullable = false)
    private LocalDateTime horarioEntrada;

    @Column(name = "duracao_min", nullable = false)
    private long duracaoMin;

    @Column(name = "horario_chegada", nullable = false)
    private LocalDateTime horarioChegada;

    @Column(name = "passagem", nullable = false)
    private String passagem;

    @Column(name = "pouso_aeroporto_codigo")
    private String pousoAeroportoCodigo;

    @Column(name = "pouso_vaga_numero")
    private Integer pousoVagaNumero;

    @Column(name = "pouso_permanencia_min")
    private Integer pousoPermanenciaMin;

    @Column(name = "pouso_fim_permanencia")
    private LocalDateTime pousoFimPermanencia;

    protected RegistroAprovacaoTrechoEntity() {
    }

    public RegistroAprovacaoTrechoEntity(RegistroAprovacaoEntity registro, int ordem, String aeroviaId,
                                         String origemCodigo, String destinoCodigo, double distanciaKm,
                                         int altitudePes, LocalDateTime horarioEntrada, long duracaoMin,
                                         LocalDateTime horarioChegada, String passagem, String pousoAeroportoCodigo,
                                         Integer pousoVagaNumero, Integer pousoPermanenciaMin,
                                         LocalDateTime pousoFimPermanencia) {
        this.registro = registro;
        this.ordem = ordem;
        this.aeroviaId = aeroviaId;
        this.origemCodigo = origemCodigo;
        this.destinoCodigo = destinoCodigo;
        this.distanciaKm = distanciaKm;
        this.altitudePes = altitudePes;
        this.horarioEntrada = horarioEntrada;
        this.duracaoMin = duracaoMin;
        this.horarioChegada = horarioChegada;
        this.passagem = passagem;
        this.pousoAeroportoCodigo = pousoAeroportoCodigo;
        this.pousoVagaNumero = pousoVagaNumero;
        this.pousoPermanenciaMin = pousoPermanenciaMin;
        this.pousoFimPermanencia = pousoFimPermanencia;
    }

    public int getOrdem() { return ordem; }
    public String getAeroviaId() { return aeroviaId; }
    public String getOrigemCodigo() { return origemCodigo; }
    public String getDestinoCodigo() { return destinoCodigo; }
    public double getDistanciaKm() { return distanciaKm; }
    public int getAltitudePes() { return altitudePes; }
    public LocalDateTime getHorarioEntrada() { return horarioEntrada; }
    public long getDuracaoMin() { return duracaoMin; }
    public LocalDateTime getHorarioChegada() { return horarioChegada; }
    public String getPassagem() { return passagem; }
    public String getPousoAeroportoCodigo() { return pousoAeroportoCodigo; }
    public Integer getPousoVagaNumero() { return pousoVagaNumero; }
    public Integer getPousoPermanenciaMin() { return pousoPermanenciaMin; }
    public LocalDateTime getPousoFimPermanencia() { return pousoFimPermanencia; }
}
