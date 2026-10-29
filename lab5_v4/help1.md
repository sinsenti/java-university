## 1. Общая идея проекта

> Моя программа моделирует шар. У шара есть номер, радиус и цвет.  
> Для класса `Ball` реализованы:
>
> - интерфейс `Body` — расчёт площади и объёма;
> - `Comparable<Ball>` — стандартная сортировка по номеру;
> - `Comparator<Ball>` — сортировка по выбранному полю;
> - `Iterable<Object>` — перебор полей объекта.

Производственные классы находятся в пакете `lab5_v4`, а тесты — в отдельном пакете `unitTests`.

---

## 2. Класс `Body`

Файл:

```text
src/lab5_v4/Body.java
```

Это интерфейс:

```java
public interface Body {
    double getSurfaceArea();
    double getVolume();
}
```

Он задаёт контракт: любой класс, реализующий `Body`, должен уметь вычислять площадь поверхности и объём.

В моём проекте этот интерфейс реализует класс `Ball`.

---

## 3. Перечисление `CompareField`

Файл:

```text
src/lab5_v4/CompareField.java
```

```java
public enum CompareField {
    NUMBER, RADIUS, COLOR
}
```

Перечисление содержит возможные поля, по которым можно сравнивать шары:

- `NUMBER` — по номеру;
- `RADIUS` — по радиусу;
- `COLOR` — по цвету.

---

## 4. Класс `Ball`

Файл:

```text
src/lab5_v4/Ball.java
```

Объявление класса:

```java
public class Ball implements Body,
        Comparable<Ball>,
        Comparator<Ball>,
        Iterable<Object>
```

Класс реализует сразу четыре назначения:

- объект геометрического тела;
- объект, который можно сравнивать с другим шаром;
- компаратор для сортировки;
- итерируемый объект.

### Поля класса

```java
private int number;
private double radius;
private String color;
private CompareField currentCompareField = CompareField.NUMBER;
```

Все поля закрытые (`private`), поэтому доступ к ним осуществляется через методы класса.

`currentCompareField` хранит текущее поле для работы компаратора. По умолчанию используется номер.

---

## 5. Конструкторы `Ball`

### Конструктор без параметров

```java
public Ball() {}
```

Он нужен, в частности, для создания объекта-компаратора:

```java
Ball sorter = new Ball();
sorter.setCompareField(CompareField.RADIUS);
```

Значения по умолчанию:

```text
number = 0
radius = 0.0
color = null
```

### Конструктор с параметрами

```java
public Ball(int number, double radius, String color)
```

Он проверяет параметры:

```java
if (radius < 0) {
    throw new IllegalArgumentException(...);
}
```

Отрицательный радиус запрещён.

Также проверяется цвет:

```java
if (color == null || color.trim().isEmpty()) {
    throw new IllegalArgumentException(...);
}
```

Нельзя передать `null`, пустую строку или строку только из пробелов.

В коде также есть `assert`. Но `assert` работает только при запуске с ключом `-ea`, поэтому основная проверка выполняется через исключения.

### Конструктор из строки

```java
public Ball(String data)
```

Ожидаемый формат:

```text
номер;радиус;цвет
```

Например:

```text
12;3.75;Green
```

Строка разделяется:

```java
String[] parts = data.split(";");
```

Затем номер и радиус преобразуются:

```java
Integer.parseInt(parts[0]);
Double.parseDouble(parts[1]);
```

Если строка имеет неправильный формат или содержит нечисловые значения, выбрасывается `IllegalArgumentException`.

---

## 6. Метод `toString`

```java
@Override
public String toString() {
    return number + ";" + radius + ";" + color;
}
```

Метод сохраняет объект в строковом формате:

```text
номер;радиус;цвет
```

Например:

```text
7;2.5;Red
```

Этот формат соответствует строковому конструктору.

---

## 7. Метод `setCompareField`

```java
public void setCompareField(CompareField compareField)
```

Метод выбирает поле, по которому будет работать компаратор:

```java
sorter.setCompareField(CompareField.COLOR);
```

Если передать `null`, выбрасывается `IllegalArgumentException`.

---

## 8. Методы интерфейса `Body`

### Площадь поверхности

```java
public double getSurfaceArea() {
    return 4 * Math.PI * Math.pow(radius, 2);
}
```

Используется формула площади поверхности сферы:

```text
S = 4πr²
```

### Объём

```java
public double getVolume() {
    return (4.0 / 3.0) * Math.PI * Math.pow(radius, 3);
}
```

Используется формула объёма сферы:

```text
V = 4/3πr³
```

---

## 9. Метод `compareTo`

```java
@Override
public int compareTo(Ball other) {
    return Integer.compare(this.number, other.number);
}
```

Этот метод реализует `Comparable`.

Стандартная сортировка выполняется по номеру шара:

```java
Arrays.sort(balls);
```

Результат:

- отрицательное значение — текущий номер меньше;
- ноль — номера равны;
- положительное значение — текущий номер больше.

---

## 10. Метод `compare`

```java
@Override
public int compare(Ball b1, Ball b2)
```

Это реализация `Comparator`.

В зависимости от выбранного поля используется разное сравнение:

```java
switch (this.currentCompareField)
```

### По номеру

```java
Integer.compare(b1.number, b2.number)
```

### По радиусу

