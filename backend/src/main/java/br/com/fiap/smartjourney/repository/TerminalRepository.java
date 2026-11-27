package br.com.fiap.smartjourney.repository;

import br.com.fiap.smartjourney.config.Database;
import br.com.fiap.smartjourney.model.Platform;
import br.com.fiap.smartjourney.model.Sector;
import br.com.fiap.smartjourney.model.SectorLink;
import br.com.fiap.smartjourney.model.Terminal;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Planta do terminal (setores, caminhos e plataformas) e lotação medida pelos contadores
public class TerminalRepository {

    public Terminal findTerminal(int id) throws SQLException {
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT * FROM terminals WHERE id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? new Terminal(rs.getInt("id"), rs.getString("name"), rs.getString("city"),
                        rs.getString("state"), rs.getDouble("latitude"), rs.getDouble("longitude"),
                        rs.getInt("radius_m")) : null;
            }
        }
    }

    public List<Sector> findSectors(int terminalId) throws SQLException {
        List<Sector> list = new ArrayList<>();
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT * FROM sectors WHERE terminal_id = ? ORDER BY code")) {
            ps.setInt(1, terminalId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Sector(rs.getInt("id"), rs.getString("code"), rs.getString("name"),
                            rs.getInt("capacity"), rs.getBoolean("is_entrance"), rs.getInt("map_x"), rs.getInt("map_y"),
                            rs.getDouble("latitude"), rs.getDouble("longitude")));
                }
            }
        }
        return list;
    }

    public List<SectorLink> findLinks(int terminalId) throws SQLException {
        String sql = "SELECT l.* FROM sector_links l JOIN sectors s ON s.id = l.from_sector_id WHERE s.terminal_id = ?";
        List<SectorLink> list = new ArrayList<>();
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, terminalId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new SectorLink(rs.getInt("from_sector_id"), rs.getInt("to_sector_id"), rs.getInt("distance_m")));
                }
            }
        }
        return list;
    }

    public List<Platform> findPlatforms(int terminalId) throws SQLException {
        List<Platform> list = new ArrayList<>();
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT * FROM platforms WHERE terminal_id = ? ORDER BY number")) {
            ps.setInt(1, terminalId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Platform(rs.getInt("id"), rs.getInt("number"), rs.getInt("sector_id"),
                            rs.getInt("distance_from_sector_m"), rs.getInt("capacity"), rs.getInt("map_x"), rs.getInt("map_y")));
                }
            }
        }
        return list;
    }

    // Última contagem de cada contador de pessoas, por setor ou plataforma.
    // Chaves: "S<id>" para setores e "P<id>" para plataformas.
    public Map<String, Integer> findLatestCounts() throws SQLException {
        String sql = """
                SELECT s.sector_id, s.platform_id, r.people_count
                FROM sensors s
                JOIN flow_readings r ON r.sensor_id = s.id
                WHERE s.sensor_type = 'PEOPLE_COUNTER' AND s.active = TRUE
                  AND r.id = (SELECT MAX(r2.id) FROM flow_readings r2 WHERE r2.sensor_id = s.id)
                """;
        Map<String, Integer> counts = new HashMap<>();
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Integer sectorId = (Integer) rs.getObject("sector_id");
                String key = sectorId != null ? "S" + sectorId : "P" + rs.getInt("platform_id");
                counts.put(key, rs.getInt("people_count"));
            }
        }
        return counts;
    }
}
