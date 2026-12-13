package ru.stepup.aviatickets.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnector {
    private static final String DB_URL = "jdbc:sqlite:aviatickets.db";



    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL);
    }

    public static void initialize() throws SQLException {
        try (Connection conn = getConnection()) {
            conn.createStatement().execute("""
            CREATE TABLE IF NOT EXISTS planes (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                plane_name TEXT,
                release_year INTEGER,
                place_count INTEGER,
                max_flight_time REAL,
                plane_type TEXT,
                date_creation TEXT
            )
            """);

            conn.createStatement().execute("""
            CREATE TABLE IF NOT EXISTS passengers (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                full_name TEXT,
                passport_number INTEGER,
                birth_date TEXT,
                gender TEXT,
                phone_number TEXT,
                baggage_weight REAL,
                date_creation TEXT
            )
            """);

            conn.createStatement().execute("""
            CREATE TABLE IF NOT EXISTS flights (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                plane_id INTEGER,
                flight_type TEXT,
                flight_name TEXT,
                departure_city TEXT,
                arrival_city TEXT,
                departure_time TEXT,
                arrival_time TEXT,
                free_seats INTEGER,
                start_price REAL,
                regional_code INTEGER,
                arrival_country TEXT,
                need_visa INTEGER,
                organization TEXT,
                date_creation TEXT,
                FOREIGN KEY (plane_id) REFERENCES planes(id)
            )
            """);

            conn.createStatement().execute("""
            CREATE TABLE IF NOT EXISTS tickets (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                passenger_id INTEGER,
                flight_id INTEGER,
                ticket_type TEXT,
                seat_number TEXT,
                final_price REAL,
                date_creation TEXT,
                FOREIGN KEY (passenger_id) REFERENCES passengers(id),
                FOREIGN KEY (flight_id) REFERENCES flights(id)
            )
            """);
        }
    }
}