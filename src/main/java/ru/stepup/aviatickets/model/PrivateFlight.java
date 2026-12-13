package ru.stepup.aviatickets.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class PrivateFlight extends Flight {
    private String organization;

    public PrivateFlight(int id, LocalDateTime dateCreation, Plane airplane, String flightNumber, String departureCity,
                         String arrivalCity, LocalDateTime departureTime, LocalDateTime arrivalTime, int freeSeats, String organization, double startPrice) {
        super(id, dateCreation, airplane, flightNumber, departureCity, arrivalCity, departureTime, arrivalTime, freeSeats, startPrice);
        setOrganization(organization);
    }

    public void setOrganization(String organization) {
        if (organization == null || organization.trim().isEmpty()) {
            throw new IllegalArgumentException("Organization cannot be null or empty");
        }
        this.organization = organization;
    }

    public String getOrganization() {
        return organization;
    }

    @Override
    public String toString() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("d MMMM yyyy, HH:mm", new Locale("ru"));
        return "[Частный] " + super.toString() + " Организация: " + organization + " (добавлен "
                + super.getDateCreation().format(formatter) + ")";
    }
}
