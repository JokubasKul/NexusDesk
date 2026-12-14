package nexusDesk.testing.controllers;

import nexusDesk.controllers.ConvertersController;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ConvertersControllerTest {

    private final ConvertersController controller = new ConvertersController();

    @Test
    void testLengthConversion() {
        assertEquals(1000, controller.convertLength(1, "Kilometers", "Meters"), 0.001);
    }

    @Test
    void testWeightConversion() {
        assertEquals(1000, controller.convertWeight(1, "Kilograms", "Grams"), 0.001);
    }

    @Test
    void testTemperatureConversion() {
        assertEquals(32, controller.convertTemperature(0, "Celsius", "Fahrenheit"), 0.001);
    }

    @Test
    void testTimeConversion() {
        assertEquals(3600, controller.convertTime(1, "Hours", "Seconds"), 0.001);
    }

    @Test
    void testDataSizeConversion() {
        assertEquals(1024, controller.convertDataSize(1, "Kilobytes", "Bytes"), 0.001);
    }

    @Test
    void testSpeedConversion() {
        assertEquals(36, controller.convertSpeed(10, "Meters per second","Kilometers per hour"), 0.001);
    }

    @Test
    void testFormatResultWholeNumber() {
        assertEquals("10", controller.formatResult(10));
    }

    @Test
    void testFormatResultDecimal() {
        assertEquals("10,5", controller.formatResult(10.5));
    }
}
