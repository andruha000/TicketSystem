package ru.stepup.aviatickets.service;

import ru.stepup.aviatickets.dao.DAO;
import ru.stepup.aviatickets.exception.ServiceException;
import ru.stepup.aviatickets.model.*;

public class TicketService extends BaseEntityService<Ticket> {
    private final DAO<Flight> flightDao;

    public TicketService(DAO<Ticket> ticketDao, DAO<Flight> flightDao) {
        super(ticketDao);
        this.flightDao = flightDao;
    }

    @Override
    public int create(Ticket ticket) throws ServiceException {
        ticket.calculateFinalPrice();
        updateFlightSeats(ticket.getFlight(), -1);
        return super.create(ticket);
    }

    @Override
    public void delete(int id) throws ServiceException {
        Ticket ticket = findById(id);
        updateFlightSeats(ticket.getFlight(), 1);
        super.delete(id);
    }

    @Override
    protected void validate(Ticket ticket) throws ServiceException {
        if (hasSameSeat(ticket.getSeatNumber(), ticket.getId())) {
            throw new ServiceException("Данное место уже занято");
        }
    }

    private void updateFlightSeats(Flight flight, int delta) throws ServiceException {
        try {
            flight.setFreeSeats(flight.getFreeSeats() + delta);
            flightDao.update(flight);
        } catch (Exception e) {
            throw new ServiceException("Ошибка обновления числа мест", e);
        }
    }

    private boolean hasSameSeat(String seatNumber, int currentId) throws ServiceException {
        try {
            return super.findAll()
                    .stream().filter(t -> t.getId() != currentId)
                    .anyMatch(t -> t.getSeatNumber().equals(seatNumber));
        } catch (Exception e) {
            throw new ServiceException("Ошибка проверки на уникальность места", e);
        }
    }
}