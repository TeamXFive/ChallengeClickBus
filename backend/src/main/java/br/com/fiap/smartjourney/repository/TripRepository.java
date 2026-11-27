package br.com.fiap.smartjourney.repository;

import br.com.fiap.smartjourney.config.Database;
import br.com.fiap.smartjourney.model.Trip;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class TripRepository {

    private static final String SELECT = """
            SELECT t.*, p.number AS platform_number
            FROM trips t JOIN platforms p ON p.id = t.platform_id
            """;

    public Trip findById(int id) throws SQLException {
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT + " WHERE t.id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    // Viagens que ainda não saíram (com uma margem para mostrar quem acabou de perder o ônibus)
    public List<Trip> findUpcoming(int terminalId) throws SQLException {
        String sql = SELECT + """
                 WHERE t.terminal_id = ?
                   AND DATEADD(MINUTE, t.delay_minutes, t.departure_at) >= DATEADD(MINUTE, -5, LOCALTIMESTAMP)
                 ORDER BY DATEADD(MINUTE, t.delay_minutes, t.departure_at)
                """;
        List<Trip> list = new ArrayList<>();
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, terminalId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(map(rs));
                }
            }
        }
        return list;
    }

    public void update(int id, int platformId, int delayMinutes) throws SQLException {
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement("UPDATE trips SET platform_id = ?, delay_minutes = ? WHERE id = ?")) {
            ps.setInt(1, platformId);
            ps.setInt(2, delayMinutes);
            ps.setInt(3, id);
            ps.executeUpdate();
        }
    }

    private Trip map(ResultSet rs) throws SQLException {
        return new Trip(rs.getInt("id"), rs.getString("company"), rs.getString("origin"), rs.getString("destination"),
                rs.getTimestamp("departure_at").toLocalDateTime(), rs.getInt("delay_minutes"),
                rs.getInt("platform_id"), rs.getInt("platform_number"));
    }
}
