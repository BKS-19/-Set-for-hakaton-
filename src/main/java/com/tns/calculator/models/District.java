package com.tns.calculator.models;

public enum District {
    ADMIRALTEYSKIY("Адмиралтейский", 13.82, BuildingDensity.HIGH),
    VASILEOSTROVSKIY("Василеостровский", 19.81, BuildingDensity.MEDIUM);

    private final String name;
    private final double area;
    private final BuildingDensity density;

    District(String name, double area, BuildingDensity density) {
        this.name = name;
        this.area = area;
        this.density = density;
    }

    public String getName() {
        return name;
    }

    public double getArea() {
        return area;
    }

    public BuildingDensity getDensity() {
        return density;
    }

    @Override
    public String toString() {
        return name + " район (" + area + " км²)";
    }
}