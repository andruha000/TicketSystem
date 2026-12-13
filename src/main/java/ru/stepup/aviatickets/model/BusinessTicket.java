package ru.stepup.aviatickets.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class BusinessTicket extends Ticket {

    public BusinessTicket(int id, LocalDateTime dateCreation, Passenger passenger, Flight flight, String seatNumber, double finalPrice) {
        super(id, dateCreation, passenger, flight, seatNumber, finalPrice);
    }

    @Override
    public void calculateFinalPrice() {
        super.setFinalPrice(super.getFlight().getStartPrice() + super.getPassenger().getBaggageWeight() * 50.0);
    }

    @Override
    public String toString() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("d MMMM yyyy, HH:mm", new Locale("ru"));
        return "[Бизнес-класс] " + super.toString() + " | Цена: " + super.getFinalPrice() + "руб. (продан "
                + super.getDateCreation().format(formatter) + ")";
    }
}
