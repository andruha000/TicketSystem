package ru.stepup.aviatickets.dao;

import ru.stepup.aviatickets.model.*;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;

public class PlaneRowMapper implements RowMapper<Plane> {
    @Override
    public Plane mapRow(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        LocalDateTime dateCreation = LocalDateTime.parse(rs.getString("date_creation"));
        String planeName = rs.getString("plane_name");
        int releaseYear = rs.getInt("release_year");
        int placeCount = rs.getInt("place_count");
        double maxFlightTime = rs.getDouble("max_flight_time");
        String planeType = rs.getString("plane_type");

        return switch (planeType) {
            case "SHORT" -> new ShortPlane(id, dateCreation, planeName, releaseYear, placeCount, maxFlightTime);
            case "MEDIUM" -> new MediumPlane(id, dateCreation, planeName, releaseYear, placeCount, maxFlightTime);
            case "LONG" -> new LongPlane(id, dateCreation, planeName, releaseYear, placeCount, maxFlightTime);
            default -> new Plane(id, dateCreation, planeName, releaseYear, placeCount) {
                @Override
                protected void validateFlightTime(double maxFlightTime) {}
            };
        };
    }
}