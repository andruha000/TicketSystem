package ru.stepup.aviatickets.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class DomesticFlight extends Flight {
    private int regionalCode;

    public DomesticFlight(int id, LocalDateTime dateCreation, Plane airplane, String flightNumber,
                          String departureCity, String arrivalCity, LocalDateTime departureTime,
                          LocalDateTime arrivalTime, int freeSeats, int regionalCode, double startPrice) {
        super(id, dateCreation, airplane, flightNumber, departureCity, arrivalCity,
                departureTime, arrivalTime, freeSeats, startPrice);
        setRegionalCode(regionalCode);
    }

    public void setRegionalCode(int regionalCode) {
        if (regionalCode < 0) {
            throw new IllegalArgumentException("Региональный код не может быть отрицательным");
        }
        this.regionalCode = regionalCode;
    }

    public int getRegionalCode() { return regionalCode; }

    @Override
    public String toString() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("d MMMM yyyy, HH:mm", new Locale("ru"));
        return "[Внутренний] " + super.toString() + " Рег. код: " + regionalCode + " (добавлен "
                + super.getDateCreation().format(formatter) + ")";
    }
}