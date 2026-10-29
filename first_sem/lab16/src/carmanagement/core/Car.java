package carmanagement.core;

import java.io.*;
import java.util.*;

public class Car implements Serializable {
    private static final long serialVersionUID = 1L;
    
    // Изменяем модификаторы доступа на public
    public String brand;
    public static final String P_BRAND = "Brand";
    public String model;
    public static final String P_MODEL = "Model";
    public int year;
    public static final String P_YEAR = "Year";
    public String color;
    public static final String P_COLOR = "Color";
    public double price;
    public static final String P_PRICE = "Price";
    public String registrationNumber;
    public static final String P_REGISTRATION_NUMBER = "Registration Number";

    public void setBrand(String brand) {
        if (brand == null || brand.trim().isEmpty()) {
            throw new IllegalArgumentException("Brand cannot be empty");
        }
        this.brand = brand.trim();
    }
    
    public void setModel(String model) {
        if (model == null || model.trim().isEmpty()) {
            throw new IllegalArgumentException("Model cannot be empty");
        }
        this.model = model.trim();
    }
    
    public void setYear(int year) {
        if (!validYear(year)) {
            throw new IllegalArgumentException("Invalid year: " + year);
        }
        this.year = year;
    }
    
    public void setColor(String color) {
        if (color == null || color.trim().isEmpty()) {
            throw new IllegalArgumentException("Color cannot be empty");
        }
        this.color = color.trim();
    }
    
    public void setPrice(double price) {
        if (!validPrice(price)) {
            throw new IllegalArgumentException("Invalid price: " + price);
        }
        this.price = price;
    }
    
    public void setRegistrationNumber(String registrationNumber) {
        if (!validRegistrationNumber(registrationNumber)) {
            throw new IllegalArgumentException("Invalid registration number: " + registrationNumber);
        }
        this.registrationNumber = registrationNumber.trim();
    }
    
    // Делаем методы валидации public
    public static Boolean validYear(int year) {
        GregorianCalendar curCalendar = new GregorianCalendar();
        return year > 1900 && year <= curCalendar.get(Calendar.YEAR);
    }

    public static Boolean validPrice(double price) {
        return price >= 0;
    }

    public static Boolean validRegistrationNumber(String regNumber) {
        return regNumber != null && !regNumber.trim().isEmpty() && regNumber.length() >= 3;
    }

    public static boolean nextRead(Scanner fin, PrintStream out) {
        return nextRead(P_BRAND, fin, out);
    }

    static boolean nextRead(final String prompt, Scanner fin, PrintStream out) {
        out.print(prompt);
        out.print(": ");
        return fin.hasNextLine();
    }

    public static Car read(Scanner fin, PrintStream out) throws IOException, NumberFormatException {
        String str;
        Car car = new Car();
        
        if (!nextRead(P_BRAND, fin, out)) return null;
        car.brand = fin.nextLine().trim();
        if (car.brand.isEmpty()) {
            throw new IOException("Invalid brand: cannot be empty");
        }
        
        if (!nextRead(P_MODEL, fin, out)) return null;
        car.model = fin.nextLine().trim();
        if (car.model.isEmpty()) {
            throw new IOException("Invalid model: cannot be empty");
        }
        
        if (!nextRead(P_YEAR, fin, out)) return null;
        str = fin.nextLine();
        try {
            car.year = Integer.parseInt(str);
            if (!Car.validYear(car.year)) {
                throw new IOException("Invalid year value: " + car.year);
            }
        } catch (NumberFormatException e) {
            throw new IOException("Invalid year format: " + str);
        }
        
        if (!nextRead(P_COLOR, fin, out)) return null;
        car.color = fin.nextLine().trim();
        if (car.color.isEmpty()) {
            throw new IOException("Invalid color: cannot be empty");
        }
        
        if (!nextRead(P_PRICE, fin, out)) return null;
        str = fin.nextLine();
        try {
            car.price = Double.parseDouble(str);
            if (!Car.validPrice(car.price)) {
                throw new IOException("Invalid price value: " + car.price);
            }
        } catch (NumberFormatException e) {
            throw new IOException("Invalid price format: " + str);
        }
        
        if (!nextRead(P_REGISTRATION_NUMBER, fin, out)) return null;
        car.registrationNumber = fin.nextLine().trim();
        if (!Car.validRegistrationNumber(car.registrationNumber)) {
            throw new IOException("Invalid registration number: " + car.registrationNumber);
        }
        
        return car;
    }

    public Car() {}

    @Override
    public String toString() {
        return brand + "\n" + model + "\n" + year + "\n" + 
               color + "\n" + price + "\n" + registrationNumber;
    }
    
    public static final String AREA_DEL = "\n";
    
    // Геттеры для совместимости
    public String getBrand() { return brand; }
    public String getModel() { return model; }
    public int getYear() { return year; }
    public String getColor() { return color; }
    public double getPrice() { return price; }
    public String getRegistrationNumber() { return registrationNumber; }
}