package ru.stepup.aviatickets.dao;

import ru.stepup.aviatickets.exception.DataAccessException;
import java.util.List;
import java.util.Optional;

public interface DAO<T> {
    Optional<T> findById(int id) throws DataAccessException;
    List<T> findAll() throws DataAccessException;
    int save(T entity) throws DataAccessException;
    void update(T entity) throws DataAccessException;
    void delete(int id) throws DataAccessException;
}