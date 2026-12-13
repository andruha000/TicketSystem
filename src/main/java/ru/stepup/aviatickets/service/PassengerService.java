package ru.stepup.aviatickets.service;

import ru.stepup.aviatickets.dao.DAO;
import ru.stepup.aviatickets.exception.ServiceException;
import ru.stepup.aviatickets.model.Passenger;
import ru.stepup.aviatickets.model.Ticket;

public class PassengerService extends BaseEntityService<Passenger> {
    private final DAO<Ticket> ticketDao;

    public PassengerService(DAO<Passenger> passengerDao, DAO<Ticket> ticketDao) {
        super(passengerDao);
        this.ticketDao = ticketDao;
    }

    @Override
    protected void beforeDelete(int passengerId) throws ServiceException {
        if (hasAssociatedTickets(passengerId)) {
            throw new ServiceException("Нельзя удалить пассажира, если на него уже куплен билет");
        }
    }

    @Override
    protected void validate(Passenger passenger) throws ServiceException {
        if (hasSamePassport(passenger.getPassportNumber(), passenger.getId())) {
            throw new ServiceException("Номера паспортов должны различаться");
        }
        if (hasSamePhone(passenger.getPhoneNumber(), passenger.getId())) {
            throw new ServiceException("Разные пассажиры не могут иметь один телефон");
        }
    }

    private boolean hasAssociatedTickets(int passengerId) throws ServiceException {
        try {
            return ticketDao.findAll().stream()
                    .anyMatch(t -> t.getPassenger().getId() == passengerId);
        } catch (Exception e) {
            throw new ServiceException("Ошибка проверки связанных билетов", e);
        }
    }

    private boolean hasSamePassport(int passNumber, int currentId) throws ServiceException {
        try {
            return super.findAll()
                    .stream().filter(t -> t.getId() != currentId)
                    .anyMatch(t -> t.getPassportNumber() == passNumber);
        } catch (Exception e) {
            throw new ServiceException("Ошибка проверки на уникальность паспорта", e);
        }
    }

    private boolean hasSamePhone(String phoneNumber, int currentId) throws ServiceException {
        try {
            return super.findAll()
                    .stream().filter(t -> t.getId() != currentId)
                    .anyMatch(t -> t.getPhoneNumber().equals(phoneNumber));
        } catch (Exception e) {
            throw new ServiceException("Ошибка проверки на уникальность номера телефона", e);
        }
    }
}