package br.com.fiap.smartjourney.repository;

import br.com.fiap.smartjourney.config.Database;
import br.com.fiap.smartjourney.model.Sensor;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class SensorRepository {

    public Sensor findByCode(String code) throws SQLException {
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT * FROM sensors WHERE code = ?")) {
            ps.setString(1, code);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? new Sensor(rs.getInt("id"), rs.getString("code"), rs.getString("sensor_type"),
                        (Integer) rs.getObject("sector_id"), (Integer) rs.getObject("platform_id"),
                        rs.getBoolean("active")) : null;
            }
        }
    }

    public void insertReading(int sensorId, int peopleCount) throws SQLException {
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement("INSERT INTO flow_readings (sensor_id, people_count) VALUES (?, ?)")) {
            ps.setInt(1, sensorId);
            ps.setInt(2, peopleCount);
            ps.executeUpdate();
        }
    }

    public void insertGateEvent(int sensorId, int ticketId) throws SQLException {
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement("INSERT INTO gate_events (sensor_id, ticket_id) VALUES (?, ?)")) {
            ps.setInt(1, sensorId);
            ps.setInt(2, ticketId);
            ps.executeUpdate();
        }
    }
}
