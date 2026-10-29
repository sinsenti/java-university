package lab5_v4;

import java.util.Arrays;

/**
 * Демонстрационная точка входа для задания с классом {@link Ball}.
 *
 * @author Pardaev Sergey
 * @version 1.0
 */
public class Main {
    /**
     * Создаёт точку входа приложения.
     */
    public Main() {
    }

    /**
     * Запускает демонстрацию конструкторов, вычислений, итерации и сортировок.
     *
     * @param args аргументы командной строки (не используются)
     */
    public static void main(String[] args) {
        System.out.println("=== 1. Тестирование конструкторов, toString и исключений ===");
        
        // Создание объекта обычным конструктором
        Ball ball1 = new Ball(1, 10.5, "Red");
        System.out.println("Создан шар 1: " + ball1.toString());
        
        // Создание объекта из строки
        String dataString = "2;5.0;Blue";
        Ball ball2 = new Ball(dataString);
        System.out.println("Создан шар 2 из строки: " + ball2.toString());
        
        // Проверка исключения при неверных данных
        try {
            System.out.println("Попытка создать шар с отрицательным радиусом...");
            Ball ballError = new Ball(3, -5.0, "Green");
        } catch (IllegalArgumentException e) {
            System.out.println("Успешно перехвачено исключение: " + e.getMessage());
        }

        System.out.println("\n=== 2. Тестирование методов интерфейса Body ===");
        System.out.printf("Шар 1 -> Площадь поверхности: %.2f, Объем: %.2f\n", 
                ball1.getSurfaceArea(), ball1.getVolume());
        System.out.printf("Шар 2 -> Площадь поверхности: %.2f, Объем: %.2f\n", 
                ball2.getSurfaceArea(), ball2.getVolume());

        System.out.println("\n=== 3. Тестирование Iterable (перебор полей объекта) ===");
        System.out.println("Поля шара 1:");
        int fieldIndex = 1;
        for (Object field : ball1) {
            System.out.println("Поле " + fieldIndex + ": " + field + " (Тип: " + field.getClass().getSimpleName() + ")");
            fieldIndex++;
        }

        System.out.println("\n=== 4. Тестирование сортировки (Comparable и Comparator) ===");
        Ball[] balls = {
            new Ball(3, 15.2, "Yellow"),
            new Ball(1, 10.5, "Red"),
            new Ball(4, 3.1, "Black"),
            new Ball(2, 5.0, "Blue")
        };
        
        System.out.println("--- Исходный массив ---");
        printBalls(balls);

        // Сортировка Comparable (по умолчанию сортирует по номеру шара)
        System.out.println("\n--- Сортировка по умолчанию (Comparable, по номеру) ---");
        Arrays.sort(balls);
        printBalls(balls);

        // Объект, который будет выступать в роли Компаратора
        Ball sorter = new Ball();

        // Сортировка через Comparator по радиусу
        System.out.println("\n--- Сортировка по радиусу (Comparator) ---");
        sorter.setCompareField(CompareField.RADIUS);
        Arrays.sort(balls, sorter);
        printBalls(balls);

        // Сортировка через Comparator по цвету
        System.out.println("\n--- Сортировка по цвету (Comparator) ---");
        sorter.setCompareField(CompareField.COLOR);
        Arrays.sort(balls, sorter);
        printBalls(balls);
    }

    private static void printBalls(Ball[] balls) {
        for (Ball b : balls) {
            System.out.println(b.toString());
        }
    }
}
