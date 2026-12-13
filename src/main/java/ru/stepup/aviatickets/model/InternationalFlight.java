package ru.stepup.aviatickets.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class InternationalFlight extends Flight {
    private boolean needVisa;
    private String arrivalCountry;

    public InternationalFlight(int id, LocalDateTime dateCreation, Plane airplane, String flightNumber,
                               String departureCity, String arrivalCity, LocalDateTime departureTime,
                               LocalDateTime arrivalTime, int freeSeats, boolean needVisa, String arrivalCountry, double startPrice) {
        super(id, dateCreation, airplane, flightNumber, departureCity, arrivalCity,
                departureTime, arrivalTime, freeSeats, startPrice);
        setArrivalCountry(arrivalCountry);
        setNeedVisa(needVisa);
    }

    public void setArrivalCountry(String arrivalCountry) {
        if (arrivalCountry == null) {
            throw new IllegalArgumentException("Страна не может быть равна null");
        }
        this.arrivalCountry = arrivalCountry;
    }

    public void setNeedVisa(boolean needVisa) {
        this.needVisa = needVisa;
    }

    public boolean isNeedVisa() { return needVisa; }
    public String getArrivalCountry() { return arrivalCountry; }


    @Override
    public String toString() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("d MMMM yyyy, HH:mm", new Locale("ru"));
        return "[Международный] " + super.toString() + " Страна: " + arrivalCountry
                + " | Режим: " + (needVisa ? "визовый" : "безвизовый")
                + " (добавлен " + super.getDateCreation().format(formatter) + ")";
    }
}