package ru.stepup.aviatickets.model;

import java.time.LocalDateTime;
import java.util.Objects;

public abstract class BaseEntity {
    private final int id;
    private final LocalDateTime dateCreation;

    public BaseEntity(int id, LocalDateTime dateCreation) {
        if (id < 0) throw new IllegalArgumentException("ID не может быть отрицательным");
        this.id = id;
        this.dateCreation = Objects.requireNonNull(dateCreation, "Дата создания не может быть null");
    }

    public int getId() { return id; }
    public LocalDateTime getDateCreation() { return dateCreation; }

}
