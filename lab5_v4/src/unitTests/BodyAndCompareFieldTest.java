package unitTests;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import lab5_v4.Ball;
import lab5_v4.Body;
import lab5_v4.CompareField;

/** JUnit-тесты интерфейса {@link Body} и перечисления {@link CompareField}. */
class BodyAndCompareFieldTest {

    @Test
    void bodyIsAnInterfaceWithTwoMethods() {
        assertTrue(Body.class.isInterface());
        assertEquals(2, Body.class.getDeclaredMethods().length);

        Body body = new Ball(1, 1.0, "Red");
        assertAll(
                () -> assertTrue(body.getSurfaceArea() > 0.0),
                () -> assertTrue(body.getVolume() > 0.0));
    }

    @Test
    void compareFieldContainsExpectedConstantsInOrder() {
        assertArrayEquals(
                new CompareField[] {CompareField.NUMBER, CompareField.RADIUS, CompareField.COLOR},
                CompareField.values());
    }

    @ParameterizedTest(name = "valueOf возвращает {0}")
    @MethodSource("validEnumNames")
    void valueOfFindsEachCompareField(String name, CompareField expected) {
        assertEquals(expected, CompareField.valueOf(name));
    }

    static Stream<Arguments> validEnumNames() {
        return Stream.of(
                Arguments.of("NUMBER", CompareField.NUMBER),
                Arguments.of("RADIUS", CompareField.RADIUS),
                Arguments.of("COLOR", CompareField.COLOR));
    }

    @ParameterizedTest(name = "valueOf отклоняет некорректное имя {0}")
    @MethodSource("invalidEnumNames")
    void valueOfRejectsUnknownOrNullName(String name, Class<? extends Throwable> exceptionType) {
        assertThrows(exceptionType, () -> CompareField.valueOf(name));
    }

    static Stream<Arguments> invalidEnumNames() {
        return Stream.of(
                Arguments.of("UNKNOWN", IllegalArgumentException.class),
                Arguments.of("number", IllegalArgumentException.class),
                Arguments.of(null, NullPointerException.class));
    }
}
