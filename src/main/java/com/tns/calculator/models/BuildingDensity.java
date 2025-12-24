package com.tns.calculator.models;

public enum BuildingDensity {
    LOW("Низкая", 1.0),
    MEDIUM("Средняя", 1.2),
    HIGH("Высокая", 1.5),
    URBAN("Городская", 1.8);

    private final String name;
    private final double coefficient;

    BuildingDensity(String name, double coefficient) {
        this.name = name;
        this.coefficient = coefficient;
    }

    public String getName() {
        return name;
    }

    public double getCoefficient() {
        return coefficient;
    }

    @Override
    public String toString() {
        return name;
    }
}