package com.jobapp.dao;

import com.jobapp.database.DatabaseConnexion;
import com.jobapp.model.Offre;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class OffreDAO {

    public void add(Offre offre) throws SQLException {
        String sql = "INSERT INTO offres (titre, description, ville, salaire, contact_recruteur, competences) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnexion.getInstance();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, offre.getTitre());
            stmt.setString(2, offre.getDescription());
            stmt.setString(3, offre.getVille());
            stmt.setDouble(4, offre.getSalaire());
            stmt.setString(5, offre.getContactRecruteur());
            stmt.setString(6, offre.getCompetences());
            stmt.executeUpdate();
        }
    }

    public void update(Offre offre) throws SQLException {
        String sql = "UPDATE offres SET titre=?, description=?, ville=?, salaire=?, contact_recruteur=?, competences=? WHERE id=?";
        try (Connection conn = DatabaseConnexion.getInstance();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, offre.getTitre());
            stmt.setString(2, offre.getDescription());
            stmt.setString(3, offre.getVille());
            stmt.setDouble(4, offre.getSalaire());
            stmt.setString(5, offre.getContactRecruteur());
            stmt.setString(6, offre.getCompetences());
            stmt.setInt(7, offre.getId());
            stmt.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM offres WHERE id=?";
        try (Connection conn = DatabaseConnexion.getInstance();
                PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        }
    }

    public List<Offre> getAll() throws SQLException {
        List<Offre> list = new ArrayList<>();
        String sql = "SELECT * FROM offres";
        try (Connection conn = DatabaseConnexion.getInstance();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Offre(
                        rs.getInt("id"),
                        rs.getString("titre"),
                        rs.getString("description"),
                        rs.getString("ville"),
                        rs.getDouble("salaire"),
                        rs.getString("contact_recruteur"),
                        rs.getString("competences")));
            }
        }
        return list;
    }

    public java.util.Map<String, Integer> getOffreCountsByCity() throws SQLException {
        java.util.Map<String, Integer> stats = new java.util.HashMap<>();
        String sql = "SELECT ville, COUNT(*) as count FROM offres GROUP BY ville";
        try (Connection conn = DatabaseConnexion.getInstance();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                stats.put(rs.getString("ville"), rs.getInt("count"));
            }
        }
        return stats;
    }
}
