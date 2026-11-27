# Sistema de Gestão de Planos de Voo — Parte 2 (Microsserviços)

Evolução para microsserviços do **Sistema de Gestão de Planos de Voo** (PUCRS — Projeto e Arquitetura de
Software). Grupo: Ana Clara Purper, Bianca Piassini, Maria Melloni e Tarciso Mota.

> **Data de referência dos dados iniciais: `2026-12-01`**
> (se a data já tiver passado no relógio local, suba a gestão com `APP_RELOGIO_FIXO=2026-11-20T10:00`)

---

## Visão geral da arquitetura

O sistema é composto por **três aplicações de negócio independentes** (cada uma com banco PostgreSQL próprio
e arquitetura interna *Clean Architecture / Ports and Adapters*) e **três componentes de infraestrutura**:

| Componente | Diretório | Porta | Banco / Estado | Papel |
|---|---|---|---|---|
| **API Gateway** | `infra/api-gateway` | `8080` | Sem estado | Ponto único de entrada externo (`/api/gestao/**`, `/api/cadastro/**`, `/api/registro/**`), `StripPrefix=2` e `CircuitBreaker` |
| **Eureka Server** | `infra/eureka-server` | `8761` | Catálogo em memória | Registro e descoberta das instâncias (não transporta tráfego de negócio) |
| **Gestão de Planos** | raiz (`pom.xml`) | `8081` | PostgreSQL `planosvoo` | Pilotos, aeronaves, planos, validação, reservas atômicas e publicação via **Outbox Transacional** |
| **Cadastro da Malha** | `servicos/cadastro-malha` | `8082` | PostgreSQL `cadastromalha` | Cadastro mestre e consulta de aeroportos, vagas e aerovias imutáveis (HTTP síncrono) |
| **Registro de Aprovações** | `servicos/registro-aprovacoes` | `8083` | PostgreSQL `registroaprovacoes` | Consumidor RabbitMQ idempotente (`Manual ACK`) e consulta REST histórica de aprovações |
| **PostgreSQL 16** | `docker-compose.yml` | `5432` | Volume `pgdata` | Três bases isoladas por usuário (`infra/postgres/init-databases.sql`) |
| **RabbitMQ 3.13** | `docker-compose.yml` | `5672` / `15672` | Volume `rabbitmqdata` | Exchange durável `planos.aprovacoes.exchange`, fila durável e DLQ |

As quatro etapas obrigatórias estão identificadas por tags Git (`etapa-1`, `etapa-2`, `etapa-3` e `etapa-4`).

---

## Pré-requisitos

- **JDK 21** ou mais novo (`java -version`)
- **Docker** com Docker Compose (`docker compose version`)
- Maven Wrapper incluso (`./mvnw`)

---

## Como preparar e executar o ambiente

```bash
# 1. Subir PostgreSQL (3 bases isoladas) e RabbitMQ (AMQP :5672, painel http://localhost:15672 user/pass: planosvoo)
docker compose up -d

# 2. Subir o Eureka Server (painel http://localhost:8761)
./mvnw -f infra/eureka-server/pom.xml spring-boot:run

# 3. Subir o Microsserviço de Cadastro da Malha (:8082) — popula POA, FLN, CWB, GRU e R1..R8 na 1ª execução
./mvnw -f servicos/cadastro-malha/pom.xml spring-boot:run

# 4. Subir o Microsserviço de Registro de Aprovações (:8083) — declara fila durável + DLQ
./mvnw -f servicos/registro-aprovacoes/pom.xml spring-boot:run

# 5. Subir o Backend de Gestão de Planos (:8081) — cria planos iniciais consultando o cadastro via HTTP
APP_RELOGIO_FIXO=2026-11-20T10:00 ./mvnw spring-boot:run

# 6. Subir o API Gateway (:8080) — ponto único de entrada do cliente externo
./mvnw -f infra/api-gateway/pom.xml spring-boot:run
```

Para recriar o ambiente do zero (limpando volumes de bancos e filas):

```bash
docker compose down -v && docker compose up -d
```

