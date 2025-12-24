package com.tns.calculator.services;

import com.tns.calculator.models.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class BaseStationCalculatorTest {

    @Test
    public void testCalculateAdmiralteyskiyWithWOP() {
        BaseStationCalculator calculator = new BaseStationCalculator();
        BaseStationInput input = new BaseStationInput();
        input.setDistrict(District.ADMIRALTEYSKIY);
        input.setStationType(BaseStationType.WOP_12ac_LR);

        BaseStationCalculator.CalculationResult result = calculator.calculate(input);

        assertNotNull(result);
        assertTrue(result.getStationsWithHandover() > 0);
        assertEquals(13.82, result.getTotalServiceArea(), 0.01);
    }

    @Test
    public void testCalculateVasileostrovskiyWithCisco() {
        BaseStationCalculator calculator = new BaseStationCalculator();
        BaseStationInput input = new BaseStationInput();
        input.setDistrict(District.VASILEOSTROVSKIY);
        input.setStationType(BaseStationType.CISCO_IW3702);

        BaseStationCalculator.CalculationResult result = calculator.calculate(input);

        assertNotNull(result);
        assertTrue(result.getStationsWithHandover() > 0);
        assertEquals(19.81, result.getTotalServiceArea(), 0.01);
    }

    @Test
    public void testCalculateWithCustomArea() {
        BaseStationCalculator calculator = new BaseStationCalculator();
        BaseStationInput input = new BaseStationInput();
        input.setArea(50.0);
        input.setStationType(BaseStationType.LITEBEAM_5AC);
        input.setDensity(BuildingDensity.MEDIUM);

        BaseStationCalculator.CalculationResult result = calculator.calculate(input);

        assertNotNull(result);
        assertTrue(result.getStationsWithHandover() > 0);
        assertEquals(50.0, result.getTotalServiceArea(), 0.01);
    }

    @Test
    public void testInvalidInputNoStationType() {
        BaseStationCalculator calculator = new BaseStationCalculator();
        BaseStationInput input = new BaseStationInput();
        input.setArea(10.0);
        // Не задан тип станции

        assertThrows(IllegalArgumentException.class, () -> calculator.calculate(input));
    }

    @Test
    public void testInvalidInputNoArea() {
        BaseStationCalculator calculator = new BaseStationCalculator();
        BaseStationInput input = new BaseStationInput();
        input.setStationType(BaseStationType.WOP_12ac_LR);
        // Не задана площадь

        assertThrows(IllegalStateException.class, () -> calculator.calculate(input));
    }

    public static void main(String[] args) {
        // Запуск тестов вручную
        BaseStationCalculatorTest test = new BaseStationCalculatorTest();

        System.out.println("Запуск тестов системы расчета БС...\n");

        try {
            test.testCalculateAdmiralteyskiyWithWOP();
            System.out.println("✓ Тест Адмиралтейского района пройден");

            test.testCalculateVasileostrovskiyWithCisco();
            System.out.println("✓ Тест Василеостровского района пройден");

            test.testCalculateWithCustomArea();
            System.out.println("✓ Тест произвольной площади пройден");

            test.testInvalidInputNoStationType();
            System.out.println("✓ Тест невалидного ввода (без типа станции) пройден");

            test.testInvalidInputNoArea();
            System.out.println("✓ Тест невалидного ввода (без площади) пройден");

            System.out.println("\n✅ Все тесты пройдены успешно!");
        } catch (AssertionError e) {
            System.err.println("\n❌ Ошибка в тесте: " + e.getMessage());
        }
    }
}