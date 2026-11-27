package br.com.fiap.smartjourney.service;

import br.com.fiap.smartjourney.model.Position;
import br.com.fiap.smartjourney.model.Sector;

import java.util.Comparator;

// Liga a posição do GPS ao terminal: dentro do raio do terminal, vale o setor mais próximo;
// fora dele, a distância até a entrada.
public final class Locator {

    private static final double EARTH_RADIUS_M = 6_371_000;

    private Locator() {
    }

    public static Position locate(TerminalSnapshot terminal, int ticketId, double latitude, double longitude) {
        double toCenter = meters(latitude, longitude, terminal.terminal().latitude(), terminal.terminal().longitude());
        if (toCenter <= terminal.terminal().radiusM()) {
            Sector nearest = terminal.sectors().values().stream()
                    .min(Comparator.comparingDouble(s -> meters(latitude, longitude, s.latitude(), s.longitude())))
                    .orElseThrow();
            return new Position(ticketId, true, nearest.id(), null, "APP");
        }
        Sector entrance = terminal.entrance();
        int toEntrance = (int) Math.round(meters(latitude, longitude, entrance.latitude(), entrance.longitude()));
        return new Position(ticketId, false, null, toEntrance, "APP");
    }

    // Distância entre dois pontos (fórmula de haversine)
    static double meters(double lat1, double lon1, double lat2, double lon2) {
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.pow(Math.sin(dLat / 2), 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) * Math.pow(Math.sin(dLon / 2), 2);
        return 2 * EARTH_RADIUS_M * Math.asin(Math.sqrt(a));
    }
}
