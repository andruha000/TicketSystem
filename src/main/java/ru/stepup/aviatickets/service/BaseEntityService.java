package ru.stepup.aviatickets.service;

import ru.stepup.aviatickets.dao.DAO;
import ru.stepup.aviatickets.exception.EntityNotFoundException;
import ru.stepup.aviatickets.exception.ServiceException;
import java.util.List;

public abstract class BaseEntityService<T> implements EntityService<T> {
    protected final DAO<T> dao;

    protected BaseEntityService(DAO<T> dao) {
        this.dao = dao;
    }

    @Override
    public T findById(int id) throws ServiceException {
        try {
            return dao.findById(id)
                    .orElseThrow(() -> new EntityNotFoundException("Сущность не найдена"));
        } catch (Exception e) {
            throw new ServiceException("Ошибка поиска сущности", e);
        }
    }

    @Override
    public List<T> findAll() throws ServiceException {
        try {
            return dao.findAll();
        } catch (Exception e) {
            throw new ServiceException("Ошибка получения всех сущностей", e);
        }
    }

    @Override
    public int create(T entity) throws ServiceException {
        try {
            validate(entity);
            return dao.save(entity);
        } catch (Exception e) {
            throw new ServiceException("Ошибка создания сущности", e);
        }
    }

    @Override
    public void update(T entity) throws ServiceException {
        try {
            validate(entity);
            dao.update(entity);
        } catch (Exception e) {
            throw new ServiceException("Ошибка обновления сущности", e);
        }
    }

    @Override
    public void delete(int id) throws ServiceException {
        try {
            beforeDelete(id);
            dao.delete(id);
        } catch (Exception e) {
            throw new ServiceException("Ошибка удаления сущности", e);
        }
    }

    @Override
    public long count() { return dao.findAll().size();}

    protected abstract void validate(T entity) throws ServiceException;
    protected void beforeDelete(int id) throws ServiceException {}
}