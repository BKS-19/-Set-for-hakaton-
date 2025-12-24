package com.tns.calculator.models;

public enum BaseStationType {
    WOP_12ac_LR("Базовая станция WOP-12ac-LR", 8.91, 2600, "секторная", "12-18", "5G"),
    CISCO_IW3702("Cisco IW3702-2E-UXK9", 6.17, 3200, "круговая", "14-20", "4G"),
    LITEBEAM_5AC("LiteBeam 5AC-16-120", 4.19, 5000, "круговая", "11-19", "4G"),
    UBIQUITI_UNIFI("Ubiquiti UniFi AC Mesh Pro", 2.18, 5200, "восьмерка", "16-20", "5G"),
    CAMBIUM_ePMP("Cambium ePMP 1000 C050900A021A", 6.12, 2500, "секторная", "10-17", "5G");

    private final String name;
    private final double coverageArea;
    private final int frequency;
    private final String antennaType;
    private final String handoverRange;
    private final String standard;

    BaseStationType(String name, double coverageArea, int frequency,
                    String antennaType, String handoverRange, String standard) {
        this.name = name;
        this.coverageArea = coverageArea;
        this.frequency = frequency;
        this.antennaType = antennaType;
        this.handoverRange = handoverRange;
        this.standard = standard;
    }

    public String getName() {
        return name;
    }

    public double getCoverageArea() {
        return coverageArea;
    }

    public int getFrequency() {
        return frequency;
    }

    public String getAntennaType() {
        return antennaType;
    }

    public String getHandoverRange() {
        return handoverRange;
    }

    public String getStandard() {
        return standard;
    }

    public double calculateEffectiveArea(BuildingDensity density) {
        return coverageArea / density.getCoefficient();
    }

    @Override
    public String toString() {
        return String.format("%s - %s (%.2f км², %d Гц, %s)",
                name, standard, coverageArea, frequency, antennaType);
    }
}