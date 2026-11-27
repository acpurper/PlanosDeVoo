package br.pucrs.projarc.registroaprovacoes.infrastructure.persistence.entities;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "registro_aprovacao")
public class RegistroAprovacaoEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "evento_id", nullable = false, unique = true)
    private UUID eventoId;

    @Column(name = "versao_contrato", nullable = false)
    private String versaoContrato;

    @Column(name = "plano_id", nullable = false, unique = true)
    private Long planoId;

    @Column(name = "aprovado_em", nullable = false)
    private LocalDateTime aprovadoEm;

    @Column(name = "registrado_em", nullable = false)
    private LocalDateTime registradoEm;

    @Column(name = "criador", nullable = false)
    private String criador;

    @Column(name = "piloto_id", nullable = false)
    private Long pilotoId;

    @Column(name = "piloto_nome", nullable = false)
    private String pilotoNome;

    @Column(name = "aeronave_prefixo", nullable = false)
    private String aeronavePrefixo;

    @Column(name = "aeronave_categoria", nullable = false)
    private String aeronaveCategoria;

    @Column(name = "aeronave_velocidade_kmh", nullable = false, columnDefinition = "numeric(10,2)")
    private double aeronaveVelocidadeKmh;

    @Column(name = "aeronave_autonomia_km", nullable = false, columnDefinition = "numeric(10,2)")
    private double aeronaveAutonomiaKm;

    @Column(name = "aeronave_autonomia_segura_km", nullable = false, columnDefinition = "numeric(10,2)")
    private double aeronaveAutonomiaSeguraKm;

    @Column(name = "aeronave_empresa_manutencao")
    private String aeronaveEmpresaManutencao;

    @Column(name = "aeronave_companhia_aerea")
    private String aeronaveCompanhiaAerea;

    @Column(name = "aeronave_cap_passageiros")
    private Integer aeronaveCapPassageiros;

    @Column(name = "aeronave_cap_toneladas", columnDefinition = "numeric(10,2)")
    private Double aeronaveCapToneladas;

    @Column(name = "origem_codigo", nullable = false)
    private String origemCodigo;

    @Column(name = "origem_nome", nullable = false)
    private String origemNome;

    @Column(name = "destino_codigo", nullable = false)
    private String destinoCodigo;

    @Column(name = "destino_nome", nullable = false)
    private String destinoNome;

    @Column(name = "data_hora_partida", nullable = false)
    private LocalDateTime dataHoraPartida;

    @Column(name = "chegada_prevista")
    private LocalDateTime chegadaPrevista;

    @OneToMany(mappedBy = "registro", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @OrderBy("ordem")
    private List<RegistroAprovacaoTrechoEntity> trechos = new ArrayList<>();

    protected RegistroAprovacaoEntity() {
    }

    public RegistroAprovacaoEntity(UUID eventoId, String versaoContrato, Long planoId, LocalDateTime aprovadoEm,
                                   LocalDateTime registradoEm, String criador, Long pilotoId, String pilotoNome,
                                   String aeronavePrefixo, String aeronaveCategoria, double aeronaveVelocidadeKmh,
                                   double aeronaveAutonomiaKm, double aeronaveAutonomiaSeguraKm,
                                   String aeronaveEmpresaManutencao, String aeronaveCompanhiaAerea,
                                   Integer aeronaveCapPassageiros, Double aeronaveCapToneladas,
                                   String origemCodigo, String origemNome, String destinoCodigo, String destinoNome,
                                   LocalDateTime dataHoraPartida, LocalDateTime chegadaPrevista) {
        this.eventoId = eventoId;
        this.versaoContrato = versaoContrato;
        this.planoId = planoId;
        this.aprovadoEm = aprovadoEm;
        this.registradoEm = registradoEm;
        this.criador = criador;
        this.pilotoId = pilotoId;
        this.pilotoNome = pilotoNome;
        this.aeronavePrefixo = aeronavePrefixo;
        this.aeronaveCategoria = aeronaveCategoria;
        this.aeronaveVelocidadeKmh = aeronaveVelocidadeKmh;
        this.aeronaveAutonomiaKm = aeronaveAutonomiaKm;
        this.aeronaveAutonomiaSeguraKm = aeronaveAutonomiaSeguraKm;
        this.aeronaveEmpresaManutencao = aeronaveEmpresaManutencao;
        this.aeronaveCompanhiaAerea = aeronaveCompanhiaAerea;
        this.aeronaveCapPassageiros = aeronaveCapPassageiros;
        this.aeronaveCapToneladas = aeronaveCapToneladas;
        this.origemCodigo = origemCodigo;
        this.origemNome = origemNome;
        this.destinoCodigo = destinoCodigo;
        this.destinoNome = destinoNome;
        this.dataHoraPartida = dataHoraPartida;
        this.chegadaPrevista = chegadaPrevista;
    }

    public Long getId() { return id; }
    public UUID getEventoId() { return eventoId; }
    public String getVersaoContrato() { return versaoContrato; }
    public Long getPlanoId() { return planoId; }
    public LocalDateTime getAprovadoEm() { return aprovadoEm; }
    public LocalDateTime getRegistradoEm() { return registradoEm; }
    public String getCriador() { return criador; }
    public Long getPilotoId() { return pilotoId; }
    public String getPilotoNome() { return pilotoNome; }
    public String getAeronavePrefixo() { return aeronavePrefixo; }
    public String getAeronaveCategoria() { return aeronaveCategoria; }
    public double getAeronaveVelocidadeKmh() { return aeronaveVelocidadeKmh; }
    public double getAeronaveAutonomiaKm() { return aeronaveAutonomiaKm; }
    public double getAeronaveAutonomiaSeguraKm() { return aeronaveAutonomiaSeguraKm; }
    public String getAeronaveEmpresaManutencao() { return aeronaveEmpresaManutencao; }
    public String getAeronaveCompanhiaAerea() { return aeronaveCompanhiaAerea; }
    public Integer getAeronaveCapPassageiros() { return aeronaveCapPassageiros; }
    public Double getAeronaveCapToneladas() { return aeronaveCapToneladas; }
    public String getOrigemCodigo() { return origemCodigo; }
    public String getOrigemNome() { return origemNome; }
    public String getDestinoCodigo() { return destinoCodigo; }
    public String getDestinoNome() { return destinoNome; }
    public LocalDateTime getDataHoraPartida() { return dataHoraPartida; }
    public LocalDateTime getChegadaPrevista() { return chegadaPrevista; }
    public List<RegistroAprovacaoTrechoEntity> getTrechos() { return trechos; }
}
