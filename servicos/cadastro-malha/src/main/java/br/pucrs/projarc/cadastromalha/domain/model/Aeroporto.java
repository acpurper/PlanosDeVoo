package br.pucrs.projarc.cadastromalha.domain.model;

import br.pucrs.projarc.cadastromalha.domain.exception.RegraDeNegocioException;

import java.util.List;
import java.util.Objects;
import java.util.stream.IntStream;

public final class Aeroporto {

    private final String codigo;
    private final String nome;
    private final List<Vaga> vagas;

    public Aeroporto(String codigo, String nome, List<Vaga> vagas) {
        if (codigo == null || codigo.isBlank()) {
            throw new RegraDeNegocioException("AEROPORTO_INVALIDO", "O código do aeroporto é obrigatório.");
        }
        if (nome == null || nome.isBlank()) {
            throw new RegraDeNegocioException("AEROPORTO_INVALIDO", "O nome do aeroporto é obrigatório.");
        }
        if (vagas == null || vagas.isEmpty()) {
            throw new RegraDeNegocioException("AEROPORTO_INVALIDO", "O aeroporto deve possuir pelo menos uma vaga.");
        }
        this.codigo = codigo.trim().toUpperCase();
        this.nome = nome.trim();
        this.vagas = List.copyOf(vagas);
    }

    public static Aeroporto novo(String codigo, String nome, int quantidadeVagas) {
        if (quantidadeVagas <= 0) {
            throw new RegraDeNegocioException("AEROPORTO_INVALIDO", "A quantidade de vagas deve ser positiva.");
        }
        String normalizado = Objects.requireNonNull(codigo).trim().toUpperCase();
        List<Vaga> vagas = IntStream.rangeClosed(1, quantidadeVagas)
                .mapToObj(n -> new Vaga(null, normalizado, n))
                .toList();
        return new Aeroporto(normalizado, nome, vagas);
    }

    public String getCodigo() { return codigo; }
    public String getNome() { return nome; }
    public List<Vaga> getVagas() { return vagas; }

    @Override
    public boolean equals(Object o) {
        return o instanceof Aeroporto a && a.codigo.equals(codigo);
    }

    @Override
    public int hashCode() {
        return codigo.hashCode();
    }
}

