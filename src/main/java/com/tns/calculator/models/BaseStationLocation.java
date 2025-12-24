package com.tns.calculator.models;

public class BaseStationLocation {
    private final int id;
    private final double x;
    private final double y;
    private final double radius;
    private final BaseStationType type;

    public BaseStationLocation(int id, double x, double y, double radius, BaseStationType type) {
        this.id = id;
        this.x = x;
        this.y = y;
        this.radius = radius;
        this.type = type;
    }

    public int getId() { return id; }
    public double getX() { return x; }
    public double getY() { return y; }
    public double getRadius() { return radius; }
    public BaseStationType getType() { return type; }

    public double distanceTo(BaseStationLocation other) {
        double dx = this.x - other.x;
        double dy = this.y - other.y;
        return Math.sqrt(dx * dx + dy * dy);
    }

    public boolean overlapsWith(BaseStationLocation other, double minDistance) {
        double distance = distanceTo(other);
        double sumRadius = this.radius + other.radius;
        return distance < sumRadius - minDistance; // Пересечение с учетом минимального расстояния
    }

    public double overlapArea(BaseStationLocation other) {
        double distance = distanceTo(other);
        double r1 = this.radius;
        double r2 = other.radius;

        // Если станции не пересекаются
        if (distance >= r1 + r2) return 0;

        // Если одна станция полностью внутри другой
        if (distance <= Math.abs(r1 - r2)) {
            double minRadius = Math.min(r1, r2);
            return Math.PI * minRadius * minRadius;
        }

        // Расчет площади пересечения двух кругов
        double r1Sq = r1 * r1;
        double r2Sq = r2 * r2;
        double dSq = distance * distance;

        double alpha = Math.acos((r1Sq + dSq - r2Sq) / (2 * r1 * distance)) * 2;
        double beta = Math.acos((r2Sq + dSq - r1Sq) / (2 * r2 * distance)) * 2;

        double area1 = 0.5 * r1Sq * (alpha - Math.sin(alpha));
        double area2 = 0.5 * r2Sq * (beta - Math.sin(beta));

        return area1 + area2;
    }

    @Override
    public String toString() {
        return String.format("БС%d: (%.2f, %.2f), R=%.2f км, %s",
                id, x, y, radius, type.getName());
    }
}