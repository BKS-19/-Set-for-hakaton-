package com.tns.calculator.services;

import com.tns.calculator.models.BaseStationType;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class EquipmentDatabase {

    public List<BaseStationType> getAllEquipment() {
        return Arrays.asList(BaseStationType.values());
    }

    public BaseStationType getEquipmentByName(String name) {
        return Arrays.stream(BaseStationType.values())
                .filter(e -> e.getName().equalsIgnoreCase(name))
                .findFirst()
                .orElse(null);
    }

    public List<BaseStationType> getEquipmentByStandard(String standard) {
        return Arrays.stream(BaseStationType.values())
                .filter(e -> e.getStandard().equalsIgnoreCase(standard))
                .collect(Collectors.toList());
    }

    public void displayAllEquipment() {
        System.out.println("\n=== ДОСТУПНОЕ ОБОРУДОВАНИЕ ===");
        for (int i = 0; i < BaseStationType.values().length; i++) {
            BaseStationType equipment = BaseStationType.values()[i];
            System.out.printf("%d. %s%n", i + 1, equipment.toString());
        }
    }
}