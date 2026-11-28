# ClickBus Smart Journey

Challenge 2026 · ClickBus · FIAP 3ESOA · Grupo XFive

**Vídeo pitch:** https://youtu.be/GtF98oCykJg

A ClickBus já simplificou a compra da passagem, mas a jornada não termina na compra. Dentro do terminal começa uma segunda jornada, com filas, plataforma difícil de achar e mudanças de última hora. O Smart Journey conecta o app ao terminal rodoviário e calcula, para cada passageiro, o **Boarding Risk**: a chance de perder o embarque, a partir de onde ele está, quanto tempo falta e como está o fluxo do terminal. Se existe risco, o app mostra a rota mais rápida até a plataforma e a operação do terminal recebe a recomendação do que fazer antes que o problema aconteça.

| Passo | O que acontece |
|---|---|
| **Chegou** | A catraca do terminal lê o QR Code da passagem |
| **Entende** | A API cruza viagem, localização e lotação das plataformas |
| **Prevê** | Calcula o Boarding Risk e explica o porquê do número |
| **Orienta** | Rota em passos até a plataforma; a operação recebe recomendações e manda avisos |
| **Confirma** | O leitor da plataforma confirma o embarque |

O terminal piloto é o **Terminal Rodoviário Tietê**, em São Paulo. Escopo, regras do risco e modelo de negócio: [docs/ESCOPO.md](docs/ESCOPO.md)

## Telas

<p>
<img src="docs/evidencias/02_viagem_risco.png" width="200" alt="Viagem e Boarding Risk">
<img src="docs/evidencias/03_rota_em_passos.png" width="200" alt="Rota em passos até a plataforma">
<img src="docs/evidencias/06_operacao_ao_vivo.png" width="200" alt="Painel da operação">
<img src="docs/evidencias/07_recomendacoes.png" width="200" alt="Recomendações para a operação">
</p>

## Estrutura

```
ChallengeClickBus/
├── database/   # Script de criação, carga inicial e consultas (SQL)
├── backend/    # API REST em Java (Jersey + Grizzly + JDBC) e testes JUnit
├── mobile/     # App Android (Kotlin + Jetpack Compose + Retrofit)
└── docs/       # Escopo, roteiro do pitch, coleção do Postman e evidências
```

```
[App Android] <--HTTP--> [API Java + H2] <--HTTP + chave do equipamento-- [Catracas, leitores e contadores do terminal]
```

## Como rodar

### Pré-requisitos
- Java 17 ou mais novo
- Android Studio (com um emulador)

### 1. API (comece por aqui)

Não precisa instalar banco: a API sobe com um H2 em memória e roda os scripts da pasta `database/` sozinha. Os horários das viagens são criados a partir do momento em que a API sobe, então a demonstração sempre começa "ao vivo". Para recomeçar do zero, é só reiniciar a API.

```bash
cd backend
./mvnw exec:java          # Windows: mvnw.cmd exec:java
```

A API fica em **http://localhost:8080**. Testes automatizados: `./mvnw test` (22 testes JUnit).

### 2. App Android

Com a API rodando:

1. Abra a pasta `mobile/` no Android Studio e espere o Gradle sincronizar.
2. Rode no emulador (▶).
3. Entre com um dos usuários de teste abaixo e permita o acesso à localização.

O risco e a rota usam o GPS do celular: a API liga a coordenada ao setor do Terminal Tietê mais próximo ou calcula a distância até a entrada. No emulador, a localização se define em ⋯ → Location. Pontos usados na demonstração: a 600 m do acesso do metrô `-23.522355, -46.625400` e no saguão central `-23.516480, -46.625410`.

O app acessa a API em `http://10.0.2.2:8080/` (o "localhost" do computador visto pelo emulador). Em um celular de verdade, troque o endereço em `mobile/app/src/main/java/br/com/fiap/smartjourney/data/RetrofitClient.kt` pelo IP do computador.

