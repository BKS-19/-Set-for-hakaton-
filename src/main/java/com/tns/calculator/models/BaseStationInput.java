package com.tns.calculator.models;

public class BaseStationInput {
    private District district;
    private BaseStationType stationType;
    private Double area;
    private Double radius;
    private BuildingDensity customDensity;
    private double minOverlapDistance = 0.2; // Минимальное расстояние между станциями (км)
    private boolean optimizeCoverage = true; // Флаг оптимизации покрытия

    // Геттеры и сеттеры для существующих полей...
    public District getDistrict() { return district; }
    public void setDistrict(District district) {
        this.district = district;
        if (district != null && customDensity == null) {
            this.customDensity = district.getDensity();
        }
    }

    public BaseStationType getStationType() { return stationType; }
    public void setStationType(BaseStationType stationType) { this.stationType = stationType; }

    public Double getArea() { return area; }
    public void setArea(Double area) {
        this.area = area;
        if (area != null) this.radius = null;
    }

    public Double getRadius() { return radius; }
    public void setRadius(Double radius) {
        this.radius = radius;
        if (radius != null) this.area = Math.PI * radius * radius;
    }

    public BuildingDensity getDensity() {
        if (customDensity != null) return customDensity;
        if (district != null) return district.getDensity();
        return BuildingDensity.MEDIUM;
    }
    public void setDensity(BuildingDensity density) { this.customDensity = density; }

    public double getMinOverlapDistance() { return minOverlapDistance; }
    public void setMinOverlapDistance(double minOverlapDistance) {
        this.minOverlapDistance = minOverlapDistance;
    }

    public boolean isOptimizeCoverage() { return optimizeCoverage; }
    public void setOptimizeCoverage(boolean optimizeCoverage) {
        this.optimizeCoverage = optimizeCoverage;
    }

    public double getServiceArea() {
        if (area != null) return area;
        if (district != null) return district.getArea();
        if (radius != null) return Math.PI * radius * radius;
        throw new IllegalStateException("Не определена зона обслуживания");
    }

    public void validate() {
        if (stationType == null) {
            throw new IllegalArgumentException("Не выбран тип базовой станции");
        }
        if (area == null && district == null && radius == null) {
            throw new IllegalArgumentException("Не определена зона обслуживания");
        }
    }
}