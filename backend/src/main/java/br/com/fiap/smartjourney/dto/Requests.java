package br.com.fiap.smartjourney.dto;

// Corpos das requisições recebidas pela API.
// Classes públicas com campos públicos: é o formato mais simples para o JSON-B preencher.
public class Requests {

    public static class Login {
        public String email;
        public String password;
    }

    // Localização do GPS do celular
    public static class PositionUpdate {
        public Double latitude;
        public Double longitude;
    }

    public static class TripUpdate {
        public Integer platformId;
        public Integer delayMinutes;
    }

    // Sem setor e sem viagem: o aviso vale para o terminal todo
    public static class NewNotice {
        public Integer sectorId;
        public Integer tripId;
        public String message;
    }

    public static class GateEvent {
        public String sensorCode;
        public String ticketCode;
    }

    public static class FlowReading {
        public String sensorCode;
        public Integer peopleCount;
    }
}
