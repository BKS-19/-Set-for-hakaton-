package com.tns.calculator;

import com.tns.calculator.models.*;
import com.tns.calculator.services.*;
import java.util.*;

public class ConsoleInterface {
    private Scanner scanner;
    private BaseStationCalculator calculator;

    public ConsoleInterface() {
        scanner = new Scanner(System.in);
        calculator = new BaseStationCalculator();
    }

    public void run() {
        System.out.println("========================================");
        System.out.println("КАЛЬКУЛЯТОР БАЗОВЫХ СТАНЦИЙ ТНС");
        System.out.println("========================================\n");

        // Показываем оборудование
        EquipmentDatabase.displayEquipment();

        // Используем рекомендованное оборудование
        List<BaseStationInput> equipment = EquipmentDatabase.getRecommendedEquipment();
        System.out.println("\nИспользуется рекомендованное оборудование:");
        for (BaseStationInput eq : equipment) {
            System.out.println("  • " + eq.getName());
        }

        // Ввод данных по районам
        List<District> districts = new ArrayList<>();

        System.out.println("\n═══════════════════════════════════════");
        System.out.println("ВВОД ДАННЫХ ПО РАЙОНАМ");
        System.out.println("═══════════════════════════════════════");

        // Адмиралтейский район
        System.out.println("\n📍 Адмиралтейский район");
        System.out.println("Площадь: 13.82 км²");
        System.out.print("Введите показатель хэндовера: ");
        double handover1 = Double.parseDouble(scanner.nextLine());
        districts.add(new District("Адмиралтейский", 13.82, handover1, BuildingDensity.DENSE_URBAN));

        // Василеостровский район
        System.out.println("\n📍 Василеостровский район");
        System.out.println("Площадь: 21.49 км²");
        System.out.print("Введите показатель хэндовера: ");
        double handover2 = Double.parseDouble(scanner.nextLine());
        districts.add(new District("Василеостровский", 21.49, handover2, BuildingDensity.DENSE_URBAN));

        // Дополнительные районы
        System.out.print("\nДобавить дополнительные районы? (да/нет): ");
        if (scanner.nextLine().equalsIgnoreCase("да")) {
            while (true) {
                System.out.print("\nВведите название района (или 'стоп'): ");
                String name = scanner.nextLine();
                if (name.equalsIgnoreCase("стоп")) break;

                System.out.print("Введите площадь (км²): ");
                double area = Double.parseDouble(scanner.nextLine());

                System.out.print("Введите показатель хэндовера: ");
                double handover = Double.parseDouble(scanner.nextLine());

                System.out.println("Выберите тип застройки:");
                System.out.println("1. Плотная городская");
                System.out.println("2. Средняя городская");
                System.out.println("3. Сельская");
                System.out.print("Ваш выбор: ");

                BuildingDensity density;
                switch (scanner.nextLine()) {
                    case "1": density = BuildingDensity.DENSE_URBAN; break;
                    case "2": density = BuildingDensity.MEDIUM_URBAN; break;
                    case "3": density = BuildingDensity.RURAL; break;
                    default: density = BuildingDensity.DENSE_URBAN;
                }

                districts.add(new District(name, area, handover, density));
                System.out.println("✅ Район добавлен");
            }
        }

        // Расчет и вывод результатов
        showResults(districts, equipment);

        scanner.close();
    }

    private void showResults(List<District> districts, List<BaseStationInput> equipment) {
        System.out.println("\n═══════════════════════════════════════");
        System.out.println("РЕЗУЛЬТАТЫ РАСЧЕТА");
        System.out.println("═══════════════════════════════════════\n");

        System.out.println("Параметры расчета:");
        System.out.println("• Используется оборудование: " + equipment.size() + " БС");

        // Расчет кластера
        double clusterSize = calculator.calculateClusterSize(equipment);
        System.out.println("• Размер кластера (C): " + String.format("%.2f", clusterSize));

        System.out.println("\n📊 РЕЗУЛЬТАТЫ ПО РАЙОНАМ:");
        System.out.println("───────────────────────");

        double totalBaseStations = 0;

        for (District district : districts) {
            double baseStations = calculator.calculateBaseStationsForDistrict(district, equipment);

            System.out.println("\n📍 " + district.getName() + " район:");
            System.out.println("  • Площадь: " + district.getArea() + " км²");
            System.out.println("  • Хэндовер: " + district.getHandoverRate());
            System.out.println("  • Застройка: " + district.getBuildingDensity().getDescription());

            // Проверка хэндовера
            boolean handoverIssue = false;
            for (BaseStationInput eq : equipment) {
                if (district.getHandoverRate() < eq.getMinHandover()) {
                    handoverIssue = true;
                    break;
                }
            }

            if (handoverIssue) {
                System.out.println("  ⚠ Внимание: низкий показатель хэндовера!");
                System.out.println("    (применен коэффициент 1.4)");
            }

            System.out.println("  • Требуется БС: " + (int)baseStations + " шт.");
            totalBaseStations += baseStations;
        }

        System.out.println("\n═══════════════════════════════════════");
        System.out.println("ИТОГО: " + (int)totalBaseStations + " базовых станций");
        System.out.println("═══════════════════════════════════════\n");

        // Рекомендации
        System.out.println("💡 РЕКОМЕНДАЦИИ:");
        System.out.println("• Закупить " + (int)Math.ceil(totalBaseStations * 1.1) + " БС (с запасом 10%)");
        System.out.println("• Сроки установки: апрель-сентябрь 2022");
        System.out.println("• Приоритет: Адмиралтейский район");
    }

    public static void main(String[] args) {
        ConsoleInterface app = new ConsoleInterface();
        app.run();
    }
}