package ru.stepup.aviatickets.dao;

import ru.stepup.aviatickets.model.LongPlane;
import ru.stepup.aviatickets.model.MediumPlane;
import ru.stepup.aviatickets.model.Plane;
import ru.stepup.aviatickets.model.ShortPlane;

import javax.sql.DataSource;
import java.util.List;
import java.util.Optional;

public class PlaneDao extends AbstractDao<Plane> {
    private static final String TABLE_NAME = "planes";
    private static final String INSERT_SQL = """
        INSERT INTO planes (plane_name, release_year, place_count, max_flight_time, plane_type, date_creation)
        VALUES (?, ?, ?, ?, ?, ?)""";
    private static final String UPDATE_SQL = """
        UPDATE planes SET 
            plane_name = ?, release_year = ?, place_count = ?, 
            max_flight_time = ?, plane_type = ?, date_creation = ?
        WHERE id = ?""";
    private static final String SELECT_ALL_SQL = "SELECT * FROM " + TABLE_NAME;
    private static final String SELECT_BY_ID_SQL = "SELECT * FROM " + TABLE_NAME + " WHERE id = ?";

    public PlaneDao(DataSource dataSource) {
        super(dataSource, new PlaneRowMapper());
    }

    @Override
    public Optional<Plane> findById(int id) {
        return findOne(SELECT_BY_ID_SQL, id);
    }

    @Override
    public List<Plane> findAll() {
        return findMany(SELECT_ALL_SQL);
    }

    @Override
    public int save(Plane plane) {
        return executeUpdate(INSERT_SQL,
                plane.getPlaneName(),
                plane.getReleaseYear(),
                plane.getPlaceCount(),
                plane.getMaxFlightTime(),
                getPlaneType(plane),
                plane.getDateCreation().toString()
        );
    }

    @Override
    public void update(Plane plane) {
        executeUpdate(UPDATE_SQL,
                plane.getPlaneName(),
                plane.getReleaseYear(),
                plane.getPlaceCount(),
                plane.getMaxFlightTime(),
                getPlaneType(plane),
                plane.getDateCreation().toString(),
                plane.getId()
        );
    }

    @Override
    public void delete(int id) {
        executeUpdate("DELETE FROM " + TABLE_NAME + " WHERE id = ?", id);
    }

    private String getPlaneType(Plane plane) {
        if (plane instanceof ShortPlane) return "SHORT";
        if (plane instanceof MediumPlane) return "MEDIUM";
        if (plane instanceof LongPlane) return "LONG";
        return "UNKNOWN";
    }

}