package br.com.fiap.smartjourney.service;

import br.com.fiap.smartjourney.dto.Responses.RiskView;
import br.com.fiap.smartjourney.dto.Responses.RouteStep;
import br.com.fiap.smartjourney.dto.Responses.RouteView;
import br.com.fiap.smartjourney.dto.Responses.TripView;
import br.com.fiap.smartjourney.model.Platform;
import br.com.fiap.smartjourney.model.Position;
import br.com.fiap.smartjourney.model.Sector;
import br.com.fiap.smartjourney.model.Ticket;
import br.com.fiap.smartjourney.model.Trip;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// Motor de contexto: cruza passagem, localização, tempo e fluxo do terminal
// e devolve o Boarding Risk explicado, a recomendação e a melhor rota.
public final class ContextEngine {

    // O embarque abre 15 minutos antes da saída
    public static final int BOARDING_OPENS_MINUTES = 15;

    public record Assessment(TripView trip, RiskView risk, RouteView route, double minutesLeft) {

        public boolean atRisk() {
            return "HIGH".equals(risk.level());
        }
    }

    private ContextEngine() {
    }

    public static double minutesLeft(Trip trip, LocalDateTime now) {
        return Duration.between(now, trip.departsAt()).toSeconds() / 60.0;
    }

    public static TripView tripView(Trip trip, LocalDateTime now) {
        return new TripView(trip.id(), trip.company(), trip.origin(), trip.destination(), trip.departureTime(),
                trip.delayMinutes(), trip.platformId(), trip.platformNumber(),
                (int) Math.ceil(minutesLeft(trip, now)));
    }

    public static Assessment assess(Ticket ticket, Trip trip, Position position, TerminalSnapshot terminal,
                                    LocalDateTime now) {
        TripView tripView = tripView(trip, now);
        double left = minutesLeft(trip, now);
        Platform platform = terminal.platform(trip.platformId());
        String platformName = "plataforma " + platform.number();

        if (ticket.isBoarded()) {
            return new Assessment(tripView, new RiskView(0, "BOARDED",
                    List.of("Embarque confirmado na " + platformName + ", poltrona " + ticket.seat()),
                    "Embarque confirmado. Boa viagem!"), null, left);
        }
        if (left <= 0) {
            return new Assessment(tripView, new RiskView(100, "MISSED",
                    List.of("O ônibus saiu às " + trip.departureTime()),
                    "Seu ônibus já partiu. Procure o guichê da " + trip.company() + " para remarcar."), null, left);
        }
        if (position == null) {
            return new Assessment(tripView, new RiskView(null, "UNKNOWN",
                    List.of("Faltam " + minutes(Math.ceil(left)) + " para a partida"),
                    "Compartilhe sua localização para calcular seu risco e a melhor rota."), null, left);
        }

        // Rota: quem está fora do terminal começa pela entrada
        List<RouteStep> steps = new ArrayList<>();
        int outsideMeters = 0;
        int startSectorId;
        if (position.inTerminal()) {
            startSectorId = position.sectorId();
        } else {
            outsideMeters = position.distanceToTerminalM();
            startSectorId = terminal.entrance().id();
            steps.add(new RouteStep("Chegue à " + terminal.entrance().name().toLowerCase(), outsideMeters));
        }
        RoutePlanner.Route route = RoutePlanner.plan(terminal, startSectorId, platform);
        List<Integer> path = route.sectorIds();
        for (int i = 1; i < path.size(); i++) {
            Sector s = terminal.sector(path.get(i));
            steps.add(new RouteStep("Siga por " + s.label(), linkDistance(terminal, path.get(i - 1), path.get(i))));
        }
        steps.add(new RouteStep("Embarque na " + platformName, platform.distanceFromSectorM()));

        int totalMeters = outsideMeters + route.distanceM();
        double walk = BoardingRisk.walkMinutes(totalMeters);
        double occupancy = terminal.platformOccupancy(platform.id());
        double queue = BoardingRisk.queueMinutes(occupancy);
        int score = BoardingRisk.score(left, walk + queue + BoardingRisk.BOARDING_MINUTES);
        String level = BoardingRisk.level(score);

        // O "porquê" do número, para o passageiro e para a operação
        List<String> factors = new ArrayList<>();
        factors.add("Faltam " + minutes(Math.ceil(left)) + " para a partida");
        if (position.inTerminal()) {
            factors.add("Você está em " + terminal.sector(startSectorId).label() + ", a " + route.distanceM()
                    + " m da plataforma (" + minutes(walk) + " a pé)");
        } else {
            factors.add("Você está a " + outsideMeters + " m do terminal (" + minutes(walk) + " até a plataforma)");
        }
        if (queue > 0) {
            factors.add("Plataforma " + platform.number() + " com " + Math.round(occupancy * 100)
                    + "% de lotação (+" + minutes(queue) + " de fila)");
        }
        if (trip.delayMinutes() > 0) {
            factors.add("Ônibus com atraso de " + trip.delayMinutes() + " min");
        }

        String recommendation = switch (level) {
            case "HIGH" -> "Vá agora para a " + platformName + " pela rota mais rápida.";
            case "MEDIUM" -> "Siga para a " + platformName + " nos próximos minutos.";
            default -> left > BOARDING_OPENS_MINUTES
                    ? "Você está no horário. O embarque abre " + BOARDING_OPENS_MINUTES + " min antes da saída."
                    : "Você está no horário. O embarque já está aberto na " + platformName + ".";
        };

        RouteView routeView = new RouteView(steps, path, platform.id(), totalMeters, (int) Math.ceil(walk));
        return new Assessment(tripView, new RiskView(score, level, factors, recommendation), routeView, left);
    }

    // Texto curto para o passageiro: "9 min", "menos de 1 min"
    static String minutes(double value) {
        long rounded = Math.round(value);
        return rounded < 1 ? "menos de 1 min" : rounded + " min";
    }

    private static int linkDistance(TerminalSnapshot terminal, int from, int to) {
        return terminal.links().stream()
                .filter(l -> l.fromSectorId() == from && l.toSectorId() == to)
                .findFirst().orElseThrow().distanceM();
    }
}
