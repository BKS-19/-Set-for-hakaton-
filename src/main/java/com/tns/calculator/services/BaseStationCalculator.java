package com.tns.calculator.services;

import com.tns.calculator.models.*;
import java.util.List;

public class BaseStationCalculator {

    private final CoverageOptimizer coverageOptimizer = new CoverageOptimizer();

    public CalculationResult calculate(BaseStationInput input) {
        input.validate();

        double serviceArea = input.getServiceArea();
        double effectiveCoverage = input.getStationType().calculateEffectiveArea(input.getDensity());

        // Расчет радиуса покрытия
        double radius = Math.sqrt(effectiveCoverage / Math.PI);

        // Базовый расчет количества станций
        int basicStationsCount = (int) Math.ceil(serviceArea / effectiveCoverage);

        // Расчет с учетом хэндовера (15% перекрытие для плавного переключения)
        double handoverFactor = 0.85;
        int stationsWithHandover = (int) Math.ceil(serviceArea / (effectiveCoverage * handoverFactor));

        // Оптимальное количество станций с учетом минимизации пересечений
        int optimalStationsCount = calculateOptimalStationsCount(
                serviceArea, radius, input.getMinOverlapDistance());

        // Оптимальное размещение станций
        List<BaseStationLocation> stationPlacement = null;
        double coveredArea = 0;
        double totalOverlap = 0;

        if (input.isOptimizeCoverage()) {
            // Предполагаем квадратную зону обслуживания
            double sideLength = Math.sqrt(serviceArea);

            stationPlacement = coverageOptimizer.hexagonalPlacement(
                    sideLength, sideLength, radius, input.getStationType());

            // Корректируем количество станций по фактическому размещению
            optimalStationsCount = Math.max(optimalStationsCount, stationPlacement.size());

            coveredArea = coverageOptimizer.calculateCoveredArea(
                    stationPlacement, sideLength, sideLength);
            totalOverlap = coverageOptimizer.calculateTotalOverlap(stationPlacement);
        }

        return new CalculationResult(
                basicStationsCount,
                stationsWithHandover,
                optimalStationsCount,
                effectiveCoverage,
                radius,
                serviceArea,
                totalOverlap,
                coveredArea,
                stationPlacement,
                input
        );
    }

    /**
     * Расчет оптимального количества станций с учетом минимального пересечения
     */
    private int calculateOptimalStationsCount(double totalArea, double stationRadius, double minDistance) {
        // Гексагональная упаковка кругов - оптимальная для минимального пересечения
        double hexagonArea = (3 * Math.sqrt(3) / 2) * Math.pow(stationRadius * 0.9, 2);
        return (int) Math.ceil(totalArea / hexagonArea);
    }

    public static class CalculationResult {
        private final int basicStationsCount;
        private final int stationsWithHandover;
        private final int optimalStationsCount;
        private final double effectiveCoveragePerStation;
        private final double coverageRadius;
        private final double totalServiceArea;
        private final double totalOverlapArea;
        private final double actualCoveredArea;
        private final List<BaseStationLocation> stationPlacement;
        private final BaseStationInput input;

        public CalculationResult(int basicStationsCount, int stationsWithHandover,
                                 int optimalStationsCount, double effectiveCoveragePerStation,
                                 double coverageRadius, double totalServiceArea,
                                 double totalOverlapArea, double actualCoveredArea,
                                 List<BaseStationLocation> stationPlacement, BaseStationInput input) {
            this.basicStationsCount = basicStationsCount;
            this.stationsWithHandover = stationsWithHandover;
            this.optimalStationsCount = optimalStationsCount;
            this.effectiveCoveragePerStation = effectiveCoveragePerStation;
            this.coverageRadius = coverageRadius;
            this.totalServiceArea = totalServiceArea;
            this.totalOverlapArea = totalOverlapArea;
            this.actualCoveredArea = actualCoveredArea;
            this.stationPlacement = stationPlacement;
            this.input = input;
        }

