package com.tns.calculator.models;

public enum BuildingDensity {
    DENSE_URBAN("Плотная городская застройка", 1.21),
    MEDIUM_URBAN("Средняя городская застройка", 0.9),
    RURAL("Сельская застройка", 0.47);

    private final String description;
    private final double coefficient;

    BuildingDensity(String description, double coefficient) {
        this.description = description;
        this.coefficient = coefficient;
    }

    public double getCoefficient() { return coefficient; }
    public String getDescription() { return description; }
}