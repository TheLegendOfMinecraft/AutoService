package com.autoservice.dao;

import java.sql.*;

public class DatabaseManager {
    private static final String DB_URL = "jdbc:sqlite:autoservice.db";
    private static DatabaseManager instance;
    private Connection connection;

    private DatabaseManager() {}

    public static DatabaseManager getInstance() {
        if (instance == null) {
            instance = new DatabaseManager();
        }
        return instance;
    }

    public Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            connection = DriverManager.getConnection(DB_URL);
            connection.createStatement().execute("PRAGMA foreign_keys = ON");
        }
        return connection;
    }

    public void initDatabase() throws SQLException {
        Connection conn = getConnection();
        Statement stmt = conn.createStatement();

        stmt.execute("""
            CREATE TABLE IF NOT EXISTS clients (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL,
                phone TEXT NOT NULL,
                email TEXT NOT NULL
            )
        """);

        stmt.execute("""
            CREATE TABLE IF NOT EXISTS automobiles (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                client_id INTEGER NOT NULL,
                brand TEXT NOT NULL,
                model TEXT NOT NULL,
                year INTEGER NOT NULL,
                plate TEXT NOT NULL,
                FOREIGN KEY (client_id) REFERENCES clients(id) ON DELETE CASCADE
            )
        """);

        stmt.execute("""
            CREATE TABLE IF NOT EXISTS repairs (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                automobile_id INTEGER NOT NULL,
                description TEXT NOT NULL,
                status TEXT NOT NULL,
                price REAL NOT NULL,
                date TEXT NOT NULL,
                FOREIGN KEY (automobile_id) REFERENCES automobiles(id) ON DELETE CASCADE
            )
        """);

        // Date de test daca tabelele sunt goale
        ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM clients");
        if (rs.next() && rs.getInt(1) == 0) {
            insertSampleData(conn);
        }
    }

    private void insertSampleData(Connection conn) throws SQLException {
        conn.createStatement().execute("""
            INSERT INTO clients (name, phone, email) VALUES
            ('Ion Popescu', '069123456', 'ion.popescu@mail.com'),
            ('Maria Ionescu', '079234567', 'maria.ionescu@mail.com'),
            ('Alexandru Rusu', '060345678', 'alex.rusu@mail.com')
        """);

        conn.createStatement().execute("""
            INSERT INTO automobiles (client_id, brand, model, year, plate) VALUES
            (1, 'Toyota', 'Corolla', 2018, 'ABC123'),
            (1, 'BMW', '320d', 2020, 'XYZ456'),
            (2, 'Volkswagen', 'Passat', 2019, 'DEF789'),
            (3, 'Ford', 'Focus', 2017, 'GHI012')
        """);

        conn.createStatement().execute("""
            INSERT INTO repairs (automobile_id, description, status, price, date) VALUES
            (1, 'Schimb ulei si filtre', 'COMPLETED', 350.0, '2024-01-15'),
            (1, 'Reparatie frana', 'IN_PROGRESS', 800.0, '2024-03-10'),
            (2, 'Diagnosticare motor', 'PENDING', 200.0, '2024-03-20'),
            (3, 'Schimb anvelope', 'COMPLETED', 600.0, '2024-02-05'),
            (4, 'Reparatie suspensie', 'IN_PROGRESS', 1200.0, '2024-03-18')
        """);
    }

    public void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
