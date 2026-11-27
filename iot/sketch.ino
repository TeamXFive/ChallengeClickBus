#include <WiFi.h>
#include <PubSubClient.h>
#include <Wire.h>
#include <LiquidCrystal_I2C.h>
#include <ArduinoJson.h>

// Uma placa simula os dispositivos do Terminal Tietê ligados ao Smart Journey:
//  - Catraca do acesso do metrô (GATE-A-01): "Chegou"
//  - Leitor de QR Code da plataforma 12 (BRD-P12-01): "Confirma" o embarque
//  - Contador de pessoas da plataforma 12 (CNT-P12-01) e do saguão central (CNT-B-01)
// O display LCD da catraca mostra a resposta da API (nome, plataforma, embarque ok ou recusado).
// Os códigos dos sensores são os mesmos cadastrados no banco da API.

// PINOS
#define BTN_GATE      18   // botão: passageiro aproxima o QR Code na catraca
#define BTN_BOARDING  19   // botão: passageiro aproxima o QR Code no leitor da plataforma 12
#define POT_PLATFORM  34   // contador de pessoas da plataforma 12 (0 a 50)
#define POT_HALL      35   // contador de pessoas do saguão central (0 a 300)
#define LED_OK        25   // verde: acesso liberado
#define LED_DENIED    26   // vermelho: passagem recusada
#define BUZZER        27

// WI-FI (rede padrão do Wokwi)
const char* ssid = "Wokwi-GUEST";
const char* password = "";

// MQTT
const char* mqttServer = "broker.hivemq.com";
const int mqttPort = 1883;
const char* topicGate = "fiap/3esoa/smartjourney/gate";
const char* topicFlow = "fiap/3esoa/smartjourney/flow";
const char* topicDisplay = "fiap/3esoa/smartjourney/display";

const int PLATFORM_CAPACITY = 50;
const int HALL_CAPACITY = 300;
const unsigned long FLOW_INTERVAL_MS = 5000;

WiFiClient espClient;
PubSubClient mqttClient(espClient);
LiquidCrystal_I2C lcd(0x27, 16, 2);

// Código da passagem lida pelo QR Code. Para trocar, digite outro código no Monitor Serial (ex.: CB-26-0002).
String ticketCode = "CB-26-0001";
unsigned long lastFlow = 0;
int lastPlatformCount = -1;
int lastHallCount = -1;

void show(const char* line1, const char* line2) {
  lcd.clear();
  lcd.setCursor(0, 0);
  lcd.print(line1);
  lcd.setCursor(0, 1);
  lcd.print(line2);
}

void connectWiFi() {
  show("Smart Journey", "Conectando WiFi");
  WiFi.begin(ssid, password);
  while (WiFi.status() != WL_CONNECTED) {
    delay(500);
    Serial.print(".");
  }
  Serial.println(" Wi-Fi conectado!");
}

void connectMqtt() {
  while (!mqttClient.connected()) {
    show("Smart Journey", "Conectando MQTT");
    // ID aleatório para não derrubar outra placa conectada com o mesmo nome
    String clientId = "smartjourney-" + String(random(0xffff), HEX);
    if (mqttClient.connect(clientId.c_str())) {
      mqttClient.subscribe(topicDisplay);
      Serial.println("MQTT conectado!");
      show("Aproxime o", "QR Code");
    } else {
      Serial.print("Erro MQTT ");
      Serial.println(mqttClient.state());
      delay(2000);
    }
  }
}

// Resposta da API chegando pelo Node-RED: { ok, line1, line2 }
void onMessage(char* topic, byte* payload, unsigned int length) {
  JsonDocument doc;
  if (deserializeJson(doc, payload, length)) {
    return;
  }
  bool ok = doc["ok"] | false;
  show(doc["line1"] | "", doc["line2"] | "");
  digitalWrite(ok ? LED_OK : LED_DENIED, HIGH);
  tone(BUZZER, ok ? 1800 : 400, ok ? 150 : 600);
  Serial.println(ok ? "Acesso liberado" : "Passagem recusada");
  delay(1500);
  digitalWrite(LED_OK, LOW);
  digitalWrite(LED_DENIED, LOW);
}

void publishGate(const char* sensorCode) {
  JsonDocument doc;
  doc["sensorCode"] = sensorCode;
  doc["ticketCode"] = ticketCode;
  char body[96];
  serializeJson(doc, body);
  mqttClient.publish(topicGate, body);
  Serial.print("Leitura enviada: ");
  Serial.println(body);
  show("Validando...", ticketCode.c_str());
}

void publishFlow(const char* sensorCode, int people) {
  JsonDocument doc;
  doc["sensorCode"] = sensorCode;
  doc["peopleCount"] = people;
  char body[80];
  serializeJson(doc, body);
  mqttClient.publish(topicFlow, body);
  Serial.print("Contagem enviada: ");
  Serial.println(body);
}

// Converte a leitura do potenciômetro (0 a 4095) para o número de pessoas
int readPeople(int pin, int capacity) {
  return analogRead(pin) * capacity / 4095;
}

void setup() {
  Serial.begin(115200);
  pinMode(BTN_GATE, INPUT_PULLUP);
  pinMode(BTN_BOARDING, INPUT_PULLUP);
  pinMode(LED_OK, OUTPUT);
  pinMode(LED_DENIED, OUTPUT);
  pinMode(BUZZER, OUTPUT);
  lcd.init();
  lcd.backlight();

  connectWiFi();
  mqttClient.setServer(mqttServer, mqttPort);
  mqttClient.setCallback(onMessage);
  connectMqtt();
  Serial.println("Passagem atual: " + ticketCode + " (digite outro codigo para trocar)");
}

void loop() {
  if (!mqttClient.connected()) {
    connectMqtt();
  }
  mqttClient.loop();

  // Monitor Serial: novo código de passagem
  if (Serial.available()) {
    String code = Serial.readStringUntil('\n');
    code.trim();
    code.toUpperCase();
    if (code.length() > 0) {
      ticketCode = code;
      Serial.println("Passagem atual: " + ticketCode);
      show("Passagem lida", ticketCode.c_str());
    }
  }

  if (digitalRead(BTN_GATE) == LOW) {
    publishGate("GATE-A-01");
    delay(400);  // evita leitura dupla do mesmo toque
  }
  if (digitalRead(BTN_BOARDING) == LOW) {
    publishGate("BRD-P12-01");
    delay(400);
  }

  // Contadores: envia a cada 5 s, só quando a contagem mudou
  if (millis() - lastFlow >= FLOW_INTERVAL_MS) {
    lastFlow = millis();
    int platform = readPeople(POT_PLATFORM, PLATFORM_CAPACITY);
    int hall = readPeople(POT_HALL, HALL_CAPACITY);
    if (platform != lastPlatformCount) {
      publishFlow("CNT-P12-01", platform);
      lastPlatformCount = platform;
    }
    if (hall != lastHallCount) {
      publishFlow("CNT-B-01", hall);
      lastHallCount = hall;
    }
  }
}
