package br.com.fiap.smartjourney.model;

public record Sensor(int id, String code, String sensorType, Integer sectorId, Integer platformId, boolean active) {
}
