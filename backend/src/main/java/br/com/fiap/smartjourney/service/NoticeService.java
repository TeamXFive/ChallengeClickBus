package br.com.fiap.smartjourney.service;

import br.com.fiap.smartjourney.dto.Requests;
import br.com.fiap.smartjourney.exception.ApiException;
import br.com.fiap.smartjourney.model.Notice;
import br.com.fiap.smartjourney.model.User;
import br.com.fiap.smartjourney.repository.NoticeRepository;
import br.com.fiap.smartjourney.repository.TripRepository;

import java.sql.SQLException;
import java.util.List;

public class NoticeService {

    private final NoticeRepository noticeRepository = new NoticeRepository();
    private final TripRepository tripRepository = new TripRepository();
    private final TerminalService terminalService = new TerminalService();

    public List<Notice> recent() throws SQLException {
        return noticeRepository.findRecent(TerminalService.TERMINAL_ID);
    }

    public Notice create(Requests.NewNotice req, User operator) throws SQLException {
        Validation.requireNotNull(req, "body");
        String message = Validation.requireText(req.message, "message", 5, 200);
        if (req.sectorId != null && terminalService.snapshot().sector(req.sectorId) == null) {
            throw ApiException.badRequest("Setor não encontrado");
        }
        if (req.tripId != null && tripRepository.findById(req.tripId) == null) {
            throw ApiException.badRequest("Viagem não encontrada");
        }
        int id = noticeRepository.insert(TerminalService.TERMINAL_ID, req.sectorId, req.tripId, message, operator.id());
        return noticeRepository.findById(id);
    }

    public void delete(int id) throws SQLException {
        if (!noticeRepository.delete(id)) {
            throw ApiException.notFound("Aviso não encontrado");
        }
    }
}
