package com.tns.calculator.services;

import com.tns.calculator.models.*;
import com.tns.calculator.exceptions.InvalidInputException;
import java.util.*;

public class BaseStationCalculator {

    public double calculateServiceRadius(double area) {
        if (area <= 0) throw new InvalidInputException("Площадь должна быть положительной");
        return Math.sqrt(area / Math.PI);
    }

    public double calculateBaseStationRadius(double coverageArea) {
        if (coverageArea <= 0) throw new InvalidInputException("Площадь покрытия должна быть положительной");
        return Math.sqrt(coverageArea / Math.PI);
    }

    public double calculateCellCount(double serviceRadius, double baseStationRadius,
                                     BuildingDensity buildingDensity) {
        if (serviceRadius <= 0 || baseStationRadius <= 0) {
            throw new InvalidInputException("Радиусы должны быть положительными");
        }
        return buildingDensity.getCoefficient() * Math.pow(serviceRadius / baseStationRadius, 2);
    }

    public double calculateAverageCellCount(double serviceRadius,
                                            List<BaseStationInput> baseStations,
                                            BuildingDensity buildingDensity) {
        if (baseStations == null || baseStations.size() < 3) {
            throw new InvalidInputException("Нужно минимум 3 базовые станции");
        }

        double total = 0;
        for (BaseStationInput station : baseStations) {
            double radius = calculateBaseStationRadius(station.getCoverageArea());
            total += calculateCellCount(serviceRadius, radius, buildingDensity);
        }
        return total / baseStations.size();
    }

    public double calculateClusterSize(double D1, double D2, double D3) {
        if (D1 <= 0 || D2 <= 0 || D3 <= 0) {
            throw new InvalidInputException("Диаметры должны быть положительными");
        }
        return Math.pow(D1, 5.0/2.0) + Math.pow(D2, 3.0/2.0) + Math.pow(D3, 1.0/2.0);
    }

    public double calculateClusterSize(List<BaseStationInput> baseStations) {
        if (baseStations == null || baseStations.size() < 3) {
            throw new InvalidInputException("Нужно минимум 3 базовые станции");
        }

        List<Double> diameters = new ArrayList<>();
        for (BaseStationInput station : baseStations) {
            diameters.add(station.getDiameter());
        }
        diameters.sort(Collections.reverseOrder());

        return calculateClusterSize(diameters.get(0), diameters.get(1), diameters.get(2));
    }

    public double calculateHandoverCoefficient(double districtHandover,
                                               List<BaseStationInput> baseStations) {
        for (BaseStationInput station : baseStations) {
            if (districtHandover < station.getMinHandover()) {
                return 1.4;
            }
        }
        return 1.0;
    }

    public double calculateBaseStationsForDistrict(District district,
                                                   List<BaseStationInput> baseStations) {
        double serviceRadius = calculateServiceRadius(district.getArea());
        double averageL = calculateAverageCellCount(serviceRadius, baseStations,
                district.getBuildingDensity());
        double clusterSize = calculateClusterSize(baseStations);
        double handoverCoefficient = calculateHandoverCoefficient(
                district.getHandoverRate(), baseStations);

        double baseStationsCount = (averageL / clusterSize) * handoverCoefficient;
        return Math.ceil(baseStationsCount);
    }

    public double calculateTotalBaseStations(List<District> districts,
                                             List<BaseStationInput> baseStations) {
        double total = 0;
        for (District district : districts) {
            total += calculateBaseStationsForDistrict(district, baseStations);
        }
        return total;
    }
}