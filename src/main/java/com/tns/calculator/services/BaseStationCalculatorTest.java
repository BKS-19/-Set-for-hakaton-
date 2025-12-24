package com.tns.calculator.services;

import com.tns.calculator.models.*;
import com.tns.calculator.exceptions.InvalidInputException;
import java.util.*;

public class BaseStationCalculatorTest {

    private static int passedTests = 0;
    private static int totalTests = 0;

    public static void main(String[] args) {
        System.out.println("========================================");
        System.out.println("UNIT-ТЕСТЫ КАЛЬКУЛЯТОРА БАЗОВЫХ СТАНЦИЙ");
        System.out.println("10+ тестов согласно ТЗ");
        System.out.println("========================================\n");

        // Запускаем все тесты
        testCalculateServiceRadius();
        testCalculateServiceRadius_ZeroArea();
        testCalculateBaseStationRadius();
        testCalculateCellCount();
        testCalculateAverageCellCount();
        testCalculateClusterSize();
        testHandoverCoefficient_BelowLimit();
        testHandoverCoefficient_AboveLimit();
        testCalculateBaseStationsForDistrict();
        testCalculateTotalBaseStations();
        testInvalidInputException();
        testBuildingDensityCoefficients();
        testEquipmentDatabase();

        System.out.println("\n═══════════════════════════════════════");
        System.out.println("РЕЗУЛЬТАТЫ ТЕСТИРОВАНИЯ:");
        System.out.println("Всего тестов: " + totalTests);
        System.out.println("Пройдено: " + passedTests);
        System.out.println("Не пройдено: " + (totalTests - passedTests));
        System.out.println("═══════════════════════════════════════\n");

        if (passedTests == totalTests) {
            System.out.println("✅ ВСЕ ТЕСТЫ ПРОЙДЕНЫ УСПЕШНО!");
        } else {
            System.out.println("⚠ Некоторые тесты не пройдены");
        }
    }

    // Тест 1: Расчет радиуса зоны обслуживания
    private static void testCalculateServiceRadius() {
        totalTests++;
        System.out.print("1. Расчет радиуса зоны обслуживания... ");

        try {
            BaseStationCalculator calculator = new BaseStationCalculator();
            double area = 78.5398; // π * 5²
            double radius = calculator.calculateServiceRadius(area);

            if (Math.abs(radius - 5.0) < 0.01) {
                System.out.println("✓ ПРОЙДЕН");
                passedTests++;
            } else {
                System.out.println("✗ НЕ ПРОЙДЕН (ожидалось 5.0, получено " + radius + ")");
            }
        } catch (Exception e) {
            System.out.println("✗ НЕ ПРОЙДЕН (ошибка: " + e.getMessage() + ")");
        }
    }

    // Тест 2: Обработка нулевой площади
    private static void testCalculateServiceRadius_ZeroArea() {
        totalTests++;
        System.out.print("2. Обработка нулевой площади... ");

        try {
            BaseStationCalculator calculator = new BaseStationCalculator();
            calculator.calculateServiceRadius(0);
            System.out.println("✗ НЕ ПРОЙДЕН (не выброшено исключение)");
        } catch (InvalidInputException e) {
            System.out.println("✓ ПРОЙДЕН");
            passedTests++;
        } catch (Exception e) {
            System.out.println("✗ НЕ ПРОЙДЕН (ошибка: " + e.getMessage() + ")");
        }
    }

    // Тест 3: Расчет радиуса покрытия БС
    private static void testCalculateBaseStationRadius() {
        totalTests++;
        System.out.print("3. Расчет радиуса покрытия БС... ");

        try {
            BaseStationCalculator calculator = new BaseStationCalculator();
            double coverageArea = 28.2743; // π * 3²
            double radius = calculator.calculateBaseStationRadius(coverageArea);

            if (Math.abs(radius - 3.0) < 0.01) {
                System.out.println("✓ ПРОЙДЕН");
                passedTests++;
            } else {
                System.out.println("✗ НЕ ПРОЙДЕН (ожидалось 3.0, получено " + radius + ")");
            }
        } catch (Exception e) {
            System.out.println("✗ НЕ ПРОЙДЕН (ошибка: " + e.getMessage() + ")");
        }
    }

    // Тест 4: Расчет количества сот
    private static void testCalculateCellCount() {
        totalTests++;
        System.out.print("4. Расчет количества сот... ");

        try {
            BaseStationCalculator calculator = new BaseStationCalculator();
            double serviceRadius = 10.0;
            double baseStationRadius = 2.0;
            double cellCount = calculator.calculateCellCount(
                    serviceRadius, baseStationRadius, BuildingDensity.DENSE_URBAN);

            // K=1.21, (10/2)²=25, 1.21*25=30.25
            if (Math.abs(cellCount - 30.25) < 0.01) {
                System.out.println("✓ ПРОЙДЕН");
                passedTests++;
            } else {
                System.out.println("✗ НЕ ПРОЙДЕН (ожидалось 30.25, получено " + cellCount + ")");
            }
        } catch (Exception e) {
            System.out.println("✗ НЕ ПРОЙДЕН (ошибка: " + e.getMessage() + ")");
        }
    }

