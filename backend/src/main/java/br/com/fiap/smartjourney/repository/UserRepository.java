package br.com.fiap.smartjourney.repository;

import br.com.fiap.smartjourney.config.Database;
import br.com.fiap.smartjourney.model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UserRepository {

    public User findByEmail(String email) throws SQLException {
        String sql = "SELECT * FROM users WHERE email = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? new User(rs.getInt("id"), rs.getString("name"), rs.getString("email"),
                        rs.getString("password_hash"), rs.getString("role")) : null;
            }
        }
    }
}
