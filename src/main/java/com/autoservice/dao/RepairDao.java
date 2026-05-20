package com.autoservice.dao;

import com.autoservice.model.Repair;
import com.autoservice.model.RepairStatus;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class RepairDao {
    private final DatabaseManager db = DatabaseManager.getInstance();

    public List<Repair> getAll() throws SQLException {
        List<Repair> list = new ArrayList<>();
        String sql = """
            SELECT r.*, a.brand || ' ' || a.model || ' (' || a.plate || ')' as auto_info, c.name as client_name
            FROM repairs r
            JOIN automobiles a ON r.automobile_id = a.id
            JOIN clients c ON a.client_id = c.id
            ORDER BY r.date DESC
        """;
        try (Statement stmt = db.getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    public List<Repair> search(String query, RepairStatus statusFilter) throws SQLException {
        List<Repair> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder("""
            SELECT r.*, a.brand || ' ' || a.model || ' (' || a.plate || ')' as auto_info, c.name as client_name
            FROM repairs r
            JOIN automobiles a ON r.automobile_id = a.id
            JOIN clients c ON a.client_id = c.id
            WHERE 1=1
        """);
        if (query != null && !query.isBlank()) {
            sql.append(" AND (r.description LIKE ? OR c.name LIKE ? OR a.plate LIKE ?)");
        }
        if (statusFilter != null) {
            sql.append(" AND r.status = ?");
        }
        sql.append(" ORDER BY r.date DESC");

        try (PreparedStatement ps = db.getConnection().prepareStatement(sql.toString())) {
            int idx = 1;
            if (query != null && !query.isBlank()) {
                String q = "%" + query + "%";
                ps.setString(idx++, q);
                ps.setString(idx++, q);
                ps.setString(idx++, q);
            }
            if (statusFilter != null) {
                ps.setString(idx, statusFilter.name());
            }
            ResultSet rs = ps.executeQuery();
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    public void insert(Repair r) throws SQLException {
        String sql = "INSERT INTO repairs (automobile_id, description, status, price, date) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = db.getConnection().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, r.getAutomobileId());
            ps.setString(2, r.getDescription());
            ps.setString(3, r.getStatus().name());
            ps.setDouble(4, r.getPrice());
            ps.setString(5, r.getDate().toString());
            ps.executeUpdate();
            ResultSet keys = ps.getGeneratedKeys();
            if (keys.next()) r.setId(keys.getInt(1));
        }
    }

    public void update(Repair r) throws SQLException {
        String sql = "UPDATE repairs SET automobile_id=?, description=?, status=?, price=?, date=? WHERE id=?";
        try (PreparedStatement ps = db.getConnection().prepareStatement(sql)) {
            ps.setInt(1, r.getAutomobileId());
            ps.setString(2, r.getDescription());
            ps.setString(3, r.getStatus().name());
            ps.setDouble(4, r.getPrice());
            ps.setString(5, r.getDate().toString());
            ps.setInt(6, r.getId());
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM repairs WHERE id=?";
        try (PreparedStatement ps = db.getConnection().prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    // Raport 1: Total venituri pe client
    public List<Object[]> getRevenueByClient() throws SQLException {
        List<Object[]> list = new ArrayList<>();
        String sql = """
            SELECT c.name, COUNT(r.id) as count, SUM(r.price) as total
            FROM repairs r
            JOIN automobiles a ON r.automobile_id = a.id
            JOIN clients c ON a.client_id = c.id
            WHERE r.status = 'COMPLETED'
            GROUP BY c.id, c.name
            ORDER BY total DESC
        """;
        try (Statement stmt = db.getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new Object[]{rs.getString(1), rs.getInt(2), rs.getDouble(3)});
            }
        }
        return list;
    }

    // Raport 2: Reparatii active (PENDING + IN_PROGRESS)
    public List<Repair> getActiveRepairs() throws SQLException {
        List<Repair> list = new ArrayList<>();
        String sql = """
            SELECT r.*, a.brand || ' ' || a.model || ' (' || a.plate || ')' as auto_info, c.name as client_name
            FROM repairs r
            JOIN automobiles a ON r.automobile_id = a.id
            JOIN clients c ON a.client_id = c.id
            WHERE r.status IN ('PENDING', 'IN_PROGRESS')
            ORDER BY r.date
        """;
        try (Statement stmt = db.getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    // Raport 3: Statistici generale
    public Object[] getStats() throws SQLException {
        String sql = """
            SELECT
              COUNT(*) as total,
              SUM(CASE WHEN status='COMPLETED' THEN 1 ELSE 0 END) as completed,
              SUM(CASE WHEN status='IN_PROGRESS' THEN 1 ELSE 0 END) as inprogress,
              SUM(CASE WHEN status='PENDING' THEN 1 ELSE 0 END) as pending,
              SUM(CASE WHEN status='COMPLETED' THEN price ELSE 0 END) as revenue
            FROM repairs
        """;
        try (Statement stmt = db.getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return new Object[]{
                    rs.getInt("total"), rs.getInt("completed"),
                    rs.getInt("inprogress"), rs.getInt("pending"),
                    rs.getDouble("revenue")
                };
            }
        }
        return new Object[]{0, 0, 0, 0, 0.0};
    }

    private Repair mapRow(ResultSet rs) throws SQLException {
        return new Repair(
                rs.getInt("id"),
                rs.getInt("automobile_id"),
                rs.getString("auto_info"),
                rs.getString("client_name"),
                rs.getString("description"),
                RepairStatus.valueOf(rs.getString("status")),
                rs.getDouble("price"),
                LocalDate.parse(rs.getString("date"))
        );
    }
}
