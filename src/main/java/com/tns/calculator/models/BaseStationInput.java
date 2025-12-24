package com.tns.calculator.models;

public class BaseStationInput {
    private final String name;
    private final double coverageArea;
    private final double frequency;
    private final double minHandover;
    private final double maxHandover;

    public BaseStationInput(String name, double coverageArea, double frequency,
                            double minHandover, double maxHandover) {
        this.name = name;
        this.coverageArea = coverageArea;
        this.frequency = frequency;
        this.minHandover = minHandover;
        this.maxHandover = maxHandover;
    }

    public String getName() { return name; }
    public double getCoverageArea() { return coverageArea; }
    public double getFrequency() { return frequency; }
    public double getMinHandover() { return minHandover; }
    public double getMaxHandover() { return maxHandover; }

    public double getRadius() {
        return Math.sqrt(coverageArea / Math.PI);
    }

    public double getDiameter() {
        return 2 * getRadius();
    }
}