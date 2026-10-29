package rational;
import java.util.Comparator;
import java.util.Iterator;

public class Rational implements Comparable<Rational>, Iterable<Integer> {
    private final int numerator;
    private final int denominator;

    public Rational(int numerator, int denominator) {
        assert denominator != 0 : "Denominator cannot be zero";
        if (denominator == 0) {
            throw new IllegalArgumentException("Denominator cannot be zero.");
        }
        int gcd = gcd(Math.abs(numerator), Math.abs(denominator));
        this.numerator = numerator / gcd;
        this.denominator = denominator / gcd;
    }

    public Rational(String input) {
        String[] parts = input.trim().split("/");
        if (parts.length != 2) {
            throw new IllegalArgumentException("Invalid format. Use numerator/denominator.");
        }
        int num = Integer.parseInt(parts[0]);
        int den = Integer.parseInt(parts[1]);
        if (den == 0) {
            throw new IllegalArgumentException("Denominator cannot be zero.");
        }
        int gcd = gcd(Math.abs(num), Math.abs(den));
        this.numerator = num / gcd;
        this.denominator = den / gcd;
    }

    private int gcd(int a, int b) {
        while (b != 0) {
            int tmp = b;
            b = a % b;
            a = tmp;
        }
        return a;
    }
    
    public Rational add(Rational other) {
        int num = this.numerator * other.denominator + other.numerator * this.denominator;
        int den = this.denominator * other.denominator;
        return new Rational(num, den);
    }

    public Rational subtract(Rational other) {
        int num = this.numerator * other.denominator - other.numerator * this.denominator;
        int den = this.denominator * other.denominator;
        return new Rational(num, den);
    }

    public Rational multiply(Rational other) {
        return new Rational(this.numerator * other.numerator, this.denominator * other.denominator);
    }

    public Rational divide(Rational other) {
        if (other.numerator == 0) {
            throw new ArithmeticException("Division by zero.");
        }
        return new Rational(this.numerator * other.denominator, this.denominator * other.numerator);
    }

    @Override
    public String toString() {
        return numerator + "/" + denominator;
    }

    @Override
    public int compareTo(Rational other) {
        return Integer.compare(this.numerator * other.denominator, other.numerator * this.denominator);
    }

    @Override
    public Iterator<Integer> iterator() {
        return new Iterator<Integer>() {
            private int index = 0;
            @Override
            public boolean hasNext() {
                return index < 2;
            }
            @Override
            public Integer next() {
                return (index++ == 0) ? numerator : denominator;
            }
        };
    }

    public int getNumerator() {
        return numerator;
    }
    public int getDenominator() {
        return denominator;
    }
    

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Rational)) return false;
        Rational rational = (Rational) o;
        return numerator == rational.numerator && denominator == rational.denominator;
    }

    public static class CompareByNumerator implements Comparator<Rational> {
        @Override
        public int compare(Rational o1, Rational o2) {
            return Integer.compare(o1.numerator, o2.numerator);
        }
    }

    public static class CompareByDenominator implements Comparator<Rational> {
        @Override
        public int compare(Rational o1, Rational o2) {
            return Integer.compare(o1.denominator, o2.denominator);
        }
    }
}