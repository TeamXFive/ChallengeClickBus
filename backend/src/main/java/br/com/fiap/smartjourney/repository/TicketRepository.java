package br.com.fiap.smartjourney.repository;

import br.com.fiap.smartjourney.config.Database;
import br.com.fiap.smartjourney.model.Ticket;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class TicketRepository {

    private static final String SELECT = """
            SELECT k.*, u.name AS passenger_name
            FROM tickets k JOIN users u ON u.id = k.user_id
            """;

    public Ticket findByCode(String code) throws SQLException {
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT + " WHERE k.code = ?")) {
            ps.setString(1, code);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    // Passagem do passageiro para a próxima viagem que ainda não saiu (ou acabou de sair)
    public Ticket findNextForUser(int userId) throws SQLException {
        String sql = SELECT + """
                 JOIN trips t ON t.id = k.trip_id
                 WHERE k.user_id = ?
                   AND DATEADD(MINUTE, t.delay_minutes, t.departure_at) >= DATEADD(MINUTE, -30, LOCALTIMESTAMP)
                 ORDER BY DATEADD(MINUTE, t.delay_minutes, t.departure_at)
                 LIMIT 1
                """;
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public List<Ticket> findByTrip(int tripId) throws SQLException {
        List<Ticket> list = new ArrayList<>();
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(SELECT + " WHERE k.trip_id = ? ORDER BY u.name")) {
            ps.setInt(1, tripId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(map(rs));
                }
            }
        }
        return list;
    }

    public void markBoarded(int ticketId) throws SQLException {
        String sql = "UPDATE tickets SET status = 'BOARDED', boarded_at = LOCALTIMESTAMP WHERE id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, ticketId);
            ps.executeUpdate();
        }
    }

    private Ticket map(ResultSet rs) throws SQLException {
        return new Ticket(rs.getInt("id"), rs.getString("code"), rs.getInt("user_id"), rs.getString("passenger_name"),
                rs.getInt("trip_id"), rs.getInt("seat"), rs.getString("status"));
    }
}
