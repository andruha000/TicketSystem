package ru.stepup.aviatickets.service;

import ru.stepup.aviatickets.dao.DAO;
import ru.stepup.aviatickets.exception.ServiceException;
import ru.stepup.aviatickets.model.*;

public class PlaneService extends BaseEntityService<Plane> {
    private final DAO<Flight> flightDao;

    public PlaneService(DAO<Plane> planeDao, DAO<Flight> flightDao) {
        super(planeDao);
        this.flightDao = flightDao;
    }

    @Override
    protected void validate(Plane plane) throws ServiceException {
        if (hasSamePlane(plane.getPlaneName(), plane.getId())) {
            throw new ServiceException("Имена самолетов должны различаться");
        }
    }

    @Override
    protected void beforeDelete(int planeId) throws ServiceException {
        if (hasAssociatedFlights(planeId)) {
            throw new ServiceException("Нельзя удалить самолет, если на него зарегистрирован рейс");
        }
    }

    private boolean hasAssociatedFlights(int planeId) throws ServiceException {
        try {
            return flightDao.findAll().stream()
                    .anyMatch(f -> f.getAirplane().getId() == planeId);
        } catch (Exception e) {
            throw new ServiceException("Ошибка проверки связанных рейсов", e);
        }
    }

    private boolean hasSamePlane(String planeName, int currentId) throws ServiceException {
        try {
            return super.findAll()
                    .stream().filter(t -> t.getId() != currentId)
                    .anyMatch(t -> t.getPlaneName().equals(planeName));
        } catch (Exception e) {
            throw new ServiceException("Ошибка проверки на уникальность имени самолета", e);
        }
    }
}