    // Тест 5: Расчет среднего количества сот
    private static void testCalculateAverageCellCount() {
        totalTests++;
        System.out.print("5. Расчет среднего количества сот... ");

        try {
            BaseStationCalculator calculator = new BaseStationCalculator();
            List<BaseStationInput> stations = Arrays.asList(
                    new BaseStationInput("БС1", 10.0, 2.6, 12.0, 18.0),
                    new BaseStationInput("БС2", 8.0, 3.2, 14.0, 20.0),
                    new BaseStationInput("БС3", 6.0, 5.0, 11.0, 19.0)
            );

            double serviceRadius = 8.0;
            double average = calculator.calculateAverageCellCount(
                    serviceRadius, stations, BuildingDensity.DENSE_URBAN);

            if (average > 0) {
                System.out.println("✓ ПРОЙДЕН (среднее = " + String.format("%.2f", average) + ")");
                passedTests++;
            } else {
                System.out.println("✗ НЕ ПРОЙДЕН");
            }
        } catch (Exception e) {
            System.out.println("✗ НЕ ПРОЙДЕН (ошибка: " + e.getMessage() + ")");
        }
    }

    // Тест 6: Расчет размера кластера
    private static void testCalculateClusterSize() {
        totalTests++;
        System.out.print("6. Расчет размера кластера... ");

        try {
            BaseStationCalculator calculator = new BaseStationCalculator();
            double D1 = 3.0;
            double D2 = 2.0;
            double D3 = 1.0;
            double clusterSize = calculator.calculateClusterSize(D1, D2, D3);

            // Формула из ТЗ: C = D₁^(5/2) + D₂^(3/2) + D₃^(1/2)
            double expected = Math.pow(3, 2.5) + Math.pow(2, 1.5) + Math.sqrt(1);
            if (Math.abs(clusterSize - expected) < 0.01) {
                System.out.println("✓ ПРОЙДЕН (C = " + String.format("%.2f", clusterSize) + ")");
                passedTests++;
            } else {
                System.out.println("✗ НЕ ПРОЙДЕН");
            }
        } catch (Exception e) {
            System.out.println("✗ НЕ ПРОЙДЕН (ошибка: " + e.getMessage() + ")");
        }
    }

    // Тест 7: Хэндовер ниже допустимого (коэффициент 1.4)
    private static void testHandoverCoefficient_BelowLimit() {
        totalTests++;
        System.out.print("7. Хэндовер ниже допустимого (коэффициент 1.4)... ");

        try {
            BaseStationCalculator calculator = new BaseStationCalculator();
            List<BaseStationInput> stations = Arrays.asList(
                    new BaseStationInput("БС1", 10.0, 2.6, 15.0, 20.0),
                    new BaseStationInput("БС2", 8.0, 3.2, 15.0, 20.0),
                    new BaseStationInput("БС3", 6.0, 5.0, 15.0, 20.0)
            );

            double districtHandover = 12.0; // ниже минимального 15.0
            double coefficient = calculator.calculateHandoverCoefficient(districtHandover, stations);

            if (Math.abs(coefficient - 1.4) < 0.001) {
                System.out.println("✓ ПРОЙДЕН");
                passedTests++;
            } else {
                System.out.println("✗ НЕ ПРОЙДЕН (коэффициент: " + coefficient + ")");
            }
        } catch (Exception e) {
            System.out.println("✗ НЕ ПРОЙДЕН (ошибка: " + e.getMessage() + ")");
        }
    }

    // Тест 8: Хэндовер выше допустимого (коэффициент 1.0)
    private static void testHandoverCoefficient_AboveLimit() {
        totalTests++;
        System.out.print("8. Хэндовер выше допустимого (коэффициент 1.0)... ");

        try {
            BaseStationCalculator calculator = new BaseStationCalculator();
            List<BaseStationInput> stations = Arrays.asList(
                    new BaseStationInput("БС1", 10.0, 2.6, 12.0, 18.0),
                    new BaseStationInput("БС2", 8.0, 3.2, 14.0, 20.0),
                    new BaseStationInput("БС3", 6.0, 5.0, 11.0, 19.0)
            );

            double districtHandover = 16.0; // выше минимального
            double coefficient = calculator.calculateHandoverCoefficient(districtHandover, stations);

            if (Math.abs(coefficient - 1.0) < 0.001) {
                System.out.println("✓ ПРОЙДЕН");
                passedTests++;
            } else {
                System.out.println("✗ НЕ ПРОЙДЕН (коэффициент: " + coefficient + ")");
            }
        } catch (Exception e) {
            System.out.println("✗ НЕ ПРОЙДЕН (ошибка: " + e.getMessage() + ")");
        }
    }

