package ru.stepup.aviatickets.dao;

import ru.stepup.aviatickets.exception.DataAccessException;

import javax.sql.DataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public abstract class AbstractDao<T> implements DAO<T> {
    protected final DataSource dataSource;
    protected final RowMapper<T> rowMapper;

    public AbstractDao(DataSource dataSource, RowMapper<T> rowMapper) {
        this.dataSource = dataSource;
        this.rowMapper = rowMapper;
    }

    protected Optional<T> findOne(String sql, Object... params) throws DataAccessException {
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql))
        {
            setParameters(stmt, params);
            ResultSet rs = stmt.executeQuery();
            return rs.next() ? Optional.of(rowMapper.mapRow(rs)) : Optional.empty();
        } catch (SQLException e) {
            throw new DataAccessException("Ошибка при работе с записью: " + sql, e);
        }
    }

    protected List<T> findMany(String sql, Object... params) throws DataAccessException {
        List<T> result = new ArrayList<>();
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            setParameters(stmt, params);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                result.add(rowMapper.mapRow(rs));
            }
            return result;
        } catch (SQLException e) {
            throw new DataAccessException("Ошибка при работе с записями: " + sql, e);
        }
    }

    protected int executeUpdate(String sql, Object... params) throws DataAccessException {
        try (Connection conn = dataSource.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            setParameters(stmt, params);
            int affectedRows = stmt.executeUpdate();

            if (affectedRows == 0) throw new DataAccessException("Ни одна строка не затронута");

            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                return generatedKeys.next() ? generatedKeys.getInt(1) : -1;
            }
        } catch (SQLException e) {
            throw new DataAccessException("Error executing update: " + sql, e);
        }
    }

    private void setParameters(PreparedStatement stmt, Object... params) throws SQLException {
        for (int i = 0; i < params.length; i++) {
            stmt.setObject(i + 1, params[i]);
        }
    }
}