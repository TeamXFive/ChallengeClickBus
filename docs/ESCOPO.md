# Escopo do MVP: ClickBus Smart Journey

Challenge 2026 · ClickBus · FIAP 3ESOA · Grupo XFive

## O desafio

Conectar o mundo digital (app) com o mundo físico (terminal rodoviário), tornando a experiência do passageiro fluida, rápida e inteligente.

## O problema

A ClickBus simplificou a compra da passagem, mas uma segunda jornada começa dentro do terminal: filas, a plataforma que ninguém sabe onde fica, mudanças de última hora e falta de orientação. Dois passageiros recebem a mesma mensagem ("seu ônibus sai às 20h") e vivem riscos completamente diferentes. Um chegou 30 minutos antes e está a 50 metros da plataforma. O outro chegou faltando 10 minutos, está do outro lado do terminal e ainda tem fila no caminho.

Não falta informação. Falta contexto.

## A solução

O Smart Journey é uma camada que conecta passageiro, aplicativo e terminal em tempo real, em cinco passos:

| Passo | O que acontece | Quem faz no MVP |
|---|---|---|
| **Chegou** | O terminal detecta a presença do passageiro | A catraca da entrada lê o QR Code da passagem e avisa a API |
| **Entende** | Cruza viagem, localização e fluxo do terminal | API com os dados da passagem, a posição do passageiro e os contadores de pessoas |
| **Prevê** | Calcula o Boarding Risk, o risco de perder o embarque | Motor de contexto da API |
| **Orienta** | Mostra a melhor rota até a plataforma e avisa a operação | App do passageiro e painel da operação |
| **Confirma** | Fecha o ciclo no embarque | O leitor de QR Code da plataforma confirma o embarque na API |

## Boarding Risk

O risco compara o tempo que falta para a partida com o tempo que o passageiro ainda precisa para embarcar:

```
folga = minutos até a partida − (caminhada + fila na plataforma + 2 min para embarcar)
risco = 100 / (1 + e^(folga / 2,5))
```

- **Localização:** o app envia o GPS do celular. Dentro da área do terminal, a API usa o setor mais próximo; fora dela, a distância até a entrada. A catraca também marca a chegada.
- **Caminhada:** menor caminho pelos setores do terminal até a plataforma (algoritmo de Dijkstra), a 75 m/min. Quem ainda está fora do terminal soma a distância até a entrada. Setores cheios pesam mais, então a rota desvia deles.
- **Rota em passos:** a posição de cada setor na planta define as curvas, e o app mostra instruções simples, sem mapa: "siga em frente até o saguão central", "vire à esquerda para a ala oeste", "a plataforma 12 fica à sua esquerda".
- **Fila:** acima de 60% de lotação da plataforma, cada 10 pontos percentuais somam 1,5 min.
- **Faixas:** baixo (abaixo de 40%), médio (de 40% a 69%) e alto (70% ou mais). Folga zero dá 50%. Faltando 3 minutos de folga, o risco passa de 75%.

A fórmula é explicável de propósito: o app mostra ao passageiro o porquê do número ("você está a 600 m do terminal", "plataforma 12 com 82% de lotação"). Com dados reais de um terminal piloto, os pesos podem ser ajustados por um modelo treinado com o histórico de embarques.

## Terminal piloto

O MVP usa a planta do **Terminal Rodoviário Tietê**, em São Paulo, montada a partir da sinalização pública do terminal. Quem chega pelo Metrô Portuguesa-Tietê entra pelo sul e segue até o saguão central. Dali saem a ala oeste (plataformas 01 a 25), a ala leste (26 a 50) e, ao norte, as bilheterias e o embarque das plataformas 51 a 72. As distâncias são aproximadas, e as empresas e os passageiros da carga inicial são fictícios.

## O que o MVP entrega

| Parte | Tecnologia | O que faz |
|---|---|---|
| Banco de dados | H2 (SQL) | 12 tabelas: terminal, setores, plataformas, viagens, passagens, posições, equipamentos, leituras, catracas e avisos |
| API REST | Java, Jersey (JAX-RS), Grizzly, JDBC | Login com perfis, jornada do passageiro com risco e rota, painel da operação e integração com catracas, leitores de embarque e contadores de pessoas do terminal |
| App Android | Kotlin, Jetpack Compose, Retrofit | Passageiro: viagem, risco, rota em passos até a plataforma, QR Code, avisos. Operação: terminal ao vivo, passageiros em risco, recomendações |

**Perfis:** passageiro (usa o app para embarcar) e operador do terminal (acompanha o painel e manda avisos).

**Equipamentos do terminal:** catracas, leitores de embarque e contadores de pessoas enviam seus eventos para a API com uma chave própria de dispositivo. No MVP, esses eventos são simulados pela coleção do Postman.

## Fora do escopo do MVP

Localização indoor com beacons BLE ou Wi-Fi: no MVP, o setor vem da catraca ou do GPS do celular, ligado ao setor mais próximo. A área da ClickBus (visão da empresa sobre a jornada física dos passageiros) também fica para depois do piloto, assim como visão computacional, gêmeo digital, notificação push com o app fechado e integração com a base real da ClickBus. Parte desses itens forma o plano Enterprise do modelo de negócio.

## Modelo de negócio

SaaS B2B por terminal: R$ 30 mil de implantação, plano Smart a R$ 9.900 por mês (Boarding Risk, navegação, alertas e painel) e Enterprise a R$ 19.900 por mês (visão computacional, gêmeo digital, APIs e analytics). Dez terminais no Smart somam R$ 99 mil de receita recorrente mensal. Os valores são hipóteses para validar com um terminal piloto.
