package br.com.fiap.smartjourney.model;

public record Terminal(int id, String name, String city, String state, double latitude, double longitude,
                       int radiusM) {
}