        public void printReport() {
            System.out.println("\n" + "=".repeat(60));
            System.out.println("РАСЧЕТ БАЗОВЫХ СТАНЦИЙ С ОПТИМИЗАЦИЕЙ ПОКРЫТИЯ");
            System.out.println("=".repeat(60));

            // Основная информация
            System.out.printf("Зона обслуживания: %.2f км²%n", totalServiceArea);
            if (input.getDistrict() != null) {
                System.out.printf("Район: %s%n", input.getDistrict().getName());
            }
            System.out.printf("Тип БС: %s (%s)%n",
                    input.getStationType().getName(), input.getStationType().getStandard());
            System.out.printf("Радиус покрытия одной БС: %.2f км%n", coverageRadius);
            System.out.printf("Плотность застройки: %s%n", input.getDensity().getName());
            System.out.printf("Минимальное расстояние между БС: %.2f км%n", input.getMinOverlapDistance());

            System.out.println("\n" + "-".repeat(60));
            System.out.println("РЕЗУЛЬТАТЫ РАСЧЕТА:");
            System.out.println("-".repeat(60));

            System.out.printf("1. Базовый расчет: %d БС%n", basicStationsCount);
            System.out.printf("   (Площадь / Площадь_БС)%n");

            System.out.printf("2. С учетом хэндовера (15%%): %d БС%n", stationsWithHandover);
            System.out.printf("   (Для плавного переключения между БС)%n");

            System.out.printf("3. Оптимальное размещение: %d БС%n", optimalStationsCount);
            System.out.printf("   (Минимизация пересечений покрытия)%n");

            if (stationPlacement != null && !stationPlacement.isEmpty()) {
                System.out.println("\n" + "-".repeat(60));
                System.out.println("АНАЛИЗ ПОКРЫТИЯ:");
                System.out.println("-".repeat(60));

                double coverageEfficiency = (actualCoveredArea / totalServiceArea) * 100;
                double overlapPercentage = (totalOverlapArea / totalServiceArea) * 100;

                System.out.printf("Покрытая площадь: %.2f км² (%.1f%% от общей)%n",
                        actualCoveredArea, coverageEfficiency);
                System.out.printf("Суммарная площадь пересечений: %.2f км² (%.1f%% от общей)%n",
                        totalOverlapArea, overlapPercentage);

                System.out.printf("\nЭффективность покрытия: %s%n",
                        getEfficiencyRating(coverageEfficiency, overlapPercentage));

                // Вывод расположения станций
                System.out.println("\n" + "-".repeat(60));
                System.out.println("РАСПОЛОЖЕНИЕ БАЗОВЫХ СТАНЦИЙ:");
                System.out.println("-".repeat(60));

                for (int i = 0; i < Math.min(10, stationPlacement.size()); i++) {
                    System.out.println(stationPlacement.get(i));
                }
                if (stationPlacement.size() > 10) {
                    System.out.printf("... и ещё %d станций%n", stationPlacement.size() - 10);
                }

                // Визуализация
                System.out.println("\nХотите увидеть визуализацию размещения? (да/нет): ");
            }

            System.out.println("\n" + "=".repeat(60));
            System.out.println("РЕКОМЕНДАЦИЯ: Установить " + optimalStationsCount + " базовых станций");
            System.out.println("=".repeat(60));
        }

        private String getEfficiencyRating(double coverage, double overlap) {
            if (coverage >= 95 && overlap <= 10) return "ОТЛИЧНО";
            if (coverage >= 90 && overlap <= 15) return "ХОРОШО";
            if (coverage >= 85 && overlap <= 20) return "УДОВЛЕТВОРИТЕЛЬНО";
            return "ТРЕБУЕТСЯ ОПТИМИЗАЦИЯ";
        }

        // Геттеры
        public int getBasicStationsCount() { return basicStationsCount; }
        public int getStationsWithHandover() { return stationsWithHandover; }
        public int getOptimalStationsCount() { return optimalStationsCount; }
        public double getEffectiveCoveragePerStation() { return effectiveCoveragePerStation; }
        public double getCoverageRadius() { return coverageRadius; }
        public double getTotalServiceArea() { return totalServiceArea; }
        public double getTotalOverlapArea() { return totalOverlapArea; }
        public double getActualCoveredArea() { return actualCoveredArea; }
        public List<BaseStationLocation> getStationPlacement() { return stationPlacement; }
    }
}