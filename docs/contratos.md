# Contratos de Integração — HTTP e Mensageria (RabbitMQ)

Todas as APIs HTTP expostas pelo gateway (`http://localhost:8080`) e diretamente pelos serviços usam JSON
em UTF-8 e adotam o formato de erro **RFC 7807 (`ProblemDetail`)** com o campo estável `codigo`.

---

## 1. Rotas do API Gateway (`:8080`)

| Prefixo externo | Serviço de destino (Eureka) | Filtro | Tratamento de indisponibilidade |
|---|---|---|---|
| `/api/gestao/**` | `lb://gestaoplanosvoo` (`:8081`) | `StripPrefix=2` + `CircuitBreaker` | `503` / `504` `SERVICO_INDISPONIVEL` |
| `/api/cadastro/**` | `lb://cadastromalha` (`:8082`) | `StripPrefix=2` + `CircuitBreaker` | `503` / `504` `SERVICO_INDISPONIVEL` |
| `/api/registro/**` | `lb://registroaprovacoes` (`:8083`) | `StripPrefix=2` + `CircuitBreaker` | `503` / `504` `SERVICO_INDISPONIVEL` |

---

## 2. Contrato HTTP — Microsserviço `cadastro-malha` (`:8082` / `/api/cadastro`)

### 2.1 Cadastrar aeroporto — `POST /aeroportos`

**Entrada (`201 Created`):**
```json
{
  "codigo": "GIG",
  "nome": "Aeroporto Internacional do Rio de Janeiro/Galeão",
  "quantidadeVagas": 30
}
```

**Resposta (`201 Created`):**
```json
{
  "codigo": "GIG",
  "nome": "Aeroporto Internacional do Rio de Janeiro/Galeão",
  "totalVagas": 30,
  "vagas": [
    { "id": 199, "aeroportoCodigo": "GIG", "numero": 1 }
  ]
}
```

**Erros:**
- `400 REQUISICAO_INVALIDA` — campos obrigatórios ausentes ou `quantidadeVagas <= 0`.
- `409 RECURSO_DUPLICADO` — código de aeroporto já existente (não sobrescreve).

### 2.2 Consultar aeroportos e vagas
- `GET /aeroportos` → `200 OK` (`List<AeroportoResponse>`)
- `GET /aeroportos/{codigo}` → `200 OK` (`AeroportoResponse`) ou `404 NAO_ENCONTRADO`
- `GET /aeroportos/{codigo}/vagas` → `200 OK` (`List<VagaResponse>`) ou `404 NAO_ENCONTRADO`

### 2.3 Cadastrar aerovia (imutável) — `POST /aerovias`

**Entrada (`201 Created`):**
```json
{
  "id": "R9",
  "origem": "GRU",
  "destino": "GIG",
  "distanciaKm": 358.0
}
```

**Erros:**
- `400 REQUISICAO_INVALIDA` — campos ausentes ou distância não positiva.
- `404 NAO_ENCONTRADO` — aeroporto de `origem` ou `destino` não cadastrado no serviço.
- `409 RECURSO_DUPLICADO` — `id` de aerovia já existente (aerovias são imutáveis e nunca substituídas).
- `422 ORIGEM_IGUAL_DESTINO` — `origem` igual a `destino`.

### 2.4 Consultar aerovias
- `GET /aerovias?origem=POA&destino=GRU` → `200 OK` (ambos os parâmetros são opcionais)
- `GET /aerovias/{id}` → `200 OK` (`{ "id": "R2", "origem": "POA", "destino": "GRU", "distanciaKm": 865.0 }`) ou `404 NAO_ENCONTRADO`

### 2.5 Limites de espera e falhas na integração `gestaoplanosvoo → cadastromalha`
- `connect-timeout`: `2000 ms` (`CADASTRO_CONNECT_TIMEOUT_MS`)
- `read-timeout`: `3000 ms` (`CADASTRO_READ_TIMEOUT_MS`)
- `404` do `cadastro-malha` → traduzido para `404 NAO_ENCONTRADO` na gestão.
- Timeout, conexão recusada, `5xx` ou ausência de instância no Eureka → traduzido para `503 SERVICO_INDISPONIVEL`, **impedindo criação, edição, validação ou aprovação com dados incompletos**.

