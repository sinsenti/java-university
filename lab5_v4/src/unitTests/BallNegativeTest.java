package unitTests;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import lab5_v4.Ball;
import lab5_v4.CompareField;

/** Негативные JUnit-тесты класса {@link Ball}. */
class BallNegativeTest {

    @ParameterizedTest(name = "ошибочные параметры конструктора: радиус={1}, цвет={2}")
    @MethodSource("invalidConstructorArguments")
    void parameterizedConstructorRejectsInvalidValues(int number, double radius, String color) {
        assertThrows(IllegalArgumentException.class, () -> new Ball(number, radius, color));
    }

    static Stream<Arguments> invalidConstructorArguments() {
        return Stream.of(
                Arguments.of(1, -0.01, "Red"),
                Arguments.of(1, -1.0, "Blue"),
                Arguments.of(1, -Double.MIN_VALUE, "Green"),
                Arguments.of(1, -Double.MAX_VALUE, "Black"),
                Arguments.of(1, 1.0, null),
                Arguments.of(1, 1.0, ""),
                Arguments.of(1, 1.0, "   "),
                Arguments.of(1, 1.0, "\t \n"));
    }

    @ParameterizedTest(name = "ошибочная строка данных: {0}")
    @MethodSource("invalidDataStrings")
    void stringConstructorRejectsInvalidData(String data) {
        assertThrows(IllegalArgumentException.class, () -> new Ball(data));
    }

    static Stream<String> invalidDataStrings() {
        return Stream.of(
                (String) null,
                "",
                "   ",
                "1;2.0",
                "1;2.0;Red;extra",
                "not-a-number;2.0;Red",
                "2147483648;2.0;Red",
                "1;not-a-number;Red",
                "1;-2.0;Red",
                "1;2.0;",
                "1;2.0;   ",
                ";;",
                "1;2.0;Red;extra;more");
    }

    @Test
    void nullCompareFieldIsRejectedAndLeavesDefaultStrategyUnchanged() {
        Ball comparator = new Ball();

        assertThrows(IllegalArgumentException.class, () -> comparator.setCompareField(null));
        assertEquals(-1, Integer.signum(comparator.compare(
                new Ball(1, 1.0, "A"), new Ball(2, 2.0, "B"))));
    }

    @Test
    void comparableRejectsNullOperand() {
        Ball ball = new Ball(1, 1.0, "Red");

        assertThrows(NullPointerException.class, () -> ball.compareTo(null));
    }

    @ParameterizedTest(name = "Comparator по {0}, null в позиции {1}")
    @MethodSource("nullComparatorArguments")
    void comparatorRejectsNullOperands(CompareField field, boolean nullIsFirst) {
        Ball comparator = new Ball();
        comparator.setCompareField(field);
        Ball first = new Ball(1, 1.0, "Red");
        Ball second = new Ball(2, 2.0, "Blue");

        assertThrows(NullPointerException.class,
                () -> comparator.compare(nullIsFirst ? null : first, nullIsFirst ? second : null));
    }

    static Stream<Arguments> nullComparatorArguments() {
        return Stream.of(CompareField.values())
                .flatMap(field -> Stream.of(
                        Arguments.of(field, true),
                        Arguments.of(field, false)));
    }

    @Test
    void iteratorThrowsWhenNextIsCalledAfterAllFieldsWereRead() {
        Iterator<Object> iterator = new Ball(1, 2.0, "Red").iterator();
        iterator.next();
        iterator.next();
        iterator.next();

        assertThrows(NoSuchElementException.class, iterator::next);
    }
}
