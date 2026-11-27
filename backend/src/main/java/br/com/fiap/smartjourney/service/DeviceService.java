package br.com.fiap.smartjourney.service;

import br.com.fiap.smartjourney.dto.Requests;
import br.com.fiap.smartjourney.dto.Responses.FlowResult;
import br.com.fiap.smartjourney.dto.Responses.GateResult;
import br.com.fiap.smartjourney.exception.ApiException;
import br.com.fiap.smartjourney.model.Position;
import br.com.fiap.smartjourney.model.Sensor;
import br.com.fiap.smartjourney.model.Ticket;
import br.com.fiap.smartjourney.model.Trip;
import br.com.fiap.smartjourney.repository.PositionRepository;
import br.com.fiap.smartjourney.repository.SensorRepository;
import br.com.fiap.smartjourney.repository.TicketRepository;
import br.com.fiap.smartjourney.repository.TripRepository;

import java.sql.SQLException;

// Eventos que chegam dos equipamentos do terminal
public class DeviceService {

    private final SensorRepository sensorRepository = new SensorRepository();
    private final TicketRepository ticketRepository = new TicketRepository();
    private final TripRepository tripRepository = new TripRepository();
    private final PositionRepository positionRepository = new PositionRepository();
    private final TerminalService terminalService = new TerminalService();

    // Catraca da entrada ("Chegou") ou leitor de QR Code da plataforma ("Confirma")
    public GateResult gateEvent(Requests.GateEvent req) throws SQLException {
        Validation.requireNotNull(req, "body");
        Sensor sensor = activeSensor(Validation.requireText(req.sensorCode, "sensorCode", 3, 20));
        String code = Validation.requireText(req.ticketCode, "ticketCode", 3, 20).toUpperCase();

        Ticket ticket = ticketRepository.findByCode(code);
        if (ticket == null) {
            return reject(code, null, "NOT_FOUND", "Passagem não encontrada");
        }
        Trip trip = tripRepository.findById(ticket.tripId());
        String firstName = ticket.passengerName().split(" ")[0];

        if (sensor.sensorType().equals("ENTRY_GATE")) {
            if (!ticket.isBoarded()) {
                positionRepository.save(new Position(ticket.id(), true, sensor.sectorId(), null, "GATE"));
            }
            sensorRepository.insertGateEvent(sensor.id(), ticket.id());
            return new GateResult(true, code, ticket.passengerName(), "ENTRY",
                    "Bem-vindo(a), " + firstName + "! Embarque na plataforma " + trip.platformNumber()
                            + ", saída às " + trip.departureTime() + ".");
        }
        if (sensor.sensorType().equals("BOARDING_GATE")) {
            if (ticket.isBoarded()) {
                return reject(code, ticket.passengerName(), "ALREADY_USED", "Passagem já utilizada");
            }
            if (trip.platformId() != sensor.platformId()) {
                return reject(code, ticket.passengerName(), "WRONG_PLATFORM",
                        "Plataforma errada: o embarque é na plataforma " + trip.platformNumber());
            }
            if (ContextEngine.minutesLeft(trip, java.time.LocalDateTime.now()) <= 0) {
                return reject(code, ticket.passengerName(), "DEPARTED", "Este ônibus já partiu");
            }
            ticketRepository.markBoarded(ticket.id());
            sensorRepository.insertGateEvent(sensor.id(), ticket.id());
            return new GateResult(true, code, ticket.passengerName(), "BOARDED",
                    "Embarque confirmado. Poltrona " + ticket.seat() + ". Boa viagem, " + firstName + "!");
        }
        throw ApiException.badRequest("O sensor " + sensor.code() + " não é uma catraca nem um leitor de embarque");
    }

    // Contador de pessoas de um setor ou plataforma
    public FlowResult flowReading(Requests.FlowReading req) throws SQLException {
        Validation.requireNotNull(req, "body");
        Sensor sensor = activeSensor(Validation.requireText(req.sensorCode, "sensorCode", 3, 20));
        int count = Validation.requireNotNull(req.peopleCount, "peopleCount");
        if (count < 0 || count > 2000) {
            throw ApiException.badRequest("O campo peopleCount deve estar entre 0 e 2000");
        }
        if (!sensor.sensorType().equals("PEOPLE_COUNTER")) {
            throw ApiException.badRequest("O sensor " + sensor.code() + " não é um contador de pessoas");
        }
        sensorRepository.insertReading(sensor.id(), count);
        TerminalSnapshot t = terminalService.snapshot();
        int capacity = sensor.sectorId() != null ? t.sector(sensor.sectorId()).capacity()
                : t.platform(sensor.platformId()).capacity();
        return new FlowResult(sensor.code(), count, capacity, (int) Math.round(100.0 * count / capacity));
    }

    private Sensor activeSensor(String code) throws SQLException {
        Sensor sensor = sensorRepository.findByCode(code);
        if (sensor == null) {
            throw ApiException.notFound("Sensor não encontrado: " + code);
        }
        if (!sensor.active()) {
            throw ApiException.forbidden("Sensor desativado: " + code);
        }
        return sensor;
    }

    private static GateResult reject(String code, String name, String event, String message) {
        return new GateResult(false, code, name, event, message);
    }
}
