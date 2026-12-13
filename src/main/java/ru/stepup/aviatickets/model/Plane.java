package ru.stepup.aviatickets.model;

import java.time.LocalDateTime;
import java.util.Objects;

public abstract class Plane extends BaseEntity {

    private String planeName;
    private final int releaseYear;
    private final int placeCount;
    private double maxFlightTime;

    public Plane(int id, LocalDateTime dateCreation, String planeName, int releaseYear, int placeCount) {
        super(id, dateCreation);
        if (placeCount < 0) throw new IllegalArgumentException("Число мест не может быть отрицательным");
        if (releaseYear < 0) throw new IllegalArgumentException("Год выпуска не может быть отрицательным");
        setPlaneName(planeName);
        this.placeCount = placeCount;
        this.releaseYear = releaseYear;
    }

    protected void setMaxFlightTime(double maxFlightTime) {
        if (maxFlightTime < 0) throw new IllegalArgumentException("Время полета не может быть отрицательным");
        this.maxFlightTime = maxFlightTime;
    }

    public void setPlaneName(String phoneNumber) {
        this.planeName = Objects.requireNonNull(phoneNumber, "Имя самолета не может быть null");
    }

    public int getPlaceCount() { return placeCount; }
    public double getMaxFlightTime() { return maxFlightTime; }
    public String getPlaneName() { return planeName; }
    public int getReleaseYear() { return releaseYear; }

    protected abstract void validateFlightTime(double maxFlightTime);
    @Override
    public String toString() {
        return "Самолет #" + super.getId() + ": " + planeName + " (" + releaseYear +
                ") | Мест: " + placeCount + " | Макс. полет: " + maxFlightTime +
                "ч. ";
    }
}
