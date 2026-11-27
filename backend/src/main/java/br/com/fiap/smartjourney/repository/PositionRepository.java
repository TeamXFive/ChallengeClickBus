package br.com.fiap.smartjourney.repository;

import br.com.fiap.smartjourney.config.Database;
import br.com.fiap.smartjourney.model.Position;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.HashMap;
import java.util.Map;

public class PositionRepository {

    public Position findByTicket(int ticketId) throws SQLException {
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT * FROM passenger_positions WHERE ticket_id = ?")) {
            ps.setInt(1, ticketId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? map(rs) : null;
            }
        }
    }

    public Map<Integer, Position> findAll() throws SQLException {
        Map<Integer, Position> map = new HashMap<>();
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT * FROM passenger_positions");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Position p = map(rs);
                map.put(p.ticketId(), p);
            }
        }
        return map;
    }

    // MERGE: cria a posição na primeira vez e atualiza nas seguintes
    public void save(Position p) throws SQLException {
        String sql = """
                MERGE INTO passenger_positions (ticket_id, in_terminal, sector_id, distance_to_terminal_m, source, updated_at)
                KEY (ticket_id) VALUES (?, ?, ?, ?, ?, LOCALTIMESTAMP)
                """;
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, p.ticketId());
            ps.setBoolean(2, p.inTerminal());
            if (p.sectorId() == null) ps.setNull(3, Types.INTEGER); else ps.setInt(3, p.sectorId());
            if (p.distanceToTerminalM() == null) ps.setNull(4, Types.INTEGER); else ps.setInt(4, p.distanceToTerminalM());
            ps.setString(5, p.source());
            ps.executeUpdate();
        }
    }

    private Position map(ResultSet rs) throws SQLException {
        return new Position(rs.getInt("ticket_id"), rs.getBoolean("in_terminal"),
                (Integer) rs.getObject("sector_id"), (Integer) rs.getObject("distance_to_terminal_m"),
                rs.getString("source"));
    }
}