---

## 3. Contrato Assíncrono (RabbitMQ) — Evento de Plano Aprovado

### 3.1 Topologia declarada em código (durável e reproduzível)

| Elemento | Nome | Características |
|---|---|---|
| Exchange principal | `planos.aprovacoes.exchange` | `direct`, `durable=true` |
| Routing key | `plano.aprovado` | — |
| Fila do consumidor | `planos.aprovacoes.registro.queue` | `durable=true`, `x-dead-letter-exchange=planos.aprovacoes.dlx` |
| Dead-Letter Exchange | `planos.aprovacoes.dlx` | `direct`, `durable=true` |
| Dead-Letter Queue | `planos.aprovacoes.registro.dlq` | `durable=true`, routing key `plano.aprovado.dlq` |

Propriedades AMQP da mensagem:
- `deliveryMode`: `PERSISTENT` (`2`)
- `contentType`: `application/json`
- `messageId`: `<eventoId>` (UUID determinístico derivado de `planoId`)
- Headers: `versaoContrato: "1.0"`, `planoId: <Long>`

### 3.2 Payload JSON (`versaoContrato = "1.0"`)

```json
{
  "eventoId": "9f6e1a70-6a98-3f9b-9b7a-832d5f1d4c21",
  "versaoContrato": "1.0",
  "planoId": 1,
  "aprovadoEm": "2026-11-20T10:00:00",
  "criador": "despachante.sul",
  "piloto": {
    "id": 1,
    "nome": "Carlos Andrade"
  },
  "aeronave": {
    "prefixo": "PR-AZA",
    "categoria": "PASSAGEIROS",
    "velocidadeCruzeiroKmh": 850.0,
    "autonomiaKm": 5000.0,
    "autonomiaSeguraKm": 4250.0,
    "empresaManutencao": null,
    "companhiaAerea": "Aerosul Linhas Aéreas",
    "capacidadePassageiros": 186,
    "capacidadeToneladas": null
  },
  "origemCodigo": "POA",
  "origemNome": "Aeroporto Internacional Salgado Filho — Porto Alegre",
  "destinoCodigo": "GRU",
  "destinoNome": "Aeroporto Internacional de São Paulo/Guarulhos",
  "dataHoraPartida": "2026-12-01T08:10:00",
  "chegadaPrevista": "2026-12-01T09:12:00",
  "trechos": [
    {
      "ordem": 1,
      "aeroviaId": "R2",
      "origemCodigo": "POA",
      "destinoCodigo": "GRU",
      "distanciaKm": 865.0,
      "altitudePes": 30000,
      "horarioEntrada": "2026-12-01T08:10:00",
      "duracaoMin": 62,
      "horarioChegada": "2026-12-01T09:12:00",
      "passagem": "POUSO",
      "pouso": {
        "aeroportoCodigo": "GRU",
        "vagaNumero": 1,
        "permanenciaMin": 60,
        "fimPermanencia": "2026-12-01T10:12:00"
      }
    }
  ]
}
```

Credenciais e senhas nunca fazem parte do contrato. O payload carrega um snapshot completo e autossuficiente
para que o `registro-aprovacoes` não dependa de chamadas HTTP posteriores.

---

## 4. Contrato HTTP — Microsserviço `registro-aprovacoes` (`:8083` / `/api/registro`)

- `GET /aprovacoes` → `200 OK` (`List<RegistroAprovacaoResponse>`, ordenada por `planoId`).
- `GET /aprovacoes/{planoId}` → `200 OK` (`RegistroAprovacaoResponse` com os dados históricos do momento da aprovação) ou `404 NAO_ENCONTRADO`.
- Endpoint de diagnóstico no produtor (`gestaoplanosvoo`): `GET /planos/outbox` → lista os eventos do outbox (`PENDENTE`, `PUBLICADO`, `FALHA_ENVIO`, `tentativas`, `ultimoErro`).