---

## Executando os testes automatizados

```bash
# Testes de unidade e integração leve (sem exigir Docker aberto)
./mvnw test
./mvnw -f servicos/cadastro-malha/pom.xml test
./mvnw -f servicos/registro-aprovacoes/pom.xml test
./mvnw -f infra/api-gateway/pom.xml test
./mvnw -f infra/eureka-server/pom.xml test

# Testes de integração completos da gestão com Testcontainers PostgreSQL 16 (requer Docker rodando)
./mvnw verify
```

---

## Roteiro de demonstração (critérios da Seção 7)

O arquivo [`docs/demo.http`](docs/demo.http) cobre todos os fluxos pelo **API Gateway (`http://localhost:8080`)**:

1. **Acesso pelo Gateway e descoberta no Eureka:** `GET http://localhost:8761/eureka/apps` e `GET :8080/api/gestao/planos/1`.
2. **Cadastro e consulta independente da malha:** `POST :8080/api/cadastro/aeroportos` (`GIG`), `POST :8080/api/cadastro/aerovias` (`R9`), `GET :8080/api/cadastro/aeroportos/POA/vagas` e filtro `?origem=POA&destino=GRU`.
3. **Validação/aprovação usando dados HTTP + comportamento em falha:** pare o `cadastro-malha` e tente validar/aprovar um plano → a gestão responde `503 SERVICO_INDISPONIVEL` (distinto de `404 NAO_ENCONTRADO`) e não aprova nada.
4. **Aprovação e registro assíncrono via RabbitMQ:** aprove um plano e consulte `GET :8080/api/registro/aprovacoes/{id}`. Validações (`UC06`) e aprovações recusadas (`422`/`409`) não geram registro.
5. **Consumidor parado (consistência eventual):** pare o `registro-aprovacoes`, aprove um novo plano (sucesso `200 OK`, mensagem retida na fila durável), suba o `registro-aprovacoes` novamente e consulte `GET :8080/api/registro/aprovacoes/{id}`.
6. **Recuperação após queda do RabbitMQ (Outbox Transacional):** execute `docker compose stop rabbitmq`, aprove um plano (`200 OK`), veja `status: "FALHA_ENVIO"` em `GET :8080/api/gestao/planos/outbox`, execute `docker compose start rabbitmq` e observe a transição automática para `PUBLICADO` após o `ACK` do broker.
7. **Idempotência e cancelamento futuro:** reentregas do mesmo evento não duplicam linhas (`UNIQUE (evento_id)` e `UNIQUE (plano_id)`); cancelar o plano libera as reservas na gestão (`UC11`) e preserva o registro histórico em `registro-aprovacoes`.

---

## Documentação da entrega

| Documento | Conteúdo |
|---|---|
| [`docs/arquitetura.pdf`](docs/arquitetura.pdf) | Documento formal de arquitetura em PDF (fonte: [`docs/arquitetura.html`](docs/arquitetura.html)) com modelo de domínio distribuído, C4 Níveis 1 a 3, contratos, persistência e decisões |
| [`docs/contratos.md`](docs/contratos.md) | Rotas do Gateway, contratos REST (`cadastro-malha`, `registro-aprovacoes`, `gestaoplanosvoo`), timeouts e contrato JSON/AMQP do RabbitMQ |
| [`docs/c4.md`](docs/c4.md) e [`docs/c4/`](docs/c4/) | Diagramas C4 (Contexto, Contêineres com Eureka/Gateway/RabbitMQ/3 bancos, Componentes e sequência de aprovação + Outbox) |
| [`docs/dominio.puml`](docs/dominio.puml) | Modelo de domínio atualizado separado nos três contextos delimitados |
| [`docs/decisoes.md`](docs/decisoes.md) | Decisões da Parte 1 (I1–I23) e da Parte 2 (M0–M3: portas, desacoplamento, Gateway/Eureka, separação de bancos, Outbox, Publisher Confirms, Manual ACK e idempotência) |
| [`docs/demo.http`](docs/demo.http) | Roteiro executável completo para a apresentação |
