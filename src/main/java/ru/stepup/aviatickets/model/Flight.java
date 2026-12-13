package ru.stepup.aviatickets.model;

import java.time.LocalDateTime;
import java.time.Duration;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public abstract class Flight extends BaseEntity {
    private Plane plane;
    private String flightName;
    private String departureCity;
    private String arrivalCity;
    private LocalDateTime departureTime;
    private LocalDateTime arrivalTime;
    private int freeSeats;
    private double startPrice;

    public Flight(int id, LocalDateTime dateCreation, Plane plane, String flightNumber,
                  String departureCity, String arrivalCity, LocalDateTime departureTime,
                  LocalDateTime arrivalTime, int freeSeats, double startPrice) {
        super(id, dateCreation);
        setAirplane(plane);
        setFlightName(flightNumber);
        setDepartureCity(departureCity);
        setArrivalCity(arrivalCity);
        setDepartureTime(departureTime);
        setArrivalTime(arrivalTime);
        setFreeSeats(freeSeats);
        setStartPrice(startPrice);
    }

    public void setFlightName(String flightName) {
        if (flightName == null || flightName.isBlank()) {
            throw new IllegalArgumentException("Номер рейса не может быть пустым");
        }
        this.flightName = flightName;
    }

    public void setDepartureCity(String departureCity) {
        if (departureCity == null || departureCity.isBlank()) {
            throw new IllegalArgumentException("Город вылета не может быть пустым");
        }
        this.departureCity = departureCity;
    }

    public void setArrivalCity(String arrivalCity) {
        if (arrivalCity == null || arrivalCity.isBlank()) {
            throw new IllegalArgumentException("Город прибытия не может быть пустым");
        }
        this.arrivalCity = arrivalCity;
    }



    public void setDepartureTime(LocalDateTime departureTime) {
        if (departureTime == null) {
            throw new IllegalArgumentException("Время вылета не может быть null");
        }
        this.departureTime = departureTime;
    }

    public void setArrivalTime(LocalDateTime arrivalTime) {
        double durationHours = Duration.between(departureTime, arrivalTime).toMinutes() / 60.0;
        if (arrivalTime == null) {
            throw new IllegalArgumentException("Время прибытия не может быть null");
        }
        else if (arrivalTime.isBefore(departureTime)) {
            throw new IllegalArgumentException("Дата приземления не может быть раньше даты вылета");
        }
        else if (durationHours > plane.getMaxFlightTime()) {
            throw new IllegalArgumentException(
                    "Слишком долгий полет для выбранного самолета");
        }
        this.arrivalTime = arrivalTime;
    }

    public void setAirplane(Plane plane) {
        if (plane == null) {
            throw new IllegalArgumentException("Самолёт не может быть null");
        }
        this.plane = plane;
    }

    public void setFreeSeats(int freeSeats) {
        if (freeSeats < 0) {
            throw new IllegalArgumentException("Количество занятых мест не может быть отрицательным");
        }
        else if (freeSeats > plane.getPlaceCount()) {
            throw new IllegalArgumentException("Большое число мест для выбранного самолета");
        }
        this.freeSeats = freeSeats;
    }

    public void setStartPrice(double startPrice) {
        if (startPrice < 0) {
            throw new IllegalArgumentException("Стартовая цена не может быть отрицательной");
        }
        this.startPrice = startPrice;
    }


    public Plane getAirplane() { return plane; }
    public String getFlightName() { return flightName; }
    public String getDepartureCity() { return departureCity; }
    public String getArrivalCity() { return arrivalCity; }
    public LocalDateTime getDepartureTime() { return departureTime; }
    public LocalDateTime getArrivalTime() { return arrivalTime; }
    public int getFreeSeats() { return freeSeats; }
    public double getStartPrice() { return startPrice; }

    @Override
    public String toString() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("d MMMM, HH:mm", new Locale("ru"));
        return "Рейс #" + super.getId() + ": " + flightName + " | " + departureCity + " (" + departureTime.format(formatter) + ") → " +
                arrivalCity + " (" + arrivalTime.format(formatter) + ") | Мест: " + freeSeats + " | Самолет: " + plane.getPlaneName()
                + " | ";
    }
}