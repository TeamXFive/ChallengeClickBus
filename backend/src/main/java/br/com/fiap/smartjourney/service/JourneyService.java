package br.com.fiap.smartjourney.service;

import br.com.fiap.smartjourney.dto.Requests;
import br.com.fiap.smartjourney.dto.Responses.Journey;
import br.com.fiap.smartjourney.dto.Responses.PositionView;
import br.com.fiap.smartjourney.exception.ApiException;
import br.com.fiap.smartjourney.model.Position;
import br.com.fiap.smartjourney.model.Ticket;
import br.com.fiap.smartjourney.model.Trip;
import br.com.fiap.smartjourney.model.User;
import br.com.fiap.smartjourney.repository.NoticeRepository;
import br.com.fiap.smartjourney.repository.PositionRepository;
import br.com.fiap.smartjourney.repository.TicketRepository;
import br.com.fiap.smartjourney.repository.TripRepository;

import java.sql.SQLException;
import java.time.LocalDateTime;

// A jornada do passageiro: viagem, onde ele está, risco, rota e avisos
public class JourneyService {

    private final TicketRepository ticketRepository = new TicketRepository();
    private final TripRepository tripRepository = new TripRepository();
    private final PositionRepository positionRepository = new PositionRepository();
    private final NoticeRepository noticeRepository = new NoticeRepository();
    private final TerminalService terminalService = new TerminalService();

    public Journey journey(User user) throws SQLException {
        Ticket ticket = nextTicket(user);
        Trip trip = tripRepository.findById(ticket.tripId());
        Position position = positionRepository.findByTicket(ticket.id());
        TerminalSnapshot terminal = terminalService.snapshot();
        LocalDateTime now = LocalDateTime.now();

        ContextEngine.Assessment a = ContextEngine.assess(ticket, trip, position, terminal, now);
        boolean boardingOpen = a.minutesLeft() > 0 && a.minutesLeft() <= ContextEngine.BOARDING_OPENS_MINUTES;
        Integer sectorId = position != null && position.inTerminal() ? position.sectorId() : null;

        return new Journey(ticket.code(), ticket.seat(), ticket.status(), ticket.passengerName(), a.trip(),
                boardingOpen, positionView(position, terminal), a.risk(), a.route(),
                noticeRepository.findForPassenger(TerminalService.TERMINAL_ID, sectorId, trip.id()));
    }

    // Localização do GPS enviada pelo app: a API decide se o passageiro está fora do terminal ou em qual setor
    public Journey updatePosition(User user, Requests.PositionUpdate req) throws SQLException {
        Validation.requireNotNull(req, "body");
        double latitude = Validation.requireNotNull(req.latitude, "latitude");
        double longitude = Validation.requireNotNull(req.longitude, "longitude");
        if (latitude < -90 || latitude > 90 || longitude < -180 || longitude > 180) {
            throw ApiException.badRequest("Coordenadas inválidas");
        }
        Ticket ticket = nextTicket(user);
        if (ticket.isBoarded()) {
            throw new ApiException(409, "Você já embarcou");
        }
        positionRepository.save(Locator.locate(terminalService.snapshot(), ticket.id(), latitude, longitude));
        return journey(user);
    }

    private Ticket nextTicket(User user) throws SQLException {
        Ticket ticket = ticketRepository.findNextForUser(user.id());
        if (ticket == null) {
            throw ApiException.notFound("Você não tem viagem marcada para hoje");
        }
        return ticket;
    }

    static PositionView positionView(Position p, TerminalSnapshot terminal) {
        if (p == null) {
            return null;
        }
        String sectorName = p.inTerminal() ? terminal.sector(p.sectorId()).label() : null;
        return new PositionView(p.inTerminal(), p.sectorId(), sectorName, p.distanceToTerminalM(), p.source());
    }
}
