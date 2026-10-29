package unitTests;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** Негативный JUnit-тест точки входа с нестандартным аргументом. */
class MainNegativeTest {

    @Test
    void mainAcceptsNullArgumentArray() {
        String output = MainPositiveTest.captureMainOutput(null);

        assertTrue(output.contains("=== 1. Тестирование конструкторов"));
    }
}
