package ru.stepup.aviatickets.service;

import ru.stepup.aviatickets.dao.DAO;
import ru.stepup.aviatickets.exception.ServiceException;
import ru.stepup.aviatickets.model.*;

import java.util.List;
import java.util.stream.Collectors;

public class FlightService extends BaseEntityService<Flight> {
    private final DAO<Ticket> ticketDao;

    public FlightService(DAO<Flight> flightDao, DAO<Ticket> ticketDao) {
        super(flightDao);
        this.ticketDao = ticketDao;
    }

    @Override
    protected void beforeDelete(int flightId) throws ServiceException {
        if (hasAssociatedTickets(flightId)) {
            throw new ServiceException("Нельзя удалить рейс, если на него куплен билет");
        }
    }

    @Override
    protected void validate(Flight flight) throws ServiceException {
        if (hasSameFlightNumber(flight.getFlightName(), flight.getId())) {
            throw new ServiceException("Имена рейсов должны различаться");
        }
    }

    private boolean hasAssociatedTickets(int flightId) throws ServiceException {
        try {
            return ticketDao.findAll().stream()
                    .anyMatch(t -> t.getFlight().getId() == flightId);
        } catch (Exception e) {
            throw new ServiceException("Ошибка проверки связанных билетов", e);
        }
    }

    private boolean hasSameFlightNumber(String flightNumber, int currentId) throws ServiceException {
        try {
            return super.findAll()
                    .stream().filter(t -> t.getId() != currentId)
                    .anyMatch(t -> t.getFlightName().equals(flightNumber));
        } catch (Exception e) {
            throw new ServiceException("Ошибка проверки на уникальность номера рейса", e);
        }
    }

    public <T extends Flight> List<T> getFlightsByType(Class<T> flightType) throws ServiceException {
        try {
            return super.findAll().stream()
                    .filter(flightType::isInstance)
                    .map(flightType::cast)
                    .collect(Collectors.toList());
        } catch (Exception e) {
            throw new ServiceException("Ошибка получения рейсов по типу", e);
        }
    }

    public <T extends Flight> long getCountByType(Class<T> flightType) throws ServiceException {
        try {
            return super.findAll().stream()
                    .filter(flightType::isInstance)
                    .count();
        } catch (Exception e) {
            throw new ServiceException("Ошибка подсчёта рейсов типа " + flightType.getSimpleName(), e);
        }
    }
}