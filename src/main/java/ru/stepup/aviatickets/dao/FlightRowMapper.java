package ru.stepup.aviatickets.dao;

import ru.stepup.aviatickets.model.*;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;

public class FlightRowMapper implements RowMapper<Flight> {
    private final DAO<Plane> planeDao;

    public FlightRowMapper(DAO<Plane> planeDao) {
        this.planeDao = planeDao;
    }

    @Override
    public Flight mapRow(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        LocalDateTime dateCreation = LocalDateTime.parse(rs.getString("date_creation"));
        Plane plane = planeDao.findById(rs.getInt("plane_id")).orElseThrow();
        String flightName = rs.getString("flight_name");
        String departureCity = rs.getString("departure_city");
        String arrivalCity = rs.getString("arrival_city");
        LocalDateTime departureTime = LocalDateTime.parse(rs.getString("departure_time"));
        LocalDateTime arrivalTime = LocalDateTime.parse(rs.getString("arrival_time"));
        int freeSeats = rs.getInt("free_seats");
        double startPrice = rs.getDouble("start_price");

        String flightType = rs.getString("flight_type");
        switch (flightType) {
            case "DOMESTIC":
                return new DomesticFlight(
                        id, dateCreation, plane, flightName, departureCity, arrivalCity,
                        departureTime, arrivalTime, freeSeats, rs.getInt("regional_code"), startPrice);
            case "INTERNATIONAL":
                return new InternationalFlight(
                        id, dateCreation, plane, flightName, departureCity, arrivalCity,
                        departureTime, arrivalTime, freeSeats, rs.getBoolean("need_visa"),
                        rs.getString("arrival_country"), startPrice);
            case "PRIVATE":
                return new PrivateFlight(
                        id, dateCreation, plane, flightName, departureCity, arrivalCity,
                        departureTime, arrivalTime, freeSeats, rs.getString("organization"), startPrice);
            default:
                return new Flight(
                        id, dateCreation, plane, flightName, departureCity, arrivalCity,
                        departureTime, arrivalTime, freeSeats, startPrice) {};
        }
    }
}