package br.com.fiap.smartjourney.model;

public record Platform(int id, int number, int sectorId, int distanceFromSectorM, int capacity, int mapX, int mapY) {
}
