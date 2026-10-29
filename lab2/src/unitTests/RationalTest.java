package unitTests;

import org.junit.jupiter.api.Test;
import rational.Rational;

import java.util.Arrays;
import java.util.Iterator;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Модульные тесты класса {@link Rational}.
 *
 * <p>Тесты размещены в отдельном пакете {@code unitTests} согласно заданию.
 * Для проверяемых возможностей предусмотрены позитивные и негативные сценарии.</p>
 */
class RationalTest {

    // ---------- Конструктор Rational(int, int) ----------

    @Test
    void constructorIntPositive() {
        Rational rational = new Rational(6, 8);
        assertEquals(3, rational.getNumerator());
        assertEquals(4, rational.getDenominator());
        assertEquals("3/4", rational.toString());
    }

    @Test
    void constructorIntNegativeZeroDenominator() {
        assertThrows(IllegalArgumentException.class, () -> new Rational(1, 0));
    }

    // ---------- Конструктор Rational(String) ----------

    @Test
    void constructorStringPositive() {
        Rational rational = new Rational("10/15");
        assertEquals(new Rational(2, 3), rational);
    }

    @Test
    void constructorStringNegativeInvalidFormat() {
        assertThrows(IllegalArgumentException.class, () -> new Rational("2"));
    }

    @Test
    void constructorStringNegativeZeroDenominator() {
        assertThrows(IllegalArgumentException.class, () -> new Rational("5/0"));
    }

    @Test
    void constructorStringNegativeInvalidNumber() {
        assertThrows(NumberFormatException.class, () -> new Rational("abc/3"));
    }

    // ---------- add ----------

    @Test
    void addPositive() {
        assertEquals(new Rational(11, 15),
                new Rational(1, 3).add(new Rational(2, 5)));
    }

    @Test
    void addNegativeNullArgument() {
        assertThrows(NullPointerException.class,
                () -> new Rational(1, 3).add(null));
    }

    // ---------- subtract ----------

    @Test
    void subtractPositive() {
        assertEquals(new Rational(-1, 15),
                new Rational(1, 3).subtract(new Rational(2, 5)));
    }

    @Test
    void subtractNegativeNullArgument() {
        assertThrows(NullPointerException.class,
                () -> new Rational(1, 3).subtract(null));
    }

    // ---------- multiply ----------

    @Test
    void multiplyPositive() {
        assertEquals(new Rational(2, 15),
                new Rational(1, 3).multiply(new Rational(2, 5)));
    }

    @Test
    void multiplyNegativeNullArgument() {
        assertThrows(NullPointerException.class,
                () -> new Rational(1, 3).multiply(null));
    }

    // ---------- divide ----------

    @Test
    void dividePositive() {
        assertEquals(new Rational(5, 6),
                new Rational(1, 3).divide(new Rational(2, 5)));
    }

    @Test
    void divideNegativeZeroRational() {
        assertThrows(ArithmeticException.class,
                () -> new Rational(1, 3).divide(new Rational(0, 1)));
    }

    @Test
    void divideNegativeNullArgument() {
        assertThrows(NullPointerException.class,
                () -> new Rational(1, 3).divide(null));
    }

    // ---------- toString ----------

    @Test
    void toStringPositive() {
        assertEquals("-3/4", new Rational(-6, 8).toString());
    }

    // ---------- compareTo ----------

    @Test
    void compareToPositive() {
        Rational a = new Rational(1, 3);
        Rational b = new Rational(2, 5);

        assertTrue(a.compareTo(b) < 0);
        assertTrue(b.compareTo(a) > 0);
        assertEquals(0, a.compareTo(new Rational(2, 6)));
    }

    @Test
    void compareToNegativeNullArgument() {
        assertThrows(NullPointerException.class,
                () -> new Rational(1, 2).compareTo(null));
    }

    // ---------- iterator ----------

    @Test
    void iteratorPositive() {
        Rational rational = new Rational(3, 4);
        Iterator<Integer> iterator = rational.iterator();

        assertTrue(iterator.hasNext());
        assertEquals(3, iterator.next());
        assertTrue(iterator.hasNext());
        assertEquals(4, iterator.next());
        assertFalse(iterator.hasNext());
    }

