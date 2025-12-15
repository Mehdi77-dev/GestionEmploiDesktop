package com.jobapp.dao;

import com.jobapp.database.DatabaseConnexion;
import com.jobapp.model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class UserDAO {

    public boolean register(User user) throws SQLException {
        String sql = "INSERT INTO users (nom, prenom, sexe, poste, email, password) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnexion.getInstance();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, user.getNom());
            stmt.setString(2, user.getPrenom());
            stmt.setString(3, user.getSexe());
            stmt.setString(4, user.getPoste());
            stmt.setString(5, user.getEmail());
            stmt.setString(6, user.getPassword());
            return stmt.executeUpdate() > 0;
        }
    }

    public User login(String email, String password) throws SQLException {
        String sql = "SELECT * FROM users WHERE email = ? AND password = ?";
        try (Connection conn = DatabaseConnexion.getInstance();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, email);
            stmt.setString(2, password);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                User user = new User();
                user.setId(rs.getInt("id"));
                user.setNom(rs.getString("nom"));
                user.setPrenom(rs.getString("prenom"));
                user.setSexe(rs.getString("sexe"));
                user.setPoste(rs.getString("poste"));
                user.setEmail(rs.getString("email"));
                user.setPassword(rs.getString("password"));
                // Handle potential null or missing column gracefully if user hasn't updated DB
                // yet
                try {
                    user.setPhotoPath(rs.getString("photo_path"));
                } catch (SQLException e) {
                    // Column might not exist yet, ignore
                    System.err.println("Database column photo_path not found: " + e.getMessage());
                }
                return user;
            }
        }
        return null;
    }

    public boolean updateUser(User user) throws SQLException {
        String sql = "UPDATE users SET nom = ?, prenom = ?, email = ?, password = ?, photo_path = ? WHERE id = ?";
        try (Connection conn = DatabaseConnexion.getInstance();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, user.getNom());
            stmt.setString(2, user.getPrenom());
            stmt.setString(3, user.getEmail());
            stmt.setString(4, user.getPassword());
            stmt.setString(5, user.getPhotoPath());
            stmt.setInt(6, user.getId());
            return stmt.executeUpdate() > 0;
        }
    }

    public boolean updatePhoto(int userId, String photoPath) throws SQLException {
        String sql = "UPDATE users SET photo_path = ? WHERE id = ?";
        try (Connection conn = DatabaseConnexion.getInstance();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, photoPath);
            stmt.setInt(2, userId);
            return stmt.executeUpdate() > 0;
        }
    }
}
