package com.tns.calculator.models;

/**
 * Класс для хранения информации о типе базовой станции
 */
public class BaseStationType {
    private int id;
    private String name;
    private double coverageArea; // площадь покрытия в км²
    private double frequency; // частота в Гц
    private String antennaType; // тип антенны
    private HandoverRange handoverRange; // диапазон хэндовера
    private String standard; // стандарт связи (4G, 5G)

    public BaseStationType(int id, String name, double coverageArea, double frequency,
                           String antennaType, HandoverRange handoverRange, String standard) {
        if (id <= 0) {
            throw new IllegalArgumentException("ID должен быть положительным");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Название БС не может быть пустым");
        }
        if (coverageArea <= 0) {
            throw new IllegalArgumentException("Площадь покрытия должна быть положительной");
        }
        if (frequency <= 0) {
            throw new IllegalArgumentException("Частота должна быть положительной");
        }
        if (antennaType == null || antennaType.trim().isEmpty()) {
            throw new IllegalArgumentException("Тип антенны не может быть пустым");
        }
        if (handoverRange == null) {
            throw new IllegalArgumentException("Диапазон хэндовера не может быть null");
        }
        if (standard == null || standard.trim().isEmpty()) {
            throw new IllegalArgumentException("Стандарт не может быть пустым");
        }

        this.id = id;
        this.name = name;
        this.coverageArea = coverageArea;
        this.frequency = frequency;
        this.antennaType = antennaType;
        this.handoverRange = handoverRange;
        this.standard = standard;
    }

    // Геттеры
    public int getId() { return id; }
    public String getName() { return name; }
    public double getCoverageArea() { return coverageArea; }
    public double getFrequency() { return frequency; }
    public String getAntennaType() { return antennaType; }
    public HandoverRange getHandoverRange() { return handoverRange; }
    public String getStandard() { return standard; }

    // Для совместимости со старым кодом
    public double getHandoverLimit() {
        // Используем минимальное значение диапазона как критический порог
        return handoverRange.getMinValue();
    }

    @Override
    public String toString() {
        return String.format("%d. %s (%.2f км², %.0f Гц, %s, хэндовер: %s, %s)",
                id, name, coverageArea, frequency, antennaType,
                handoverRange.toString(), standard);
    }
}