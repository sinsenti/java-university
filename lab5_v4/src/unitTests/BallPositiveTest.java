package unitTests;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import lab5_v4.Ball;
import lab5_v4.Body;
import lab5_v4.CompareField;

/** Позитивные JUnit-тесты класса {@link Ball}. */
class BallPositiveTest {

    @ParameterizedTest(name = "валидный конструктор: номер={0}, радиус={1}, цвет={2}")
    @MethodSource("validBallArguments")
    void parameterizedConstructorAcceptsValidValues(int number, double radius, String color) {
        Ball ball = new Ball(number, radius, color);

        assertAll(
                () -> assertEquals(number, ball.getNumber()),
                () -> assertEquals(radius, ball.getRadius()),
                () -> assertEquals(color, ball.getColor()),
                () -> assertEquals(number + ";" + radius + ";" + color, ball.toString()));
    }

    static Stream<Arguments> validBallArguments() {
        return Stream.of(
                Arguments.of(0, 0.0, "White"),
                Arguments.of(1, 1.0, "Red"),
                Arguments.of(2, 2.5, "Blue"),
                Arguments.of(3, 0.25, "Green"),
                Arguments.of(-1, 4.0, "Black"),
                Arguments.of(100, 10.0, "Yellow"),
                Arguments.of(Integer.MAX_VALUE, 7.75, "Orange"),
                Arguments.of(Integer.MIN_VALUE, 0.5, "Violet"),
                Arguments.of(8, 1.25, "  Gray  "));
    }

    @ParameterizedTest(name = "строковый конструктор: {0}")
    @MethodSource("validStringArguments")
    void stringConstructorRestoresBall(String data, int number, double radius, String color) {
        Ball ball = new Ball(data);

        assertAll(
                () -> assertEquals(number, ball.getNumber()),
                () -> assertEquals(radius, ball.getRadius()),
                () -> assertEquals(color, ball.getColor()),
                () -> assertEquals(number + ";" + radius + ";" + color, ball.toString()));
    }

    static Stream<Arguments> validStringArguments() {
        return Stream.of(
                Arguments.of("1;0.0;Red", 1, 0.0, "Red"),
                Arguments.of("2;1.5;Blue", 2, 1.5, "Blue"),
                Arguments.of("-3;2.25;Green", -3, 2.25, "Green"),
                Arguments.of("0;10.0;Black", 0, 10.0, "Black"),
                Arguments.of("2147483647;3.0;White", Integer.MAX_VALUE, 3.0, "White"),
                Arguments.of("-2147483648;4.5;Yellow", Integer.MIN_VALUE, 4.5, "Yellow"),
                Arguments.of("7;0.125;  Pink  ", 7, 0.125, "  Pink  "),
                Arguments.of("8;6.02e2;Cyan", 8, 602.0, "Cyan"));
    }

    @ParameterizedTest(name = "формулы шара для радиуса {0}")
    @MethodSource("radiusArguments")
    void calculatesSurfaceAreaAndVolume(double radius) {
        Ball ball = new Ball(1, radius, "Red");
        double expectedArea = 4.0 * Math.PI * radius * radius;
        double expectedVolume = (4.0 / 3.0) * Math.PI * radius * radius * radius;
        Body body = ball;

        assertAll(
                () -> assertEquals(expectedArea, ball.getSurfaceArea(), 1e-12),
                () -> assertEquals(expectedVolume, ball.getVolume(), 1e-12),
                () -> assertEquals(expectedArea, body.getSurfaceArea(), 1e-12),
                () -> assertEquals(expectedVolume, body.getVolume(), 1e-12));
    }

    static Stream<Double> radiusArguments() {
        return Stream.of(0.0, 0.125, 0.5, 1.0, 2.0, 3.0, 4.25, 10.0);
    }

    @ParameterizedTest(name = "compareTo: {0} относительно {1}")
    @MethodSource("numberComparisonArguments")
    void comparableOrdersByNumber(int firstNumber, int secondNumber, int expectedSign) {
        Ball first = new Ball(firstNumber, 1.0, "Red");
        Ball second = new Ball(secondNumber, 2.0, "Blue");

        assertEquals(expectedSign, Integer.signum(first.compareTo(second)));
    }

