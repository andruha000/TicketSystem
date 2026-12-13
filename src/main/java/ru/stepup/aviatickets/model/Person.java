package ru.stepup.aviatickets.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

public abstract class Person extends BaseEntity {
    private String fullName;
    private final LocalDate birthDate;
    private final Gender gender;

    public Person(int id, LocalDateTime dateCreation, String fullName, LocalDate birthDate, Gender gender) {
        super(id, dateCreation);
        this.gender = gender;
        this.birthDate = birthDate;
        setFullName(fullName);
    }

    public void setFullName(String fullName) {
        this.fullName = Objects.requireNonNull(fullName, "ФИО не может быть null");
    }

    public LocalDate getBirthDate() { return birthDate;}
    public String getFullName() { return fullName;}
    public Gender getGender() { return gender;}
}
