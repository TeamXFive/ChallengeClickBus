package br.com.fiap.smartjourney.dto;

import br.com.fiap.smartjourney.model.Notice;
import br.com.fiap.smartjourney.model.SectorLink;
import br.com.fiap.smartjourney.model.Terminal;
import br.com.fiap.smartjourney.model.User;

import java.util.List;

public class Responses {

    public record LoginResponse(String token, User user) {
    }

    public record ErrorResponse(int status, String error) {
    }

    public record SectorView(int id, String code, String name, boolean entrance, int mapX, int mapY,
                             int people, int capacity, int occupancyPct) {
    }

    public record PlatformView(int id, int number, int sectorId, int mapX, int mapY,
                               int people, int capacity, int occupancyPct) {
    }

    public record TerminalView(Terminal terminal, List<SectorView> sectors, List<SectorLink> links,
                               List<PlatformView> platforms) {
    }

    public record TripView(int id, String company, String origin, String destination, String departureTime,
                           int delayMinutes, int platformId, int platformNumber, int minutesLeft) {
    }

    // score e level vêm nulos/UNKNOWN quando não sabemos onde o passageiro está
    public record RiskView(Integer score, String level, List<String> factors, String recommendation) {
    }

    // turn: START, STRAIGHT, LEFT ou RIGHT (o app mostra a seta)
    public record RouteStep(String turn, String label, int distanceM) {
    }

    // sectorIds: setores do caminho, do de partida até o da plataforma
    public record RouteView(List<RouteStep> steps, List<Integer> sectorIds, int platformId,
                            int distanceM, int walkMinutes) {
    }

    public record PositionView(boolean inTerminal, Integer sectorId, String sectorName,
                               Integer distanceToTerminalM, String source) {
    }

    public record Journey(String ticketCode, int seat, String status, String passengerName, TripView trip,
                          boolean boardingOpen, PositionView position, RiskView risk, RouteView route,
                          List<Notice> notices) {
    }

    public record DepartureView(TripView trip, int tickets, int boarded, int atRisk, int noLocation) {
    }

    public record PassengerRisk(String ticketCode, String passengerName, int tripId, String destination,
                                String departureTime, int platformNumber, int score, String level, String where) {
    }

    public record NoticeDraft(Integer sectorId, Integer tripId, String message) {
    }

    public record Recommendation(String kind, String title, String detail, String actionLabel,
                                 List<NoticeDraft> notices) {
    }

    public record Dashboard(String terminalName, int peopleInTerminal, int trackedPassengers, int atRiskCount,
                            List<DepartureView> departures, List<PassengerRisk> atRisk, List<PlatformView> platforms,
                            List<Recommendation> recommendations, List<Notice> recentNotices) {
    }

    // line1 e line2 cabem no display LCD 16x2 da catraca
    public record GateResult(boolean ok, String ticketCode, String passengerName, String event, String message,
                             String line1, String line2) {
    }

    public record FlowResult(String sensorCode, int peopleCount, int capacity, int occupancyPct) {
    }
}