### 3. Equipamentos do terminal (Postman)

A catraca, o leitor de embarque e os contadores de pessoas falam com a API por HTTP, com a chave `X-Device-Key`. Na demonstração, eles são simulados pela coleção do Postman [docs/SmartJourney.postman_collection.json](docs/SmartJourney.postman_collection.json): importe no Postman e rode as pastas na ordem. Pelo terminal:

```bash
pnpm dlx newman run docs/SmartJourney.postman_collection.json
```

Última execução: 22 requisições e 27 verificações sem falha ([docs/evidencias/newman-relatorio.txt](docs/evidencias/newman-relatorio.txt)).

## Roteiro de demonstração

1. Coloque o GPS do emulador a 600 m do acesso do metrô e entre como **Ana**. Ela está a 600 m do terminal, faltando 14 minutos para o ônibus para o Rio de Janeiro, e a plataforma 12 está com 82% de lotação: **Boarding Risk perto de 80%**, com o porquê de cada número e a rota em passos.
2. Acione a catraca do metrô (Postman, "Catraca do metrô lê o QR Code", com a passagem `CB-26-0001`) ou leve o GPS do emulador até o saguão central. O risco cai, porque agora ela está dentro do terminal.
3. Entre como **Operação do terminal**: pessoas no terminal, passageiros em risco, lotação das plataformas e recomendações. Toque em "Alertar setores B e C" e veja o aviso chegar no app dos passageiros desses setores.
4. Em "Próximas partidas", toque em **Alterar**, troque a plataforma ou registre um atraso. Os passageiros da viagem recebem o aviso.
5. Simule o leitor da plataforma 12 (Postman, "Leitor da plataforma 12 confirma o embarque"). A passagem passa para **embarcado** e o ciclo se fecha.

## Usuários de teste

Senha de todos: `Senha@123`

| Perfil | Email | Situação inicial |
|---|---|---|
| Operação do terminal | operador@smartjourney.com | Painel do Terminal Tietê |
| Passageira | ana@email.com | Rio de Janeiro, plataforma 12, a 600 m do terminal |
| Passageira | carla@email.com | Rio de Janeiro, no saguão central |
| Passageira | gabriela@email.com | São José dos Campos, plataforma 31, nas bilheterias |
| Passageiro | henrique@email.com | São José dos Campos, a 400 m do terminal |

As empresas de ônibus e os passageiros são fictícios. As passagens vão de `CB-26-0001` (Ana) a `CB-26-0013`.

## API

| Recurso | Endpoints | Quem usa |
|---|---|---|
| Login | `POST /auth/login` · `GET /auth/me` | Todos |
| Jornada | `GET /me/journey` · `PUT /me/position` (GPS) | Passageiro |
| Terminal | `GET /terminal` · `GET /trips` | Todos os logados |
| Operação | `GET /operator/dashboard` · `PUT /trips/{id}` · `GET/POST /notices` · `DELETE /notices/{id}` | Operador |
| Equipamentos | `POST /devices/gate-events` · `POST /devices/flow-readings` | Catracas, leitores e contadores (chave `X-Device-Key`) |

Erros sempre em JSON `{ "status", "error" }`. Senhas guardadas com hash PBKDF2 + salt, perfis com `@RolesAllowed`, consultas com `PreparedStatement` e textos com `<` ou `>` recusados.

## Tecnologias

Java 17 com Jersey (JAX-RS), Grizzly e JDBC; banco H2 (SQL); Android com Kotlin, Jetpack Compose e Retrofit; geração do QR Code com ZXing; JUnit e Postman/newman nos testes.

## Grupo XFive

| RM | Integrante |
|---|---|
| 559160 | Caroline Nunes Levino Brandão |
| 86833 | Carolina Santana Ferraz |
| 556964 | Ivan Ramos Biagioni |
| 558703 | Luiz Henrique Sani |
| 554364 | José Othon |
