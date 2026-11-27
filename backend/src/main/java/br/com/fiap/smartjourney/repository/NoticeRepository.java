package br.com.fiap.smartjourney.repository;

import br.com.fiap.smartjourney.config.Database;
import br.com.fiap.smartjourney.model.Notice;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class NoticeRepository {

    private static final DateTimeFormatter HOUR = DateTimeFormatter.ofPattern("HH:mm");

    // Avisos da última hora que valem para o passageiro: do terminal todo, do setor onde ele está ou da viagem dele
    public List<Notice> findForPassenger(int terminalId, Integer sectorId, int tripId) throws SQLException {
        String sql = """
                SELECT * FROM notices
                WHERE terminal_id = ?
                  AND created_at >= DATEADD(HOUR, -1, LOCALTIMESTAMP)
                  AND ((sector_id IS NULL AND trip_id IS NULL) OR sector_id = ? OR trip_id = ?)
                ORDER BY created_at DESC, id DESC
                """;
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, terminalId);
            if (sectorId == null) ps.setNull(2, Types.INTEGER); else ps.setInt(2, sectorId);
            ps.setInt(3, tripId);
            return list(ps);
        }
    }

    public List<Notice> findRecent(int terminalId) throws SQLException {
        String sql = "SELECT * FROM notices WHERE terminal_id = ? ORDER BY created_at DESC, id DESC LIMIT 20";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, terminalId);
            return list(ps);
        }
    }

    public Notice findById(int id) throws SQLException {
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT * FROM notices WHERE id = ?")) {
            ps.setInt(1, id);
            List<Notice> found = list(ps);
            return found.isEmpty() ? null : found.get(0);
        }
    }

    public int insert(int terminalId, Integer sectorId, Integer tripId, String message, Integer createdBy) throws SQLException {
        String sql = "INSERT INTO notices (terminal_id, sector_id, trip_id, message, created_by) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, terminalId);
            if (sectorId == null) ps.setNull(2, Types.INTEGER); else ps.setInt(2, sectorId);
            if (tripId == null) ps.setNull(3, Types.INTEGER); else ps.setInt(3, tripId);
            ps.setString(4, message);
            if (createdBy == null) ps.setNull(5, Types.INTEGER); else ps.setInt(5, createdBy);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                return keys.getInt(1);
            }
        }
    }

    public boolean delete(int id) throws SQLException {
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement("DELETE FROM notices WHERE id = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    private List<Notice> list(PreparedStatement ps) throws SQLException {
        List<Notice> list = new ArrayList<>();
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Notice(rs.getInt("id"), (Integer) rs.getObject("sector_id"), (Integer) rs.getObject("trip_id"),
                        rs.getString("message"), rs.getTimestamp("created_at").toLocalDateTime().format(HOUR)));
            }
        }
        return list;
    }
}
