package com.tns.calculator.models;

public class HandoverRange {
    private final int min;
    private final int max;

    public HandoverRange(int min, int max) {
        if (min < 0 || max < 0 || min > max) {
            throw new IllegalArgumentException("Некорректный диапазон хэндовера");
        }
        this.min = min;
        this.max = max;
    }

    public int getMin() {
        return min;
    }

    public int getMax() {
        return max;
    }

    public double getOptimal() {
        return (min + max) / 2.0;
    }

    @Override
    public String toString() {
        return min + "-" + max;
    }
}