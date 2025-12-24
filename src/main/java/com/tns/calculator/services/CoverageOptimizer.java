package com.tns.calculator.services;

import com.tns.calculator.models.*;
import java.util.*;

public class CoverageOptimizer {

    /**
     * Оптимальное размещение базовых станций с минимальным пересечением
     */
    public List<BaseStationLocation> optimizePlacement(
            double areaWidth,
            double areaHeight,
            int numberOfStations,
            double stationRadius,
            BaseStationType stationType,
            double minDistance) {

        List<BaseStationLocation> stations = new ArrayList<>();
        Random random = new Random();
        int maxAttempts = 1000;

        for (int i = 0; i < numberOfStations; i++) {
            int attempts = 0;
            boolean placed = false;

            while (!placed && attempts < maxAttempts) {
                // Генерируем случайные координаты
                double x = random.nextDouble() * areaWidth;
                double y = random.nextDouble() * areaHeight;

                BaseStationLocation newStation = new BaseStationLocation(
                        i + 1, x, y, stationRadius, stationType);

                // Проверяем пересечения с уже размещенными станциями
                boolean overlaps = false;
                for (BaseStationLocation existing : stations) {
                    if (newStation.overlapsWith(existing, minDistance)) {
                        overlaps = true;
                        break;
                    }
                }

                if (!overlaps) {
                    stations.add(newStation);
                    placed = true;
                }

                attempts++;
            }

            // Если не удалось разместить без пересечений, размещаем с минимальным пересечением
            if (!placed) {
                double bestX = 0, bestY = 0;
                double minOverlap = Double.MAX_VALUE;

                // Пробуем разместить на сетке
                int gridSize = 20;
                for (int gx = 0; gx < gridSize; gx++) {
                    for (int gy = 0; gy < gridSize; gy++) {
                        double x = (gx / (double) gridSize) * areaWidth;
                        double y = (gy / (double) gridSize) * areaHeight;

                        BaseStationLocation candidate = new BaseStationLocation(
                                i + 1, x, y, stationRadius, stationType);

                        double totalOverlap = 0;
                        for (BaseStationLocation existing : stations) {
                            totalOverlap += candidate.overlapArea(existing);
                        }

                        if (totalOverlap < minOverlap) {
                            minOverlap = totalOverlap;
                            bestX = x;
                            bestY = y;
                        }
                    }
                }

                stations.add(new BaseStationLocation(
                        i + 1, bestX, bestY, stationRadius, stationType));
            }
        }

        return stations;
    }

    /**
     * Гексагональное размещение (оптимальное для минимального пересечения)
     */
    public List<BaseStationLocation> hexagonalPlacement(
            double areaWidth,
            double areaHeight,
            double stationRadius,
            BaseStationType stationType) {

        List<BaseStationLocation> stations = new ArrayList<>();

        // Расстояние между центрами для гексагональной упаковки
        double centerDistance = stationRadius * 2 * 0.866; // √3/2 ≈ 0.866

        int id = 1;
        double ySpacing = stationRadius * 1.5;

        for (double y = stationRadius; y < areaHeight; y += ySpacing) {
            double xOffset = (Math.round(y / ySpacing) % 2 == 0) ? stationRadius : stationRadius * 2;

            for (double x = xOffset; x < areaWidth; x += centerDistance) {
                if (x <= areaWidth - stationRadius && y <= areaHeight - stationRadius) {
                    stations.add(new BaseStationLocation(id++, x, y, stationRadius, stationType));
                }
            }
        }

        return stations;
    }

    /**
     * Расчет суммарной площади пересечений
     */
    public double calculateTotalOverlap(List<BaseStationLocation> stations) {
        double totalOverlap = 0;

        for (int i = 0; i < stations.size(); i++) {
            for (int j = i + 1; j < stations.size(); j++) {
                totalOverlap += stations.get(i).overlapArea(stations.get(j));
            }
        }

        return totalOverlap;
    }

    /**
     * Расчет покрытой площади
     */
    public double calculateCoveredArea(List<BaseStationLocation> stations,
                                       double areaWidth,
                                       double areaHeight) {
        // Упрощенный расчет: проверка точек на сетке
        int gridPoints = 100;
        int coveredPoints = 0;

        for (int gx = 0; gx < gridPoints; gx++) {
            for (int gy = 0; gy < gridPoints; gy++) {
                double x = (gx / (double) gridPoints) * areaWidth;
                double y = (gy / (double) gridPoints) * areaHeight;

                boolean covered = false;
                for (BaseStationLocation station : stations) {
                    double dx = x - station.getX();
                    double dy = y - station.getY();
                    double distance = Math.sqrt(dx * dx + dy * dy);

                    if (distance <= station.getRadius()) {
                        covered = true;
                        break;
                    }
                }

                if (covered) coveredPoints++;
            }
        }

        double totalArea = areaWidth * areaHeight;
        return totalArea * (coveredPoints / (double) (gridPoints * gridPoints));
    }

    /**
     * Визуализация размещения станций
     */
    public void visualizePlacement(List<BaseStationLocation> stations,
                                   double areaWidth,
                                   double areaHeight) {
        System.out.println("\n=== ВИЗУАЛИЗАЦИЯ РАЗМЕЩЕНИЯ БАЗОВЫХ СТАНЦИЙ ===");
        System.out.println("Масштаб: 1 символ ≈ " + String.format("%.1f", areaWidth/50) + " км");

        int width = 50;
        int height = 25;

        char[][] grid = new char[height][width];

        // Инициализация сетки
        for (int i = 0; i < height; i++) {
            for (int j = 0; j < width; j++) {
                grid[i][j] = '·';
            }
        }

        // Отображение станций
        for (BaseStationLocation station : stations) {
            int centerX = (int) ((station.getX() / areaWidth) * width);
            int centerY = (int) ((station.getY() / areaHeight) * height);
            int radiusCells = (int) ((station.getRadius() / areaWidth) * width);

            // Рисуем окружность станции
            for (int dy = -radiusCells; dy <= radiusCells; dy++) {
                for (int dx = -radiusCells; dx <= radiusCells; dx++) {
                    int x = centerX + dx;
                    int y = centerY + dy;

                    if (x >= 0 && x < width && y >= 0 && y < height) {
                        double distance = Math.sqrt(dx*dx + dy*dy);
                        if (distance <= radiusCells) {
                            char current = grid[y][x];
                            if (current == '·') {
                                grid[y][x] = '○'; // Покрытие одной станции
                            } else if (current == '○') {
                                grid[y][x] = '●'; // Перекрытие покрытия
                            }
                        }
                    }
                }
            }

            // Отмечаем центр станции
            if (centerX >= 0 && centerX < width && centerY >= 0 && centerY < height) {
                grid[centerY][centerX] = '◉';
            }
        }

        // Вывод сетки
        for (int i = 0; i < height; i++) {
            for (int j = 0; j < width; j++) {
                System.out.print(grid[i][j] + " ");
            }
            System.out.println();
        }

        System.out.println("\nУсловные обозначения:");
        System.out.println("· - Непокрытая территория");
        System.out.println("○ - Покрытие одной БС");
        System.out.println("● - Перекрытие покрытия (хэндовер)");
        System.out.println("◉ - Центр базовой станции");
    }
}