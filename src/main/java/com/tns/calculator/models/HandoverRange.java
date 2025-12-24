package com.tns.calculator.models;

/**
 * Класс для представления диапазона показателей хэндовера
 */
public class HandoverRange {
    private final double minValue;
    private final double maxValue;

    public HandoverRange(double minValue, double maxValue) {
        if (minValue < 0 || maxValue < 0) {
            throw new IllegalArgumentException("Показатели хэндовера не могут быть отрицательными");
        }
        if (minValue > maxValue) {
            throw new IllegalArgumentException("Минимальное значение не может быть больше максимального");
        }

        this.minValue = minValue;
        this.maxValue = maxValue;
    }

    public double getMinValue() {
        return minValue;
    }

    public double getMaxValue() {
        return maxValue;
    }

    public double getAverage() {
        return (minValue + maxValue) / 2.0;
    }

    public boolean isInRange(double value) {
        return value >= minValue && value <= maxValue;
    }

    @Override
    public String toString() {
        return String.format("%.1f-%.1f", minValue, maxValue);
    }
}