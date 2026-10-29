package lab5_v4;

/**
 * Контракт для геометрического тела, предоставляющего площадь поверхности и объём.
 *
 * @author Pardaev Sergey
 * @version 1.0
 */
public interface Body {
    /**
     * Вычисляет площадь поверхности тела.
     *
     * @return площадь поверхности
     */
    double getSurfaceArea();

    /**
     * Вычисляет объём тела.
     *
     * @return объём
     */
    double getVolume();
}
