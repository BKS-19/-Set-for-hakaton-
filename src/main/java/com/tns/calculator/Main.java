package com.tns.calculator;

import com.tns.calculator.models.*;
import com.tns.calculator.services.*;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        EquipmentDatabase database = new EquipmentDatabase();
        BaseStationCalculator calculator = new BaseStationCalculator();
        CoverageOptimizer optimizer = new CoverageOptimizer();

        System.out.println("=".repeat(70));
        System.out.println("СИСТЕМА РАСЧЕТА БАЗОВЫХ СТАНЦИЙ С ОПТИМИЗАЦИЕЙ ПОКРЫТИЯ");
        System.out.println("ТНС - Санкт-Петербург 2022");
        System.out.println("=".repeat(70));

        boolean running = true;

        while (running) {
            try {
                BaseStationInput input = new BaseStationInput();

                // Выбор типа ввода
                System.out.println("\n" + "-".repeat(70));
                System.out.println("ВЫБОР ЗОНЫ ОБСЛУЖИВАНИЯ:");
                System.out.println("-".repeat(70));
                System.out.println("1. Адмиралтейский район (13.82 км², высокая плотность)");
                System.out.println("2. Василеостровский район (19.81 км², средняя плотность)");
                System.out.println("3. Ввести площадь вручную");
                System.out.println("4. Ввести радиус зоны");
                System.out.print("Ваш выбор (1-4): ");

                int choice = Integer.parseInt(scanner.nextLine());

                switch (choice) {
                    case 1 -> input.setDistrict(District.ADMIRALTEYSKIY);
                    case 2 -> input.setDistrict(District.VASILEOSTROVSKIY);
                    case 3 -> {
                        System.out.print("Введите площадь зоны обслуживания (км²): ");
                        double area = Double.parseDouble(scanner.nextLine());
                        input.setArea(area);

                        System.out.println("\nВыберите плотность застройки:");
                        BuildingDensity[] densities = BuildingDensity.values();
                        for (int i = 0; i < densities.length; i++) {
                            System.out.printf("%d. %s (коэфф. %.1f)%n",
                                    i + 1, densities[i].getName(), densities[i].getCoefficient());
                        }
                        System.out.print("Ваш выбор: ");
                        int densityChoice = Integer.parseInt(scanner.nextLine());
                        input.setDensity(densities[densityChoice - 1]);
                    }
                    case 4 -> {
                        System.out.print("Введите радиус зоны обслуживания (км): ");
                        double radius = Double.parseDouble(scanner.nextLine());
                        input.setRadius(radius);

                        System.out.println("\nВыберите плотность застройки:");
                        BuildingDensity[] densities = BuildingDensity.values();
                        for (int i = 0; i < densities.length; i++) {
                            System.out.printf("%d. %s (коэфф. %.1f)%n",
                                    i + 1, densities[i].getName(), densities[i].getCoefficient());
                        }
                        System.out.print("Ваш выбор: ");
                        int densityChoice = Integer.parseInt(scanner.nextLine());
                        input.setDensity(densities[densityChoice - 1]);
                    }
                    default -> {
                        System.out.println("Неверный выбор!");
                        continue;
                    }
                }

                // Настройка параметров оптимизации
                System.out.println("\n" + "-".repeat(70));
                System.out.println("НАСТРОЙКА ПАРАМЕТРОВ ОПТИМИЗАЦИИ:");
                System.out.println("-".repeat(70));

                System.out.print("Минимальное расстояние между БС (км) [0.2]: ");
                String minDistInput = scanner.nextLine();
                if (!minDistInput.isEmpty()) {
                    input.setMinOverlapDistance(Double.parseDouble(minDistInput));
                }

                System.out.print("Оптимизировать размещение для минимального пересечения? (да/нет) [да]: ");
                String optimizeInput = scanner.nextLine();
                input.setOptimizeCoverage(!optimizeInput.equalsIgnoreCase("нет"));

                // Выбор оборудования
                System.out.println("\n" + "-".repeat(70));
                System.out.println("ВЫБОР ОБОРУДОВАНИЯ:");
                System.out.println("-".repeat(70));
                database.displayAllEquipment();

                System.out.print("\nВыберите тип оборудования (1-5): ");
                int equipmentChoice = Integer.parseInt(scanner.nextLine());

                if (equipmentChoice < 1 || equipmentChoice > BaseStationType.values().length) {
                    System.out.println("Неверный выбор оборудования!");
                    continue;
                }

                input.setStationType(BaseStationType.values()[equipmentChoice - 1]);

                // Расчет
                System.out.println("\n" + "=".repeat(70));
                System.out.println("ВЫПОЛНЕНИЕ РАСЧЕТА...");
                System.out.println("=".repeat(70));

                BaseStationCalculator.CalculationResult result = calculator.calculate(input);
                result.printReport();

                // Дополнительная визуализация
                if (result.getStationPlacement() != null && !result.getStationPlacement().isEmpty()) {
                    System.out.print("\nПоказать визуализацию размещения? (да/нет): ");
                    String showViz = scanner.nextLine();

                    if (showViz.equalsIgnoreCase("да")) {
                        double sideLength = Math.sqrt(result.getTotalServiceArea());
                        optimizer.visualizePlacement(
                                result.getStationPlacement(),
                                sideLength,
                                sideLength);
                    }
                }

                // Продолжить или выйти
                System.out.println("\n" + "=".repeat(70));
                System.out.print("Выполнить еще один расчет? (да/нет): ");
                String answer = scanner.nextLine().toLowerCase();
                if (!answer.equals("да") && !answer.equals("д")) {
                    running = false;
                }

            } catch (NumberFormatException e) {
                System.out.println("Ошибка: введите корректное число!");
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("Ошибка ввода: " + e.getMessage());
            } catch (Exception e) {
                System.out.println("Неожиданная ошибка: " + e.getMessage());
                e.printStackTrace();
            }
        }

        System.out.println("\n" + "=".repeat(70));
        System.out.println("Спасибо за использование системы расчета ТНС!");
        System.out.println("=".repeat(70));
        scanner.close();
    }
}