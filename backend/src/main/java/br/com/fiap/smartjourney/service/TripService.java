package br.com.fiap.smartjourney.service;

import br.com.fiap.smartjourney.dto.Requests;
import br.com.fiap.smartjourney.dto.Responses.TripView;
import br.com.fiap.smartjourney.exception.ApiException;
import br.com.fiap.smartjourney.model.Platform;
import br.com.fiap.smartjourney.model.Trip;
import br.com.fiap.smartjourney.model.User;
import br.com.fiap.smartjourney.repository.NoticeRepository;
import br.com.fiap.smartjourney.repository.TripRepository;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

public class TripService {

    private final TripRepository tripRepository = new TripRepository();
    private final NoticeRepository noticeRepository = new NoticeRepository();
    private final TerminalService terminalService = new TerminalService();

    public List<TripView> upcoming() throws SQLException {
        LocalDateTime now = LocalDateTime.now();
        return tripRepository.findUpcoming(TerminalService.TERMINAL_ID).stream()
                .map(t -> ContextEngine.tripView(t, now)).toList();
    }

    // Mudança de última hora (plataforma ou atraso). Os passageiros da viagem recebem o aviso na hora.
    public TripView update(int id, Requests.TripUpdate req, User operator) throws SQLException {
        Validation.requireNotNull(req, "body");
        Trip trip = tripRepository.findById(id);
        if (trip == null) {
            throw ApiException.notFound("Viagem não encontrada");
        }
        int platformId = req.platformId != null ? req.platformId : trip.platformId();
        int delay = req.delayMinutes != null ? req.delayMinutes : trip.delayMinutes();
        Platform platform = terminalService.snapshot().platform(platformId);
        if (platform == null) {
            throw ApiException.badRequest("Plataforma não encontrada");
        }
        if (delay < 0 || delay > 300) {
            throw ApiException.badRequest("O atraso deve estar entre 0 e 300 minutos");
        }
        tripRepository.update(id, platformId, delay);
        Trip updated = tripRepository.findById(id);

        if (platformId != trip.platformId()) {
            noticeRepository.insert(TerminalService.TERMINAL_ID, null, id,
                    "Mudança de plataforma: seu ônibus para " + trip.destination() + " agora sai da plataforma "
                            + platform.number() + ".", operator.id());
        }
        if (delay != trip.delayMinutes()) {
            noticeRepository.insert(TerminalService.TERMINAL_ID, null, id,
                    "Ônibus para " + trip.destination() + " com novo horário: saída às " + updated.departureTime() + ".",
                    operator.id());
        }
        return ContextEngine.tripView(updated, LocalDateTime.now());
    }
}
