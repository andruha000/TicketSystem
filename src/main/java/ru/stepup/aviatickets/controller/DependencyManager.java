package ru.stepup.aviatickets.controller;

import org.sqlite.SQLiteDataSource;
import ru.stepup.aviatickets.dao.*;
import ru.stepup.aviatickets.service.*;

import java.sql.SQLException;

public class DependencyManager {
    private final FlightService flightService;
    private final PlaneService planeService;
    private final PassengerService passengerService;
    private final TicketService ticketService;

    public DependencyManager() throws SQLException {
        SQLiteDataSource dataSource = createDataSource();
        DatabaseConnector.initialize();

        PassengerDao passengerDao = new PassengerDao(dataSource);
        PlaneDao planeDao = new PlaneDao(dataSource);
        FlightDao flightDao = new FlightDao(dataSource, planeDao);
        TicketDao ticketDao = new TicketDao(dataSource, passengerDao, flightDao);

        this.flightService = new FlightService(flightDao, ticketDao);
        this.planeService = new PlaneService(planeDao, flightDao);
        this.passengerService = new PassengerService(passengerDao, ticketDao);
        this.ticketService = new TicketService(ticketDao, flightDao);
    }

    private SQLiteDataSource createDataSource() {
        SQLiteDataSource ds = new SQLiteDataSource();
        ds.setUrl("jdbc:sqlite:aviatickets.db");
        return ds;
    }

    public FlightService getFlightService() { return flightService; }
    public PlaneService getPlaneService() { return planeService; }
    public PassengerService getPassengerService() { return passengerService; }
    public TicketService getTicketService() { return ticketService; }
}
