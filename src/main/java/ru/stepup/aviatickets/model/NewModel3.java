package ru.stepup.aviatickets.model;

public class NewModel3 {
    private final double weight;
    private final double pricePerKg;

    public NewModel3(double weight, double pricePerKg) {
        if (weight < 0 || pricePerKg < 0) {
            throw new IllegalArgumentException(
                    "Вес и цена за килограмм не могут быть отрицательными"
            );
        }
        this.weight = weight;
        this.pricePerKg = pricePerKg;
    }

    public double getWeight() {
        return weight;
    }

    public double calculatePrice() {
        return weight * pricePerKg;
    }

    public boolean exceedsLimit(double limit) {
        return weight > limit;
    }
}