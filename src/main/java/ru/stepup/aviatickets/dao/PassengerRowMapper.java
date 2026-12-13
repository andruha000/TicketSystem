package ru.stepup.aviatickets.dao;

import ru.stepup.aviatickets.model.Passenger;
import ru.stepup.aviatickets.model.Gender;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class PassengerRowMapper implements RowMapper<Passenger> {
    @Override
    public Passenger mapRow(ResultSet rs) throws SQLException {
        return new Passenger(
                rs.getInt("id"),
                LocalDateTime.parse(rs.getString("date_creation")),
                rs.getString("full_name"),
                LocalDate.parse(rs.getString("birth_date")),
                Gender.valueOf(rs.getString("gender")),
                rs.getString("phone_number"),
                rs.getInt("passport_number"),
                rs.getDouble("baggage_weight")
        );
    }
}