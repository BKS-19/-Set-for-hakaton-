package com.tns.calculator;

/**
 * Главный класс для запуска программы
 */
public class Main {
    public static void main(String[] args) {
        System.out.println("==========================================");
        System.out.println("Система расчета базовых станций ТНС");
        System.out.println("Версия 1.0");
        System.out.println("==========================================\n");

        ConsoleInterface console = new ConsoleInterface();
        console.run();
    }
}