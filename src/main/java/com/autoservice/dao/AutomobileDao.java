package com.autoservice.dao;

import com.autoservice.model.Automobile;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AutomobileDao {
    private final DatabaseManager db = DatabaseManager.getInstance();

    public List<Automobile> getAll() throws SQLException {
        List<Automobile> list = new ArrayList<>();
        String sql = """
            SELECT a.*, c.name as client_name
            FROM automobiles a
            JOIN clients c ON a.client_id = c.id
            ORDER BY a.brand, a.model
        """;
        try (Statement stmt = db.getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    public List<Automobile> getByClient(int clientId) throws SQLException {
        List<Automobile> list = new ArrayList<>();
        String sql = """
            SELECT a.*, c.name as client_name
            FROM automobiles a
            JOIN clients c ON a.client_id = c.id
            WHERE a.client_id = ?
        """;
        try (PreparedStatement ps = db.getConnection().prepareStatement(sql)) {
            ps.setInt(1, clientId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    public List<Automobile> search(String query) throws SQLException {
        List<Automobile> list = new ArrayList<>();
        String sql = """
            SELECT a.*, c.name as client_name
            FROM automobiles a
            JOIN clients c ON a.client_id = c.id
            WHERE a.brand LIKE ? OR a.model LIKE ? OR a.plate LIKE ? OR c.name LIKE ?
            ORDER BY a.brand
        """;
        try (PreparedStatement ps = db.getConnection().prepareStatement(sql)) {
            String q = "%" + query + "%";
            ps.setString(1, q); ps.setString(2, q);
            ps.setString(3, q); ps.setString(4, q);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    public void insert(Automobile a) throws SQLException {
        String sql = "INSERT INTO automobiles (client_id, brand, model, year, plate) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = db.getConnection().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, a.getClientId());
            ps.setString(2, a.getBrand());
            ps.setString(3, a.getModel());
            ps.setInt(4, a.getYear());
            ps.setString(5, a.getPlate());
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) a.setId(keys.getInt(1));
        }
    }

    public void update(Automobile a) throws SQLException {
        String sql = "UPDATE automobiles SET client_id=?, brand=?, model=?, year=?, plate=? WHERE id=?";
        try (PreparedStatement ps = db.getConnection().prepareStatement(sql)) {
            ps.setInt(1, a.getClientId());
            ps.setString(2, a.getBrand());
            ps.setString(3, a.getModel());
            ps.setInt(4, a.getYear());
            ps.setString(5, a.getPlate());
            ps.setInt(6, a.getId());
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM automobiles WHERE id=?";
        try (PreparedStatement ps = db.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    private Automobile mapRow(ResultSet rs) throws SQLException {
        return new Automobile(
                rs.getInt("id"),
                rs.getInt("client_id"),
                rs.getString("client_name"),
                rs.getString("brand"),
                rs.getString("model"),
                rs.getInt("year"),
                rs.getString("plate")
        );
    }
}
