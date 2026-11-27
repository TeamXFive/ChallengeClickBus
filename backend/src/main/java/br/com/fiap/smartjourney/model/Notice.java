package br.com.fiap.smartjourney.model;

public record Notice(int id, Integer sectorId, Integer tripId, String message, String time) {
}
