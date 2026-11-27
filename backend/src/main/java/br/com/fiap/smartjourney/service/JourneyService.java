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

    // Localização enviada pelo app: um setor dentro do terminal ou a distância até ele
    public Journey updatePosition(User user, Requests.PositionUpdate req) throws SQLException {
        Validation.requireNotNull(req, "body");
        boolean inTerminal = Validation.requireNotNull(req.inTerminal, "inTerminal");
        Ticket ticket = nextTicket(user);
        if (ticket.isBoarded()) {
            throw new ApiException(409, "Você já embarcou");
        }
        Position position;
        if (inTerminal) {
            int sectorId = Validation.requireNotNull(req.sectorId, "sectorId");
            if (terminalService.snapshot().sector(sectorId) == null) {
                throw ApiException.badRequest("Setor não encontrado");
            }
            position = new Position(ticket.id(), true, sectorId, null, "APP");
        } else {
            int distance = Validation.requireNotNull(req.distanceToTerminalM, "distanceToTerminalM");
            if (distance < 0 || distance > 50000) {
                throw ApiException.badRequest("A distância até o terminal deve estar entre 0 e 50.000 m");
            }
            position = new Position(ticket.id(), false, null, distance, "APP");
        }
        positionRepository.save(position);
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
