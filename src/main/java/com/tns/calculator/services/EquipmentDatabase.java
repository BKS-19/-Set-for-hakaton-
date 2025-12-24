package com.tns.calculator.services;

import com.tns.calculator.models.BaseStationInput;
import java.util.*;

public class EquipmentDatabase {

    private static final List<BaseStationInput> ALL_EQUIPMENT = Arrays.asList(
            new BaseStationInput("Базовая станция WOP-12ac-LR", 8.91, 2.6, 12.0, 18.0),
            new BaseStationInput("Cisco IW3702-2E-UXK9", 6.17, 3.2, 14.0, 20.0),
            new BaseStationInput("LiteBeam 5AC-16-120", 4.19, 5.0, 11.0, 19.0),
            new BaseStationInput("Ubiquiti UniFi AC Mesh Pro", 2.18, 5.2, 16.0, 20.0),
            new BaseStationInput("Cambium ePMP 1000 C050900A021A", 6.12, 2.5, 10.0, 17.0)
    );

    public static List<BaseStationInput> getAllEquipment() {
        return new ArrayList<>(ALL_EQUIPMENT);
    }

    public static List<BaseStationInput> getRecommendedEquipment() {
        return Arrays.asList(ALL_EQUIPMENT.get(0), ALL_EQUIPMENT.get(1), ALL_EQUIPMENT.get(2));
    }

    public static void displayEquipment() {
        System.out.println("\nДОСТУПНОЕ ОБОРУДОВАНИЕ:");
        for (int i = 0; i < ALL_EQUIPMENT.size(); i++) {
            BaseStationInput eq = ALL_EQUIPMENT.get(i);
            System.out.printf("%d. %s (%.2f км², HO: %.1f-%.1f)\n",
                    i + 1, eq.getName(), eq.getCoverageArea(),
                    eq.getMinHandover(), eq.getMaxHandover());
        }
    }
}