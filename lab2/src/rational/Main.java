package rational;
import java.util.Arrays;

public class Main {
    public static void main(String[] args) {
        Rational[] rationals = {
                new Rational(1, 2),
                new Rational("3/4"),
                new Rational(2, 3),
                new Rational("5/6"),
                new Rational(7, 8)
        };

        System.out.println("Исходный массив:");
        for (Rational r : rationals) System.out.println(r);
        Arrays.sort(rationals);
        System.out.println("\nСортировка по значению:");
        for (Rational r : rationals) System.out.println(r);
        Arrays.sort(rationals, new Rational.CompareByNumerator());
        System.out.println("\nСортировка по числителю:");
        for (Rational r : rationals) System.out.println(r);
        Arrays.sort(rationals, new Rational.CompareByDenominator());
        System.out.println("\nСортировка по знаменателю:");
        for (Rational r : rationals) System.out.println(r);
        Rational a = new Rational(1, 3);
        Rational b = new Rational(2, 5);
        System.out.println("\nАрифметические операции:");
        System.out.println(a + " + " + b + " = " + a.add(b));
        System.out.println(a + " - " + b + " = " + a.subtract(b));
        System.out.println(a + " * " + b + " = " + a.multiply(b));
        System.out.println(a + " / " + b + " = " + a.divide(b));
        System.out.println("\nПоля дроби через итератор:");
        for (int i : a) {
            System.out.println(i);
        }
    }
}
