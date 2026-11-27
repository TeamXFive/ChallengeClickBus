# IoT: dispositivos do terminal

Um ESP32 simulado no Wokwi faz o papel dos dispositivos do Terminal Tietê ligados ao Smart Journey. Ele publica os eventos por MQTT, o Node-RED envia para a API e devolve a resposta ao display da catraca.

```
[ESP32 / Wokwi] --MQTT gate/flow--> [broker.hivemq.com] --> [Node-RED] --POST /iot/...--> [API]
       ^                                                         |
       +----------------- MQTT display (linha 1 e 2) <-----------+
```

| Dispositivo | No Wokwi | Código na API | O que faz no sistema |
|---|---|---|---|
| Catraca do acesso do metrô | Botão azul + display LCD 16x2 | `GATE-A-01` | Lê o QR Code da passagem: o passageiro passa a constar "dentro do terminal" (passo **Chegou**) e o risco é recalculado a partir da entrada. O display mostra "Ola, Ana! / Plat 12 20:26" |
| Leitor de embarque da plataforma 12 | Botão amarelo + display LCD | `BRD-P12-01` | Confirma o embarque (passo **Confirma**). Recusa passagem já usada, de outra plataforma ou de ônibus que já partiu, e o display diz o motivo |
| Contador de pessoas da plataforma 12 | Potenciômetro (0 a 50 pessoas) | `CNT-P12-01` | Acima de 60% de lotação, soma minutos de fila ao risco de quem embarca ali; acima de 80%, o painel da operação recomenda redistribuição |
| Contador de pessoas do saguão central | Potenciômetro (0 a 300 pessoas) | `CNT-B-01` | Setores cheios pesam mais na escolha da rota |
| Sinalização da catraca | LED verde, LED vermelho e buzzer | | Verde e bipe curto: liberado. Vermelho e bipe longo: recusado |

**Qual passagem a catraca lê:** começa com `CB-26-0001` (Ana). Para simular outro passageiro, digite o código no Monitor Serial do Wokwi (ex.: `CB-26-0002`) e aperte Enter.

## Tópicos MQTT (broker público `broker.hivemq.com`, porta 1883)

| Tópico | Sentido | Exemplo |
|---|---|---|
| `fiap/3esoa/smartjourney/gate` | ESP32 → Node-RED | `{"sensorCode": "GATE-A-01", "ticketCode": "CB-26-0001"}` |
| `fiap/3esoa/smartjourney/flow` | ESP32 → Node-RED | `{"sensorCode": "CNT-P12-01", "peopleCount": 41}` |
| `fiap/3esoa/smartjourney/display` | Node-RED → ESP32 | `{"ok": true, "line1": "EMBARQUE OK", "line2": "Poltrona 12"}` |

## Como rodar

1. Suba a API (`cd backend && ./mvnw exec:java`).
2. Node-RED: `node-red`, abra http://localhost:1880, menu ☰ → Import → selecione `iot/flows.json` → Deploy.
3. Wokwi: em https://wokwi.com crie um projeto ESP32 e substitua `sketch.ino`, `diagram.json` e `libraries.txt` pelos arquivos desta pasta. Clique em ▶ e espere o display mostrar "Aproxime o QR Code".
4. Aperte o botão azul (catraca) e veja no app da Ana o passageiro dentro do terminal. Gire o potenciômetro da plataforma 12 e veja o painel da operação recomendar redistribuição.

Sem Wokwi, dá para simular a placa publicando direto no broker:

```bash
pnpm dlx mqtt pub -h broker.hivemq.com -t fiap/3esoa/smartjourney/gate -m '{"sensorCode":"GATE-A-01","ticketCode":"CB-26-0001"}'
```
