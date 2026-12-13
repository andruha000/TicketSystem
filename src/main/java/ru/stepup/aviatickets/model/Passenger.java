package ru.stepup.aviatickets.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Objects;

public class Passenger extends Person {
    private String phoneNumber;
    private int passportNumber;
    private double baggageWeight;

    public Passenger(int id, LocalDateTime dateCreation, String fullName, LocalDate birthDate, Gender gender, String phoneNumber, int passportNumber, double baggageWeight) {
        super(id, dateCreation, fullName, birthDate, gender);
        setPhoneNumber(phoneNumber);
        setPassportNumber(passportNumber);
        setBaggageWeight(baggageWeight);
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = Objects.requireNonNull(phoneNumber, "Номер телефона не может быть null");
    }

    public void setPassportNumber(int passportNumber) {
        if (passportNumber < 0) throw new IllegalArgumentException("Номер паспорта не может быть отрицательным");
        this.passportNumber = passportNumber;
    }

    public void setBaggageWeight(double baggageWeight) {
        if (baggageWeight < 0) throw new IllegalArgumentException("Вес багажа не может быть отрицательным");
        this.baggageWeight = baggageWeight;
    }

    public String getPhoneNumber() { return phoneNumber; }
    public int getPassportNumber() { return passportNumber; }
    public double getBaggageWeight() { return baggageWeight; }

    @Override
    public String toString() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("d MMMM yyyy, HH:mm", new Locale("ru"));
        return "Пассажир #" + super.getId() + ": " + super.getFullName() + " | Пол: " + super.getGender().getLabel() + " | " +
                super.getBirthDate() + " | Паспорт: " + passportNumber + " | Телефон: " + phoneNumber +
                " (добавлен:" + super.getDateCreation().format(formatter) + ")";
    }

}