    static Stream<Arguments> numberComparisonArguments() {
        return Stream.of(
                Arguments.of(1, 2, -1),
                Arguments.of(2, 1, 1),
                Arguments.of(5, 5, 0),
                Arguments.of(Integer.MIN_VALUE, Integer.MAX_VALUE, -1),
                Arguments.of(Integer.MAX_VALUE, Integer.MIN_VALUE, 1),
                Arguments.of(-10, -1, -1),
                Arguments.of(0, -1, 1),
                Arguments.of(-1, 0, -1));
    }

    @ParameterizedTest(name = "Comparator по номеру: {0} относительно {1}")
    @MethodSource("numberComparatorArguments")
    void comparatorOrdersByNumber(int firstNumber, int secondNumber, int expectedSign) {
        Ball comparator = new Ball();
        comparator.setCompareField(CompareField.NUMBER);

        assertEquals(expectedSign, Integer.signum(comparator.compare(
                new Ball(firstNumber, 1.0, "A"), new Ball(secondNumber, 2.0, "B"))));
    }

    static Stream<Arguments> numberComparatorArguments() {
        return Stream.of(
                Arguments.of(1, 2, -1),
                Arguments.of(2, 1, 1),
                Arguments.of(4, 4, 0),
                Arguments.of(-5, 0, -1),
                Arguments.of(Integer.MAX_VALUE, Integer.MIN_VALUE, 1));
    }

    @ParameterizedTest(name = "Comparator по радиусу: {0} относительно {1}")
    @MethodSource("radiusComparatorArguments")
    void comparatorOrdersByRadius(double firstRadius, double secondRadius, int expectedSign) {
        Ball comparator = new Ball();
        comparator.setCompareField(CompareField.RADIUS);

        assertEquals(expectedSign, Integer.signum(comparator.compare(
                new Ball(1, firstRadius, "A"), new Ball(2, secondRadius, "B"))));
    }

    static Stream<Arguments> radiusComparatorArguments() {
        return Stream.of(
                Arguments.of(1.0, 2.0, -1),
                Arguments.of(2.0, 1.0, 1),
                Arguments.of(3.0, 3.0, 0),
                Arguments.of(0.0, 0.5, -1),
                Arguments.of(10.0, 0.25, 1));
    }

    @ParameterizedTest(name = "Comparator по цвету: {0} относительно {1}")
    @MethodSource("colorComparatorArguments")
    void comparatorOrdersByColor(String firstColor, String secondColor, int expectedSign) {
        Ball comparator = new Ball();
        comparator.setCompareField(CompareField.COLOR);

        assertEquals(expectedSign, Integer.signum(comparator.compare(
                new Ball(1, 1.0, firstColor), new Ball(2, 2.0, secondColor))));
    }

    static Stream<Arguments> colorComparatorArguments() {
        return Stream.of(
                Arguments.of("Blue", "Red", -1),
                Arguments.of("Red", "Blue", 1),
                Arguments.of("Same", "Same", 0),
                Arguments.of("A", "B", -1),
                Arguments.of("Yellow", "White", 1));
    }

    @Test
    void iteratorReturnsFieldsInOrderAndThenStops() {
        Iterator<Object> iterator = new Ball(4, 1.5, "Yellow").iterator();
        List<Object> fields = new ArrayList<>();
        while (iterator.hasNext()) {
            fields.add(iterator.next());
        }

        assertEquals(Arrays.asList(4, 1.5, "Yellow"), fields);
        assertFalse(iterator.hasNext());
        assertInstanceOf(Integer.class, fields.get(0));
        assertInstanceOf(Double.class, fields.get(1));
        assertInstanceOf(String.class, fields.get(2));
    }

    @Test
    void eachIteratorStartsAtTheFirstField() {
        Ball ball = new Ball(5, 2.5, "Green");
        Iterator<Object> first = ball.iterator();
        first.next();
        Iterator<Object> second = ball.iterator();

        assertTrue(second.hasNext());
        assertEquals(5, second.next());
    }
}
