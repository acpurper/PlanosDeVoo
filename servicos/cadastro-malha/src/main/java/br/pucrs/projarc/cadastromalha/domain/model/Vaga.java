package br.pucrs.projarc.cadastromalha.domain.model;

import br.pucrs.projarc.cadastromalha.domain.exception.RegraDeNegocioException;

import java.util.Objects;

public final class Vaga {

    private final Long id;
    private final String aeroportoCodigo;
    private final int numero;

    public Vaga(Long id, String aeroportoCodigo, int numero) {
        this.id = id;
        this.aeroportoCodigo = Objects.requireNonNull(aeroportoCodigo);
        if (numero <= 0) {
            throw new RegraDeNegocioException("VAGA_INVALIDA", "O número da vaga deve ser positivo.");
        }
        this.numero = numero;
    }

    public Long getId() { return id; }
    public String getAeroportoCodigo() { return aeroportoCodigo; }
    public int getNumero() { return numero; }
}