    // Тест 9: Расчет БС для района
    private static void testCalculateBaseStationsForDistrict() {
        totalTests++;
        System.out.print("9. Расчет БС для района... ");

        try {
            BaseStationCalculator calculator = new BaseStationCalculator();
            District district = new District("Тестовый", 15.0, 16.0, BuildingDensity.DENSE_URBAN);
            List<BaseStationInput> stations = Arrays.asList(
                    new BaseStationInput("БС1", 10.0, 2.6, 12.0, 18.0),
                    new BaseStationInput("БС2", 8.0, 3.2, 14.0, 20.0),
                    new BaseStationInput("БС3", 6.0, 5.0, 11.0, 19.0)
            );

            double baseStations = calculator.calculateBaseStationsForDistrict(district, stations);

            if (baseStations > 0 && baseStations == Math.ceil(baseStations)) {
                System.out.println("✓ ПРОЙДЕН (требуется " + (int)baseStations + " БС)");
                passedTests++;
            } else {
                System.out.println("✗ НЕ ПРОЙДЕН (результат: " + baseStations + ")");
            }
        } catch (Exception e) {
            System.out.println("✗ НЕ ПРОЙДЕН (ошибка: " + e.getMessage() + ")");
        }
    }

    // Тест 10: Расчет общего количества БС
    private static void testCalculateTotalBaseStations() {
        totalTests++;
        System.out.print("10. Расчет общего количества БС... ");

        try {
            BaseStationCalculator calculator = new BaseStationCalculator();
            List<District> districts = Arrays.asList(
                    new District("Район 1", 15.0, 16.0, BuildingDensity.DENSE_URBAN),
                    new District("Район 2", 20.0, 14.0, BuildingDensity.MEDIUM_URBAN)
            );

            List<BaseStationInput> stations = Arrays.asList(
                    new BaseStationInput("БС1", 10.0, 2.6, 12.0, 18.0),
                    new BaseStationInput("БС2", 8.0, 3.2, 14.0, 20.0),
                    new BaseStationInput("БС3", 6.0, 5.0, 11.0, 19.0)
            );

            double total = calculator.calculateTotalBaseStations(districts, stations);

            if (total > 0) {
                System.out.println("✓ ПРОЙДЕН (всего " + (int)total + " БС)");
                passedTests++;
            } else {
                System.out.println("✗ НЕ ПРОЙДЕН");
            }
        } catch (Exception e) {
            System.out.println("✗ НЕ ПРОЙДЕН (ошибка: " + e.getMessage() + ")");
        }
    }

    // Тест 11: Проверка исключений
    private static void testInvalidInputException() {
        totalTests++;
        System.out.print("11. Проверка исключений... ");

        try {
            BaseStationCalculator calculator = new BaseStationCalculator();

            // Пытаемся рассчитать с отрицательной площадью
            try {
                calculator.calculateServiceRadius(-5.0);
                System.out.println("✗ НЕ ПРОЙДЕН (не выброшено исключение для отрицательной площади)");
                return;
            } catch (InvalidInputException e) {
                // Ожидаемое исключение
            }

            // Пытаемся рассчитать с нулевым диаметром
            try {
                calculator.calculateClusterSize(0, 1, 2);
                System.out.println("✗ НЕ ПРОЙДЕН (не выброшено исключение для нулевого диаметра)");
                return;
            } catch (InvalidInputException e) {
                // Ожидаемое исключение
            }

            System.out.println("✓ ПРОЙДЕН");
            passedTests++;

        } catch (Exception e) {
            System.out.println("✗ НЕ ПРОЙДЕН (ошибка: " + e.getMessage() + ")");
        }
    }

    // Тест 12: Проверка коэффициентов застройки
    private static void testBuildingDensityCoefficients() {
        totalTests++;
        System.out.print("12. Проверка коэффициентов застройки... ");

        try {
            if (BuildingDensity.DENSE_URBAN.getCoefficient() == 1.21 &&
                    BuildingDensity.MEDIUM_URBAN.getCoefficient() == 0.9 &&
                    BuildingDensity.RURAL.getCoefficient() == 0.47) {
                System.out.println("✓ ПРОЙДЕН");
                passedTests++;
            } else {
                System.out.println("✗ НЕ ПРОЙДЕН (неверные коэффициенты)");
            }
        } catch (Exception e) {
            System.out.println("✗ НЕ ПРОЙДЕН (ошибка: " + e.getMessage() + ")");
        }
    }

    // Тест 13: Проверка базы данных оборудования
    private static void testEquipmentDatabase() {
        totalTests++;
        System.out.print("13. Проверка базы данных оборудования... ");

        try {
            List<BaseStationInput> equipment = EquipmentDatabase.getAllEquipment();

            if (equipment.size() == 5) {
                System.out.println("✓ ПРОЙДЕН (найдено 5 единиц оборудования)");
                passedTests++;
            } else {
                System.out.println("✗ НЕ ПРОЙДЕН (ожидалось 5, найдено " + equipment.size() + ")");
            }
        } catch (Exception e) {
            System.out.println("✗ НЕ ПРОЙДЕН (ошибка: " + e.getMessage() + ")");
        }
    }
}