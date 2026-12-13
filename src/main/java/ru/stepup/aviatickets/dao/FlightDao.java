package ru.stepup.aviatickets.dao;

import ru.stepup.aviatickets.model.*;

import javax.sql.DataSource;
import java.util.List;
import java.util.Optional;

public class FlightDao extends AbstractDao<Flight> {
    private static final String TABLE_NAME = "flights";
    private static final String INSERT_SQL = """
        INSERT INTO flights (plane_id, flight_type, flight_name, departure_city, arrival_city, 
        departure_time, arrival_time, free_seats, start_price, regional_code, arrival_country, 
        need_visa, organization, date_creation)
        VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)""";
    private static final String UPDATE_SQL = """
        UPDATE flights SET 
            plane_id = ?, flight_type = ?, flight_name = ?, departure_city = ?, arrival_city = ?,
            departure_time = ?, arrival_time = ?, free_seats = ?, start_price = ?, regional_code = ?,
            arrival_country = ?, need_visa = ?, organization = ?, date_creation = ?
        WHERE id = ?""";
    private static final String SELECT_ALL_SQL = "SELECT * FROM " + TABLE_NAME;
    private static final String SELECT_BY_ID_SQL = "SELECT * FROM " + TABLE_NAME + " WHERE id = ?";

    public FlightDao(DataSource dataSource, DAO<Plane> planeDao) {
        super(dataSource, new FlightRowMapper(planeDao));
    }

    @Override
    public Optional<Flight> findById(int id) {
        return findOne(SELECT_BY_ID_SQL, id);
    }

    @Override
    public List<Flight> findAll() {
        return findMany(SELECT_ALL_SQL);
    }

    @Override
    public int save(Flight flight) {
        Object[] params = {
                flight.getAirplane().getId(),
                getFlightType(flight),
                flight.getFlightName(),
                flight.getDepartureCity(),
                flight.getArrivalCity(),
                flight.getDepartureTime().toString(),
                flight.getArrivalTime().toString(),
                flight.getFreeSeats(),
                flight.getStartPrice(),
                flight instanceof DomesticFlight ? ((DomesticFlight) flight).getRegionalCode() : null,
                flight instanceof InternationalFlight ? ((InternationalFlight) flight).getArrivalCountry() : null,
                flight instanceof InternationalFlight ? ((InternationalFlight) flight).isNeedVisa() : null,
                flight instanceof PrivateFlight ? ((PrivateFlight) flight).getOrganization() : null,
                flight.getDateCreation().toString()
        };
        return executeUpdate(INSERT_SQL, params);
    }

    @Override
    public void update(Flight flight) {
        Object[] params = {
                flight.getAirplane().getId(),
                getFlightType(flight),
                flight.getFlightName(),
                flight.getDepartureCity(),
                flight.getArrivalCity(),
                flight.getDepartureTime().toString(),
                flight.getArrivalTime().toString(),
                flight.getFreeSeats(),
                flight.getStartPrice(),
                flight instanceof DomesticFlight ? ((DomesticFlight) flight).getRegionalCode() : null,
                flight instanceof InternationalFlight ? ((InternationalFlight) flight).getArrivalCountry() : null,
                flight instanceof InternationalFlight ? ((InternationalFlight) flight).isNeedVisa() : null,
                flight instanceof PrivateFlight ? ((PrivateFlight) flight).getOrganization() : null,
                flight.getDateCreation().toString(),
                flight.getId()
        };
        executeUpdate(UPDATE_SQL, params);
    }

    @Override
    public void delete(int id) {
        executeUpdate("DELETE FROM " + TABLE_NAME + " WHERE id = ?", id);
    }

    private String getFlightType(Flight flight) {
        if (flight instanceof DomesticFlight) return "DOMESTIC";
        if (flight instanceof InternationalFlight) return "INTERNATIONAL";
        if (flight instanceof PrivateFlight) return "PRIVATE";
        return "UNKNOWN";
    }

}