    @Test
    void iteratorNegativeRemoveOperation() {
        Iterator<Integer> iterator = new Rational(3, 4).iterator();

        assertThrows(UnsupportedOperationException.class, iterator::remove);
    }

    // ---------- getNumerator ----------

    @Test
    void getNumeratorPositive() {
        assertEquals(7, new Rational(14, 10).getNumerator());
    }

    // ---------- getDenominator ----------

    @Test
    void getDenominatorPositive() {
        assertEquals(5, new Rational(14, 10).getDenominator());
    }

    // ---------- equals ----------

    @Test
    void equalsPositive() {
        assertEquals(new Rational(2, 4), new Rational(1, 2));
        assertNotEquals(new Rational(1, 2), new Rational(2, 3));
    }

    @Test
    void equalsNegativeNullAndOtherType() {
        Rational rational = new Rational(1, 2);
        assertNotEquals(rational, null);
        assertNotEquals(rational, "1/2");
    }

    // ---------- CompareByNumerator ----------

    @Test
    void compareByNumeratorPositive() {
        Rational.CompareByNumerator comparator = new Rational.CompareByNumerator();

        assertTrue(comparator.compare(new Rational(1, 7), new Rational(3, 2)) < 0);
        assertEquals(0, comparator.compare(new Rational(2, 3), new Rational(2, 5)));
        assertTrue(comparator.compare(new Rational(5, 2), new Rational(3, 8)) > 0);
    }

    @Test
    void compareByNumeratorNegativeNullArgument() {
        Rational.CompareByNumerator comparator = new Rational.CompareByNumerator();

        assertThrows(NullPointerException.class,
                () -> comparator.compare(null, new Rational(1, 2)));
        assertThrows(NullPointerException.class,
                () -> comparator.compare(new Rational(1, 2), null));
    }

    // ---------- CompareByDenominator ----------

    @Test
    void compareByDenominatorPositive() {
        Rational.CompareByDenominator comparator = new Rational.CompareByDenominator();

        assertTrue(comparator.compare(new Rational(1, 2), new Rational(3, 5)) < 0);
        assertEquals(0, comparator.compare(new Rational(2, 4), new Rational(1, 2)));
        assertTrue(comparator.compare(new Rational(3, 7), new Rational(1, 2)) > 0);
    }

    @Test
    void compareByDenominatorNegativeNullArgument() {
        Rational.CompareByDenominator comparator = new Rational.CompareByDenominator();

        assertThrows(NullPointerException.class,
                () -> comparator.compare(null, new Rational(1, 2)));
        assertThrows(NullPointerException.class,
                () -> comparator.compare(new Rational(1, 2), null));
    }
    // ---------- Main ----------

    @Test
    void mainConstructorAndMethodPositive() {
        MainCapture.capture();
    }

    /**
     * Вспомогательный класс нужен только для проверки main() без вывода
     * тестового результата в консоль.
     */
    private static final class MainCapture {
        static void capture() {
            PrintStream original = System.out;
            ByteArrayOutputStream output = new ByteArrayOutputStream();
            try {
                System.setOut(new PrintStream(output));
                new rational.Main();
                rational.Main.main(new String[0]);
                String text = output.toString();
                assertTrue(text.contains("Исходный массив:"));
                assertTrue(text.contains("Арифметические операции:"));
                assertTrue(text.contains("Поля дроби через итератор:"));
            } finally {
                System.setOut(original);
            }
        }
    }

    // ---------- Проверка совместной работы сортировки ----------

    @Test
    void sortingByNaturalOrderPositive() {
        Rational[] values = {
                new Rational(3, 4),
                new Rational(1, 2),
                new Rational(5, 6)
        };

        Arrays.sort(values);

        assertArrayEquals(new Rational[] {
                new Rational(1, 2),
                new Rational(3, 4),
                new Rational(5, 6)
        }, values);
    }
}
