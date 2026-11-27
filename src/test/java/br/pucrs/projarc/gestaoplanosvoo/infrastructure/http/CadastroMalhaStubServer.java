package br.pucrs.projarc.gestaoplanosvoo.infrastructure.http;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.IntStream;

public final class CadastroMalhaStubServer implements AutoCloseable {

    private final HttpServer server;
    private final ObjectMapper json = new ObjectMapper();
    private final Map<String, Map<String, Object>> aeroportos = new LinkedHashMap<>();
    private final Map<String, Map<String, Object>> aerovias = new LinkedHashMap<>();
    private volatile boolean forcarErro503;
    private volatile long atrasoMs;

    public CadastroMalhaStubServer() {
        popularCargaInicial();
        try {
            this.server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
        server.createContext("/aeroportos", this::tratarAeroportos);
        server.createContext("/aerovias", this::tratarAerovias);
        server.start();
    }

    public String baseUrl() {
        return "http://127.0.0.1:" + server.getAddress().getPort();
    }

    public void setForcarErro503(boolean forcarErro503) {
        this.forcarErro503 = forcarErro503;
    }

    public void setAtrasoMs(long atrasoMs) {
        this.atrasoMs = atrasoMs;
    }

    public void cadastrarAeroporto(String codigo, String nome, int qtdVagas) {
        List<Map<String, Object>> vagas = IntStream.rangeClosed(1, qtdVagas)
                .mapToObj(n -> Map.<String, Object>of("id", (long) n, "aeroportoCodigo", codigo, "numero", n))
                .toList();
        aeroportos.put(codigo, Map.of("codigo", codigo, "nome", nome, "totalVagas", qtdVagas, "vagas", vagas));
    }

    public void cadastrarAerovia(String id, String origem, String destino, double distanciaKm) {
        aerovias.put(id, Map.of("id", id, "origem", origem, "destino", destino, "distanciaKm", distanciaKm));
    }

    private void popularCargaInicial() {
        cadastrarAeroporto("CWB", "Aeroporto Internacional Afonso Pena — Curitiba", 26);
        cadastrarAeroporto("FLN", "Aeroporto Internacional de Florianópolis/Hercílio Luz", 16);
        cadastrarAeroporto("GRU", "Aeroporto Internacional de São Paulo/Guarulhos", 115);
        cadastrarAeroporto("POA", "Aeroporto Internacional Salgado Filho — Porto Alegre", 41);

        cadastrarAerovia("R1", "POA", "FLN", 363);
        cadastrarAerovia("R2", "POA", "GRU", 865);
        cadastrarAerovia("R3", "GRU", "POA", 865);
        cadastrarAerovia("R4", "FLN", "CWB", 245);
        cadastrarAerovia("R5", "CWB", "FLN", 245);
        cadastrarAerovia("R6", "CWB", "GRU", 360);
        cadastrarAerovia("R7", "GRU", "CWB", 360);
        cadastrarAerovia("R8", "FLN", "POA", 363);
    }

    private void tratarAeroportos(HttpExchange ex) throws IOException {
        if (interromperSeSimulado(ex)) {
            return;
        }
        String path = ex.getRequestURI().getPath();
        if ("/aeroportos".equals(path)) {
            responderJson(ex, 200, new ArrayList<>(aeroportos.values()));
            return;
        }
        String codigo = path.substring("/aeroportos/".length());
        Map<String, Object> encontrado = aeroportos.get(codigo);
        if (encontrado == null) {
            responderJson(ex, 404, Map.of("codigo", "NAO_ENCONTRADO"));
        } else {
            responderJson(ex, 200, encontrado);
        }
    }

    private void tratarAerovias(HttpExchange ex) throws IOException {
        if (interromperSeSimulado(ex)) {
            return;
        }
        String path = ex.getRequestURI().getPath();
        if ("/aerovias".equals(path)) {
            responderJson(ex, 200, new ArrayList<>(aerovias.values()));
            return;
        }
        String id = path.substring("/aerovias/".length());
        Map<String, Object> encontrada = aerovias.get(id);
        if (encontrada == null) {
            responderJson(ex, 404, Map.of("codigo", "NAO_ENCONTRADO"));
        } else {
            responderJson(ex, 200, encontrada);
        }
    }

    private boolean interromperSeSimulado(HttpExchange ex) throws IOException {
        if (atrasoMs > 0) {
            try {
                Thread.sleep(atrasoMs);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        if (forcarErro503) {
            responderJson(ex, 503, Map.of("codigo", "SERVICO_INDISPONIVEL"));
            return true;
        }
        return false;
    }

    private void responderJson(HttpExchange ex, int status, Object body) throws IOException {
        byte[] bytes = json.writeValueAsString(body).getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        ex.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(bytes);
        }
    }

    @Override
    public void close() {
        server.stop(0);
    }
}

