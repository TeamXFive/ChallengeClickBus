package br.com.fiap.smartjourney.service;

import br.com.fiap.smartjourney.dto.Responses.Dashboard;
import br.com.fiap.smartjourney.dto.Responses.DepartureView;
import br.com.fiap.smartjourney.dto.Responses.NoticeDraft;
import br.com.fiap.smartjourney.dto.Responses.PassengerRisk;
import br.com.fiap.smartjourney.dto.Responses.Recommendation;
import br.com.fiap.smartjourney.model.Platform;
import br.com.fiap.smartjourney.model.Position;
import br.com.fiap.smartjourney.model.Ticket;
import br.com.fiap.smartjourney.model.Trip;
import br.com.fiap.smartjourney.repository.NoticeRepository;
import br.com.fiap.smartjourney.repository.PositionRepository;
import br.com.fiap.smartjourney.repository.TicketRepository;
import br.com.fiap.smartjourney.repository.TripRepository;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

// Painel da operação: o terminal ao vivo, quem está em risco e o que fazer antes do problema
public class DashboardService {

    // Plataforma acima disso gera recomendação de redistribuição
    static final double CROWDED = 0.8;
    // Partidas mais próximas que isso, com passageiros em risco alto, geram recomendação de aviso
    static final int URGENT_MINUTES = 20;

    private final TripRepository tripRepository = new TripRepository();
    private final TicketRepository ticketRepository = new TicketRepository();
    private final PositionRepository positionRepository = new PositionRepository();
    private final NoticeRepository noticeRepository = new NoticeRepository();
    private final TerminalService terminalService = new TerminalService();

    private record Tracked(Ticket ticket, Trip trip, Position position, ContextEngine.Assessment assessment) {
    }

    public Dashboard dashboard() throws SQLException {
        TerminalSnapshot terminal = terminalService.snapshot();
        Map<Integer, Position> positions = positionRepository.findAll();
        LocalDateTime now = LocalDateTime.now();

        List<DepartureView> departures = new ArrayList<>();
        List<Tracked> waiting = new ArrayList<>();
        for (Trip trip : tripRepository.findUpcoming(TerminalService.TERMINAL_ID)) {
            if (ContextEngine.minutesLeft(trip, now) <= 0) {
                continue;
            }
            int boarded = 0, atRisk = 0, noLocation = 0;
            List<Ticket> tickets = ticketRepository.findByTrip(trip.id());
            for (Ticket ticket : tickets) {
                if (ticket.isBoarded()) {
                    boarded++;
                    continue;
                }
                Position position = positions.get(ticket.id());
                ContextEngine.Assessment a = ContextEngine.assess(ticket, trip, position, terminal, now);
                waiting.add(new Tracked(ticket, trip, position, a));
                if (position == null) noLocation++;
                if (a.atRisk()) atRisk++;
            }
            departures.add(new DepartureView(ContextEngine.tripView(trip, now), tickets.size(), boarded, atRisk, noLocation));
        }

        List<PassengerRisk> atRisk = waiting.stream()
                .filter(t -> t.assessment().risk().score() != null && t.assessment().risk().score() >= 40)
                .sorted(Comparator.comparingInt((Tracked t) -> t.assessment().risk().score()).reversed())
                .map(t -> new PassengerRisk(t.ticket().code(), t.ticket().passengerName(), t.trip().id(),
                        t.trip().destination(), t.trip().departureTime(), t.trip().platformNumber(),
                        t.assessment().risk().score(), t.assessment().risk().level(), where(t.position(), terminal)))
                .toList();
        int highRisk = (int) waiting.stream().filter(t -> t.assessment().atRisk()).count();

        return new Dashboard(terminal.terminal().name(), terminal.peopleInTerminal(), waiting.size(), highRisk,
                departures, atRisk, TerminalService.platformViews(terminal),
                recommendations(terminal, waiting, departures),
                noticeRepository.findRecent(TerminalService.TERMINAL_ID));
    }

