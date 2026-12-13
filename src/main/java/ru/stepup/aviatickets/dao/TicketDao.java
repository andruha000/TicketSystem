package ru.stepup.aviatickets.dao;

import ru.stepup.aviatickets.model.*;

import javax.sql.DataSource;
import java.util.List;
import java.util.Optional;

public class TicketDao extends AbstractDao<Ticket> {
    private static final String TABLE_NAME = "tickets";
    private static final String INSERT_SQL = """
        INSERT INTO tickets (passenger_id, flight_id, ticket_type, seat_number, final_price, date_creation)
        VALUES (?, ?, ?, ?, ?, ?)""";
    private static final String UPDATE_SQL = """
        UPDATE tickets SET 
            passenger_id = ?, flight_id = ?, ticket_type = ?, 
            seat_number = ?, final_price = ?, date_creation = ?
        WHERE id = ?""";
    private static final String SELECT_ALL_SQL = "SELECT * FROM " + TABLE_NAME;
    private static final String SELECT_BY_ID_SQL = "SELECT * FROM " + TABLE_NAME + " WHERE id = ?";

    public TicketDao(DataSource dataSource, DAO<Passenger> passengerDao, DAO<Flight> flightDao) {
        super(dataSource, new TicketRowMapper(passengerDao, flightDao));
    }

    @Override
    public Optional<Ticket> findById(int id) {
        return findOne(SELECT_BY_ID_SQL, id);
    }

    @Override
    public List<Ticket> findAll() {
        return findMany(SELECT_ALL_SQL);
    }

    @Override
    public int save(Ticket ticket) {
        return executeUpdate(INSERT_SQL,
                ticket.getPassenger().getId(),
                ticket.getFlight().getId(),
                getTicketType(ticket),
                ticket.getSeatNumber(),
                ticket.getFinalPrice(),
                ticket.getDateCreation().toString()
        );
    }

    @Override
    public void update(Ticket ticket) {
        executeUpdate(UPDATE_SQL,
                ticket.getPassenger().getId(),
                ticket.getFlight().getId(),
                getTicketType(ticket),
                ticket.getSeatNumber(),
                ticket.getFinalPrice(),
                ticket.getDateCreation().toString(),
                ticket.getId()
        );
    }

    @Override
    public void delete(int id) {
        executeUpdate("DELETE FROM " + TABLE_NAME + " WHERE id = ?", id);
    }

    private String getTicketType(Ticket ticket) {
        if (ticket instanceof EconomyTicket) return "ECONOMY";
        if (ticket instanceof BusinessTicket) return "BUSINESS";
        if (ticket instanceof FirstClassTicket) return "FIRST_CLASS";
        return "UNKNOWN";
    }

}