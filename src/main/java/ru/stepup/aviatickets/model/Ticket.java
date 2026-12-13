package ru.stepup.aviatickets.model;

import java.time.LocalDateTime;

public abstract class Ticket extends BaseEntity {
    private Passenger passenger;
    private Flight flight;
    private String seatNumber;
    private double finalPrice;

    public Ticket(int id, LocalDateTime dateCreation, Passenger passenger, Flight flight, String seatNumber, double finalPrice) {
        super(id, dateCreation);
        setPassenger(passenger);
        setFlight(flight);
        setSeatNumber(seatNumber);
        setFinalPrice(finalPrice);
    }

    public void setPassenger(Passenger passenger) {
        if (passenger == null) {
            throw new IllegalArgumentException("Пассажир не может быть null");
        }
        this.passenger = passenger;
    }


    public void setFlight(Flight flight) {
        if (flight == null) {
            throw new IllegalArgumentException("Рейс не может быть null");
        }
        this.flight = flight;
    }



    public void setSeatNumber(String seatNumber) {
        if (seatNumber == null || seatNumber.isBlank()) {
            throw new IllegalArgumentException("Номер места не может быть пустым");
        }
        this.seatNumber = seatNumber;
    }

    protected void setFinalPrice(double finalPrice) {
        if (finalPrice < 0) {
            throw new IllegalArgumentException("Цена не может быть отрицательной");
        }
        this.finalPrice = finalPrice;
    }

    public abstract void calculateFinalPrice();

    public double getFinalPrice() { return finalPrice; }
    public Flight getFlight() { return flight; }
    public String getSeatNumber() { return seatNumber; }
    public Passenger getPassenger() { return passenger; }

    @Override
    public String toString() {
        return "Билет #" + super.getId() + ": Рейс: " + flight.getFlightName() + " | Покупатель: "
                + passenger.getFullName() + " | Место: " + seatNumber;
    }
}
