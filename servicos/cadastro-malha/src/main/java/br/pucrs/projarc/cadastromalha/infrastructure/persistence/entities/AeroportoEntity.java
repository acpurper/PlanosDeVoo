package br.pucrs.projarc.cadastromalha.infrastructure.persistence.entities;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "aeroporto")
public class AeroportoEntity {

    @Id
    private String codigo;

    private String nome;

    @OneToMany(mappedBy = "aeroporto", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    @OrderBy("numero")
    private List<VagaEntity> vagas = new ArrayList<>();

    protected AeroportoEntity() {
    }

    public AeroportoEntity(String codigo, String nome) {
        this.codigo = codigo;
        this.nome = nome;
    }

    public String getCodigo() { return codigo; }
    public String getNome() { return nome; }
    public List<VagaEntity> getVagas() { return vagas; }
}

