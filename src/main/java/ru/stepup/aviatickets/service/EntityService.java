package ru.stepup.aviatickets.service;

import ru.stepup.aviatickets.exception.ServiceException;
import java.util.List;

public interface EntityService<T> {
    T findById(int id) throws ServiceException;
    List<T> findAll() throws ServiceException;
    int create(T entity) throws ServiceException;
    void update(T entity) throws ServiceException;
    void delete(int id) throws ServiceException;
    long count() throws ServiceException;
}