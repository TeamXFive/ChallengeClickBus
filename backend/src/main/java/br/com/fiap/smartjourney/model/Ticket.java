package br.com.fiap.smartjourney.model;

public record Ticket(int id, String code, int userId, String passengerName, int tripId, int seat, String status) {

    public boolean isBoarded() {
        return "BOARDED".equals(status);
    }
}
