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
        int outsideMeters = 0;
        int startSectorId;
        if (position.inTerminal()) {
            startSectorId = position.sectorId();
        } else {
            outsideMeters = position.distanceToTerminalM();
            startSectorId = terminal.entrance().id();
        }
        RoutePlanner.Route route = RoutePlanner.plan(terminal, startSectorId, platform);
        List<RouteStep> steps = steps(terminal, route.sectorIds(), platform, outsideMeters,
                !position.inTerminal() || terminal.sector(startSectorId).entrance());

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

        RouteView routeView = new RouteView(steps, route.sectorIds(), platform.id(), totalMeters, (int) Math.ceil(walk));
        return new Assessment(tripView, new RiskView(score, level, factors, recommendation), routeView, left);
    }

    // Instruções passo a passo. Quem acabou de entrar anda da entrada para o meio do terminal,
    // então já dá para dizer se a próxima curva é à direita ou à esquerda.
    static List<RouteStep> steps(TerminalSnapshot terminal, List<Integer> path, Platform platform,
                                 int outsideMeters, boolean enteringTerminal) {
        List<RouteStep> steps = new ArrayList<>();
        if (outsideMeters > 0) {
            steps.add(new RouteStep(Directions.START, "Caminhe até o " + terminal.entrance().name(), outsideMeters));
        }
        double[] heading = enteringTerminal ? intoTerminal(terminal) : null;
        for (int i = 1; i < path.size(); i++) {
            Sector from = terminal.sector(path.get(i - 1));
            Sector to = terminal.sector(path.get(i));
            double[] v = Directions.vector(from.mapX(), from.mapY(), to.mapX(), to.mapY());
            String turn = Directions.turn(heading, v);
            String label = switch (turn) {
                case Directions.STRAIGHT -> "Siga em frente até o setor ";
                case Directions.LEFT -> "Vire à esquerda para o setor ";
                case Directions.RIGHT -> "Vire à direita para o setor ";
                default -> "Vá até o setor ";
            };
            steps.add(new RouteStep(turn, label + to.code() + " (" + to.name() + ")", linkDistance(terminal, from.id(), to.id())));
            heading = v;
        }
        Sector last = terminal.sector(path.get(path.size() - 1));
        String turn = Directions.turn(heading, Directions.vector(last.mapX(), last.mapY(), platform.mapX(), platform.mapY()));
        String name = "plataforma " + platform.number();
        String label = switch (turn) {
            case Directions.STRAIGHT -> "Siga em frente até a " + name;
            case Directions.LEFT -> "A " + name + " fica à sua esquerda";
            case Directions.RIGHT -> "A " + name + " fica à sua direita";
            default -> "Vá até a " + name;
        };
        steps.add(new RouteStep(turn, label, platform.distanceFromSectorM()));
        return steps;
    }

    // Direção de quem acabou de entrar: da entrada para o centro da planta
    private static double[] intoTerminal(TerminalSnapshot terminal) {
        Sector entrance = terminal.entrance();
        double x = terminal.sectors().values().stream().mapToInt(Sector::mapX).average().orElse(50);
        double y = terminal.sectors().values().stream().mapToInt(Sector::mapY).average().orElse(50);
        return new double[]{x - entrance.mapX(), y - entrance.mapY()};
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
