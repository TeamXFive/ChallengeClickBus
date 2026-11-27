package br.com.fiap.smartjourney.model;

public record Sector(int id, String code, String name, int capacity, boolean entrance, int mapX, int mapY,
                     double latitude, double longitude) {

    public String label() {
        return code + " · " + name;
    }
}
