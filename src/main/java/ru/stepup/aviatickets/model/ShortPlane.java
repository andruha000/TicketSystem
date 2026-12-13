package ru.stepup.aviatickets.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class ShortPlane extends Plane {

    public ShortPlane(int id, LocalDateTime dateCreation, String airplaneName, int releaseYear, int placeCount, double maxFlightTime) {
        super(id, dateCreation, airplaneName, releaseYear, placeCount);
        validateFlightTime(maxFlightTime);
    }

    @Override
    protected void validateFlightTime(double maxFlightTime) {
        if (maxFlightTime > 3.0) throw new IllegalArgumentException("Данный тип самолета не может лететь так долго");
        super.setMaxFlightTime(maxFlightTime);
    }

    @Override
    public String toString() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("d MMMM yyyy, HH:mm", new Locale("ru"));
        return "[Ближнемагистральный] " + super.toString() + " (добавлен "
                + super.getDateCreation().format(formatter) + ")";
    }
}