    private List<Recommendation> recommendations(TerminalSnapshot terminal, List<Tracked> waiting,
                                                 List<DepartureView> departures) {
        List<Recommendation> list = new ArrayList<>();

        // 1) Plataforma lotada: chamar antes os passageiros das próximas saídas, onde eles estiverem
        for (Platform p : terminal.platforms().values()) {
            double occupancy = terminal.platformOccupancy(p.id());
            if (occupancy < CROWDED) {
                continue;
            }
            List<Tracked> next = waiting.stream()
                    .filter(t -> t.trip().platformId() == p.id() && t.assessment().minutesLeft() <= 30)
                    .toList();
            Set<Integer> sectors = next.stream()
                    .filter(t -> t.position() != null && t.position().inTerminal()
                            && t.position().sectorId() != p.sectorId())
                    .map(t -> t.position().sectorId())
                    .sorted(Comparator.comparing(id -> terminal.sector(id).code()))
                    .collect(Collectors.toCollection(LinkedHashSet::new));
            String title = "Plataforma " + p.number() + " · alta concentração (" + Math.round(occupancy * 100) + "%)";
            if (sectors.isEmpty() || next.isEmpty()) {
                list.add(new Recommendation("CROWD", title,
                        "Abra uma segunda fila de embarque e direcione a equipe para a plataforma.", null, List.of()));
                continue;
            }
            Trip trip = next.get(0).trip();
            String codes = sectors.stream().map(id -> terminal.sector(id).code()).collect(joinPt());
            String message = "Fila na plataforma " + p.number() + ". Passageiros para " + trip.destination()
                    + " (" + trip.departureTime() + "): sigam já para o embarque.";
            List<NoticeDraft> drafts = sectors.stream().map(id -> new NoticeDraft(id, null, message)).toList();
            list.add(new Recommendation("CROWD", title,
                    "Redistribuição recomendada: alertar os passageiros dos setores " + codes + " antes da fila crescer.",
                    "Alertar setores " + codes, drafts));
        }

        // 2) Partida próxima com passageiros em risco alto: avisar quem vai nela
        for (DepartureView d : departures) {
            if (d.atRisk() == 0 || d.trip().minutesLeft() > URGENT_MINUTES) {
                continue;
            }
            String people = d.atRisk() == 1 ? "1 passageiro" : d.atRisk() + " passageiros";
            String message = "Seu ônibus para " + d.trip().destination() + " sai às " + d.trip().departureTime()
                    + " na plataforma " + d.trip().platformNumber() + ". Siga agora a rota do app.";
            list.add(new Recommendation("RISK",
                    people + " em risco · " + d.trip().destination() + " " + d.trip().departureTime(),
                    "Plataforma " + d.trip().platformNumber() + ", saída em " + d.trip().minutesLeft()
                            + " min. Avise o fiscal da plataforma e mande a rota rápida.",
                    "Avisar passageiros", List.of(new NoticeDraft(null, d.trip().id(), message))));
        }

        // 3) Passageiros sem localização perto da saída: a operação não enxerga o risco deles
        for (DepartureView d : departures) {
            if (d.noLocation() > 0 && d.trip().minutesLeft() <= URGENT_MINUTES) {
                list.add(new Recommendation("UNKNOWN",
                        d.noLocation() + " sem localização · " + d.trip().destination() + " " + d.trip().departureTime(),
                        "Confira esses passageiros pela lista de embarque da plataforma " + d.trip().platformNumber() + ".",
                        null, List.of()));
            }
        }
        return list;
    }

    private static String where(Position p, TerminalSnapshot terminal) {
        if (p == null) return "Sem localização";
        if (p.inTerminal()) return terminal.sector(p.sectorId()).label();
        return "A " + p.distanceToTerminalM() + " m do terminal";
    }

    // "B", "B e C", "A, B e C"
    private static java.util.stream.Collector<String, ?, String> joinPt() {
        return Collectors.collectingAndThen(Collectors.toList(), items -> items.size() <= 1
                ? String.join("", items)
                : String.join(", ", items.subList(0, items.size() - 1)) + " e " + items.get(items.size() - 1));
    }
}
