package ru.stepup.aviatickets.dao;

import ru.stepup.aviatickets.model.Passenger;

import javax.sql.DataSource;
import java.util.List;
import java.util.Optional;

public class PassengerDao extends AbstractDao<Passenger> {
    private static final String TABLE_NAME = "passengers";
    private static final String INSERT_SQL = """
        INSERT INTO passengers (full_name, passport_number, birth_date, gender, phone_number, baggage_weight, date_creation)
        VALUES (?, ?, ?, ?, ?, ?, ?)""";
    private static final String UPDATE_SQL = """
        UPDATE passengers SET 
            full_name = ?, passport_number = ?, birth_date = ?, gender = ?, 
            phone_number = ?, baggage_weight = ?, date_creation = ?
        WHERE id = ?""";
    private static final String SELECT_ALL_SQL = "SELECT * FROM " + TABLE_NAME;
    private static final String SELECT_BY_ID_SQL = "SELECT * FROM " + TABLE_NAME + " WHERE id = ?";

    public PassengerDao(DataSource dataSource) {
        super(dataSource, new PassengerRowMapper());
    }

    @Override
    public Optional<Passenger> findById(int id) {
        return findOne(SELECT_BY_ID_SQL, id);
    }

    @Override
    public List<Passenger> findAll() {
        return findMany(SELECT_ALL_SQL);
    }

    @Override
    public int save(Passenger passenger) {
        return executeUpdate(INSERT_SQL,
                passenger.getFullName(),
                passenger.getPassportNumber(),
                passenger.getBirthDate().toString(),
                passenger.getGender().name(),
                passenger.getPhoneNumber(),
                passenger.getBaggageWeight(),
                passenger.getDateCreation().toString()
        );
    }

    @Override
    public void update(Passenger passenger) {
        executeUpdate(UPDATE_SQL,
                passenger.getFullName(),
                passenger.getPassportNumber(),
                passenger.getBirthDate().toString(),
                passenger.getGender().name(),
                passenger.getPhoneNumber(),
                passenger.getBaggageWeight(),
                passenger.getDateCreation().toString(),
                passenger.getId()
        );
    }

    @Override
    public void delete(int id) {
        executeUpdate("DELETE FROM " + TABLE_NAME + " WHERE id = ?", id);
    }

}