package br.pucrs.projarc.cadastromalha.infrastructure.persistence.entities;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "vaga")
public class VagaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "aeroporto_codigo")
    private AeroportoEntity aeroporto;

    private int numero;

    protected VagaEntity() {
    }

    public VagaEntity(AeroportoEntity aeroporto, int numero) {
        this.aeroporto = aeroporto;
        this.numero = numero;
    }

    public Long getId() { return id; }
    public String getAeroportoCodigo() { return aeroporto.getCodigo(); }
    public int getNumero() { return numero; }
}