```java
Double.compare(b1.radius, b2.radius)
```

### По цвету

```java
b1.color.compareTo(b2.color)
```

Пример:

```java
sorter.setCompareField(CompareField.RADIUS);
Arrays.sort(balls, sorter);
```

---

## 11. Итератор

Метод:

```java
public Iterator<Object> iterator()
```

позволяет использовать объект в цикле:

```java
for (Object field : ball) {
    System.out.println(field);
}
```

Поля возвращаются в порядке:

```text
1. number
2. radius
3. color
```

Внутренний класс `BallFieldIterator` хранит индекс текущего поля:

```java
private int currentIndex = 0;
```

Метод `hasNext()` проверяет, остались ли поля:

```java
return currentIndex < 3;
```

Метод `next()` возвращает следующее поле. Если поля закончились, выбрасывается:

```java
NoSuchElementException
```

---

## 12. Геттеры

```java
getNumber()
getRadius()
getColor()
```

Они возвращают значения закрытых полей объекта.

---

## 13. Класс `Main`

Файл:

```text
src/lab5_v4/Main.java
```

`Main` демонстрирует работу программы:

1. создаёт шары разными конструкторами;
2. проверяет обработку ошибок;
3. вычисляет площадь и объём;
4. перебирает поля через `Iterable`;
5. сортирует шары через `Comparable`;
6. сортирует шары через `Comparator`.

Запуск первого задания:

```bash
rm -rf out
mkdir out
javac -encoding UTF-8 -d out $(find src/lab5_v4 -name '*.java')
java -cp out lab5_v4.Main
```

---

# Объяснение тестов

## 14. `TestSupport`

Файл:

```text
src/unitTests/TestSupport.java
```

Это вспомогательный класс для тестов.

Он содержит методы:

- `check()` — проверка логического условия;
- `equals()` — сравнение ожидаемого и фактического результата;
- `throwsException()` — проверка ожидаемого исключения.

Если проверка не проходит, создаётся `AssertionError`.

---

## 15. Позитивные тесты

Файл:

```text
src/unitTests/BallPositiveTest.java
```

Проверяются обычные ситуации:

- конструктор без параметров;
- конструктор с параметрами;
- конструктор из строки;
- геттеры;
- `toString()`;
- площадь и объём;
- сортировка через `Comparable`;
- сортировка через `Comparator`;
- перебор полей через итератор.

---

## 16. Негативные тесты

Файл:

```text
src/unitTests/BallNegativeTest.java
```

Проверяются ошибочные ситуации:

- отрицательный радиус;
- `null`-цвет;
- пустой цвет;
- пустая строка;
- неправильный формат строки;
- нечисловые значения;
- отрицательный радиус в строке;
- `null` в `setCompareField`;
- сравнение с `null`;
- вызов `next()` после окончания итератора.

---

## 17. Тесты `Body` и `CompareField`

Файл:

```text
src/unitTests/BodyAndCompareFieldTest.java
```

Проверяется:

- что `Body` действительно является интерфейсом;
- наличие двух методов интерфейса;
- корректная работа `getSurfaceArea()` и `getVolume()`;
- наличие трёх значений `CompareField`;
- работа `valueOf()`;
- ошибка при неизвестном значении перечисления.

---

## 18. Тесты `Main`

Файлы:

```text
src/unitTests/MainPositiveTest.java
src/unitTests/MainNegativeTest.java
```

Позитивный тест проверяет, что `Main` запускается и выводит ожидаемые сообщения.

Вывод перехватывается через:

```java
ByteArrayOutputStream
```

Это позволяет проверить результат работы программы без лишнего вывода в консоль.

Негативный тест запускает:

```java
Main.main(null);
```

Метод работает корректно, потому что аргументы командной строки внутри `Main` не используются.

---

## 19. Запуск второго задания

```bash
rm -rf out
mkdir out
javac -encoding UTF-8 -d out $(find src -name '*.java')
java -cp out unitTests.AllTests
```

Ожидаемый результат:

```text
Все модульные тесты пройдены: 17
```

Можно сказать преподавателю:

> В проекте используются позитивные и негативные тесты. Позитивные тесты проверяют стандартную работу классов, негативные — обработку ошибочных параметров, `null`, неправильного формата данных и выхода за границы итератора. Все тесты запускаются через класс `unitTests.AllTests`.

# User

надо добавить тестов. тестов должно быть около 90

# Assistant

Готово.

- Добавлены дополнительные позитивные и негативные тесты.
- Теперь выполняется **91 проверка**, что соответствует требованию «около 90».
- Обновлён `README.md`.
- Пересоздан архив `lab5_v4_src.zip`, внутри только каталог `src`.

Проверка:

```bash
rm -rf out
mkdir out
javac -encoding UTF-8 -d out $(find src -name '*.java')
java -cp out unitTests.AllTests
```

Результат:

```text
Все модульные тесты пройдены: 91
```

# User

create make file

# Assistant

Создан файл:

```text
Makefile
```

Доступные команды:

```bash
make first    # запуск первого задания
make test     # запуск 91 проверки
make compile  # только компиляция
make clean    # удалить результаты компиляции
make package  # создать lab5_v4_src.zip
```

Также обновлён `README.md`.

Проверено:

```text
Все модульные тесты пройдены: 91
```
