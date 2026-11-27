package br.pucrs.projarc.cadastromalha.domain.model;

import br.pucrs.projarc.cadastromalha.domain.exception.RegraDeNegocioException;

import java.util.Objects;

public final class Aerovia {

    private final String id;
    private final Aeroporto origem;
    private final Aeroporto destino;
    private final double distanciaKm;

    public Aerovia(String id, Aeroporto origem, Aeroporto destino, double distanciaKm) {
        if (id == null || id.isBlank()) {
            throw new RegraDeNegocioException("AEROVIA_INVALIDA", "O identificador da aerovia é obrigatório.");
        }
        this.id = id.trim();
        this.origem = Objects.requireNonNull(origem);
        this.destino = Objects.requireNonNull(destino);
        if (origem.equals(destino)) {
            throw new RegraDeNegocioException("ORIGEM_IGUAL_DESTINO",
                    "Aerovia " + this.id + " com origem igual ao destino (" + origem.getCodigo() + ").");
        }
        if (distanciaKm <= 0) {
            throw new RegraDeNegocioException("DISTANCIA_INVALIDA",
                    "Aerovia " + this.id + " deve ter distância positiva.");
        }
        this.distanciaKm = distanciaKm;
    }

    public String getId() { return id; }
    public Aeroporto getOrigem() { return origem; }
    public Aeroporto getDestino() { return destino; }
    public double getDistanciaKm() { return distanciaKm; }
}

