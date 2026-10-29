package unitTests;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;

import lab5_v4.Main;

/** Позитивные JUnit-тесты точки входа приложения. */
class MainPositiveTest {

    @Test
    void publicConstructorCanCreateMain() {
        assertDoesNotThrow(Main::new);
    }

    @Test
    void mainPrintsTheDemonstrationSections() {
        String output = captureMainOutput(new String[0]);

        assertTrue(output.contains("Создан шар 1: 1;10.5;Red"));
        assertTrue(output.contains("Сортировка по радиусу"));
        assertTrue(output.contains("Поля шара 1:"));
    }

    static String captureMainOutput(String[] arguments) {
        PrintStream originalOut = System.out;
        ByteArrayOutputStream captured = new ByteArrayOutputStream();
        try (PrintStream temporaryOut = new PrintStream(captured, true, StandardCharsets.UTF_8)) {
            System.setOut(temporaryOut);
            Main.main(arguments);
        } finally {
            System.setOut(originalOut);
        }
        return captured.toString(StandardCharsets.UTF_8);
    }
}
