package com.tns.calculator.models;

public class District {
    private final String name;
    private final double area;
    private final double handoverRate;
    private final BuildingDensity buildingDensity;

    public District(String name, double area, double handoverRate, BuildingDensity buildingDensity) {
        this.name = name;
        this.area = area;
        this.handoverRate = handoverRate;
        this.buildingDensity = buildingDensity;
    }

    public String getName() { return name; }
    public double getArea() { return area; }
    public double getHandoverRate() { return handoverRate; }
    public BuildingDensity getBuildingDensity() { return buildingDensity; }
}