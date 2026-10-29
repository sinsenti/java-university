package lab5_v4;

import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.Comparator;

/**
 * Представляет шар с номером, радиусом и цветом.
 * Поддерживает вычисление площади и объёма, сравнение и перебор полей.
 *
 * @author Pardaev Sergey
 * @version 1.0
 */
public class Ball implements Body, Comparable<Ball>, Comparator<Ball>, Iterable<Object> {

    private int number;
    private double radius;
    private String color;

    private CompareField currentCompareField = CompareField.NUMBER;

    /**
     * Создаёт шар со значениями полей по умолчанию.
     * Такой объект также можно использовать как компаратор.
     */
    public Ball() {}

    /**
     * Создаёт шар с заданными номером, радиусом и цветом.
     *
     * @param number номер шара
     * @param radius радиус шара; должен быть неотрицательным
     * @param color цвет шара; не должен быть {@code null} или пустым
     * @throws IllegalArgumentException если радиус отрицательный или цвет пустой
     */
    public Ball(int number, double radius, String color) {
        if (radius < 0) {
            throw new IllegalArgumentException("Радиус не может быть отрицательным: " + radius);
        }
        if (color == null || color.trim().isEmpty()) {
            throw new IllegalArgumentException("Цвет не может быть пустым.");
        }

        assert radius >= 0 : "Ошибка: радиус меньше нуля!";

        this.number = number;
        this.radius = radius;
        this.color = color;
    }

    /**
     * Создаёт шар, разбирая строку формата {@code номер;радиус;цвет}.
     *
     * @param data строка с данными шара
     * @throws IllegalArgumentException если строка пустая, имеет неверный формат,
     *                                  содержит некорректные числа или недопустимые значения
     */
    public Ball(String data) {
        if (data == null || data.trim().isEmpty()) {
            throw new IllegalArgumentException("Строка данных не может быть пустой.");
        }

        String[] parts = data.split(";");
        if (parts.length != 3) {
            throw new IllegalArgumentException("Неверный формат строки. Ожидается: номер;радиус;цвет");
        }

        try {
            this.number = Integer.parseInt(parts[0]);
            this.radius = Double.parseDouble(parts[1]);
            this.color = parts[2];

            if (this.radius < 0) {
                throw new IllegalArgumentException("Радиус не может быть отрицательным: " + this.radius);
            }
            if (this.color == null || this.color.trim().isEmpty()) {
                throw new IllegalArgumentException("Цвет не может быть пустым.");
            }
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Ошибка парсинга чисел из строки: " + data, e);
        }
    }

    /**
     * Возвращает данные шара в формате {@code номер;радиус;цвет}.
     *
     * @return строковое представление шара
     */
    @Override
    public String toString() {
        return number + ";" + radius + ";" + color;
    }

    /**
     * Выбирает поле, используемое компаратором при сравнении шаров.
     *
     * @param compareField поле сравнения
     * @throws IllegalArgumentException если {@code compareField} равен {@code null}
     */
    public void setCompareField(CompareField compareField) {
        if (compareField == null) {
            throw new IllegalArgumentException("Поле сравнения не может быть null.");
        }
        this.currentCompareField = compareField;
    }

    /**
     * Вычисляет площадь поверхности шара по формуле {@code 4 * pi * r^2}.
     *
     * @return площадь поверхности
     */
    @Override
    public double getSurfaceArea() {
        return 4 * Math.PI * Math.pow(radius, 2);
    }

    /**
     * Вычисляет объём шара по формуле {@code (4 / 3) * pi * r^3}.
     *
     * @return объём шара
     */
    @Override
    public double getVolume() {
        return (4.0 / 3.0) * Math.PI * Math.pow(radius, 3);
    }

    /**
     * Сравнивает этот шар с другим по номеру.
     *
     * @param other шар для сравнения
     * @return отрицательное число, ноль или положительное число,
     *         если номер этого шара меньше, равен или больше номера {@code other}
     * @throws NullPointerException если {@code other} равен {@code null}
     */
    @Override
    public int compareTo(Ball other) {
        return Integer.compare(this.number, other.number);
    }

    /**
     * Сравнивает два шара по текущему полю сравнения.
     *
     * @param b1 первый шар
     * @param b2 второй шар
     * @return результат сравнения выбранного поля
     * @throws NullPointerException если один из аргументов равен {@code null}
     */
    @Override
    public int compare(Ball b1, Ball b2) {
        switch (this.currentCompareField) {
            case NUMBER:
                return Integer.compare(b1.number, b2.number);
            case RADIUS:
                return Double.compare(b1.radius, b2.radius);
            case COLOR:
                return b1.color.compareTo(b2.color);
            default:
                return 0;
        }
    }

    /**
     * Создаёт итератор по полям шара в порядке: номер, радиус, цвет.
     *
     * @return новый итератор по значениям полей
     */
    @Override
    public Iterator<Object> iterator() {
        return new BallFieldIterator();
    }

    private class BallFieldIterator implements Iterator<Object> {
        private int currentIndex = 0;

        @Override
        public boolean hasNext() {
            return currentIndex < 3;
        }

        @Override
        public Object next() {
            if (!hasNext()) {
                throw new NoSuchElementException("Больше нет полей для итерации.");
            }
            switch (currentIndex++) {
                case 0: return number;
                case 1: return radius;
                case 2: return color;
                default: return null;
            }
        }
    }

    /**
     * Возвращает номер шара.
     *
     * @return номер шара
     */
    public int getNumber() { return number; }

    /**
     * Возвращает радиус шара.
     *
     * @return радиус шара
     */
    public double getRadius() { return radius; }

    /**
     * Возвращает цвет шара.
     *
     * @return цвет шара
     */
    public String getColor() { return color; }
}
