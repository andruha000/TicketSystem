package ru.stepup.aviatickets.dao;

import ru.stepup.aviatickets.model.*;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;

public class TicketRowMapper implements RowMapper<Ticket> {
    private final DAO<Passenger> passengerDao;
    private final DAO<Flight> flightDao;

    public TicketRowMapper(DAO<Passenger> passengerDao, DAO<Flight> flightDao) {
        this.passengerDao = passengerDao;
        this.flightDao = flightDao;
    }

    @Override
    public Ticket mapRow(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        LocalDateTime dateCreation = LocalDateTime.parse(rs.getString("date_creation"));
        Passenger passenger = passengerDao.findById(rs.getInt("passenger_id")).orElseThrow();
        Flight flight = flightDao.findById(rs.getInt("flight_id")).orElseThrow();
        String seatNumber = rs.getString("seat_number");
        double finalPrice = rs.getDouble("final_price");

        String ticketType = rs.getString("ticket_type");
        return switch (ticketType) {
            case "ECONOMY" -> new EconomyTicket(id, dateCreation, passenger, flight, seatNumber, finalPrice);
            case "BUSINESS" -> new BusinessTicket(id, dateCreation, passenger, flight, seatNumber, finalPrice);
            case "FIRST_CLASS" -> new FirstClassTicket(id, dateCreation, passenger, flight, seatNumber, finalPrice);
            default -> throw new IllegalStateException("Неизвестный тип: " + ticketType);
        };
    }
}