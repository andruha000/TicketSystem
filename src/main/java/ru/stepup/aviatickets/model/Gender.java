package ru.stepup.aviatickets.model;

public enum Gender {
    MALE("м"),
    FEMALE("ж"),
    OTHER("др");

    private final String label;

    Gender(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
