package br.com.fiap.smartjourney.model;

import jakarta.json.bind.annotation.JsonbTransient;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public record Trip(int id, String company, String origin, String destination,
                   @JsonbTransient LocalDateTime scheduledAt, int delayMinutes, int platformId, int platformNumber) {

    private static final DateTimeFormatter HOUR = DateTimeFormatter.ofPattern("HH:mm");

    // Horário real de saída: o previsto mais o atraso
    @JsonbTransient
    public LocalDateTime departsAt() {
        return scheduledAt.plusMinutes(delayMinutes);
    }

    public String departureTime() {
        return departsAt().format(HOUR);
    }

    public String route() {
        return origin + " → " + destination;
    }
}
