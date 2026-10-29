package carmanagement.core;

import java.io.*;
import java.util.*;
import javax.swing.table.DefaultTableModel;

public class CarFileManager {
  private static String currentDataFile = "cars.dat";
  private static String currentIdxFile = "cars.idx";

  // Инициализация бинарных файлов
  public static void initializeBinaryFiles() {
    try {
      File dataFile = new File(currentDataFile);
      File idxFile = new File(currentIdxFile);
      
      if (!dataFile.exists()) {
        dataFile.createNewFile();
      }
      
      if (!idxFile.exists()) {
        try (Index idx = new Index()) {
          idx.save(currentIdxFile);
          idx.close();
        }
      }
    } catch (Exception e) {
      System.err.println("Error initializing binary files: " + e.getMessage());
    }
  }

  public static void loadFromBinaryFiles(DefaultTableModel model) {
    try {
      model.setRowCount(0);
      initializeBinaryFiles();

      File dataFile = new File(currentDataFile);
      if (!dataFile.exists() || dataFile.length() == 0) {
        return;
      }

      try (Index idx = Index.load(currentIdxFile);
          RandomAccessFile raf = new RandomAccessFile(currentDataFile, "rw")) {

        long pos;
        while ((pos = raf.getFilePointer()) < raf.length()) {
          try {
            boolean[] wasZipped = new boolean[] { false };
            Car car = (Car) Buffer.readObject(raf, pos, wasZipped);

            Object[] rowData = {
                car.getBrand(),
                car.getModel(),
                car.getYear(),
                car.getColor(),
                car.getPrice(),
                car.getRegistrationNumber()
            };
            model.addRow(rowData);
          } catch (Exception e) {
            System.err.println("Error reading car at position " + pos + ": " + e.getMessage());
            continue;
          }
        }
      }

    } catch (Exception e) {
      System.err.println("Error loading binary files: " + e.getMessage());
      e.printStackTrace();
    }
  }

  public static int importFromTextFile(File textFile) {
    int importedCount = 0;
    try {
      List<Car> cars = new ArrayList<>();
      Scanner scanner = new Scanner(textFile, "UTF-8");

      System.out.println("Reading text file: " + textFile.getName());

      while (scanner.hasNextLine()) {
        try {
          String brand = scanner.nextLine().trim();
          if (brand.isEmpty()) {
            if (!scanner.hasNextLine()) break;
            continue;
          }

          String model = scanner.hasNextLine() ? scanner.nextLine().trim() : "";
          String yearStr = scanner.hasNextLine() ? scanner.nextLine().trim() : "";
          String color = scanner.hasNextLine() ? scanner.nextLine().trim() : "";
          String priceStr = scanner.hasNextLine() ? scanner.nextLine().trim() : "";
          String regNumber = scanner.hasNextLine() ? scanner.nextLine().trim() : "";

          if (model.isEmpty() || yearStr.isEmpty() || color.isEmpty() || 
              priceStr.isEmpty() || regNumber.isEmpty()) {
            System.err.println("Incomplete car data, skipping...");
            continue;
          }

          int year = Integer.parseInt(yearStr);
          double price = Double.parseDouble(priceStr);

          Car car = new Car();
          car.setBrand(brand);
          car.setModel(model);
          car.setYear(year);
          car.setColor(color);
          car.setPrice(price);
          car.setRegistrationNumber(regNumber);

          cars.add(car);
          System.out.println("Read car: " + brand + " " + model + " " + regNumber);

        } catch (Exception e) {
          System.err.println("Error reading car from text: " + e.getMessage());
          continue;
        }
      }
      scanner.close();
      System.out.println("Successfully read " + cars.size() + " cars from text file");

      // Загружаем индекс и записываем данные
      try (Index idx = Index.load(currentIdxFile);
          RandomAccessFile raf = new RandomAccessFile(currentDataFile, "rw")) {
        
        // Перемещаемся в конец файла для добавления новых записей
        raf.seek(raf.length());

        for (Car car : cars) {
          try {
            idx.test(car);
            long pos = Buffer.writeObject(raf, car, false);
            idx.put(car, pos);
            importedCount++;
            System.out.println("Imported car to binary: " + car.getRegistrationNumber());
          } catch (KeyNotUniqueException e) {
            System.err.println("Duplicate key: " + e.getMessage());
          }
        }

        idx.close();
      }

      System.out.println("Successfully imported " + importedCount + " cars to binary files");

    } catch (Exception e) {
      System.err.println("Error importing from text file: " + e.getMessage());
      e.printStackTrace();
    }
    return importedCount;
  }

  public static boolean addCarToBinaryFiles(Car car) {
    try {
      initializeBinaryFiles();
      
      try (Index idx = Index.load(currentIdxFile);
          RandomAccessFile raf = new RandomAccessFile(currentDataFile, "rw")) {

        raf.seek(raf.length());
        idx.test(car);
        long pos = Buffer.writeObject(raf, car, false);
        idx.put(car, pos);
        idx.close();

        System.out.println("Added car to binary files: " + car.getRegistrationNumber());
        return true;

      } catch (KeyNotUniqueException e) {
        System.err.println("Duplicate registration number: " + car.getRegistrationNumber());
        return false;
      }

    } catch (Exception e) {
      System.err.println("Error adding car: " + e.getMessage());
      e.printStackTrace();
      return false;
    }
  }

  public static boolean removeCarFromBinaryFiles(String regNumber) {
    try {
      initializeBinaryFiles();
      
      // Читаем все машины
      List<Car> allCars = readAllCarsFromBinaryFiles();
      List<Car> carsToKeep = new ArrayList<>();
      boolean found = false;
      
      for (Car car : allCars) {
        if (car.getRegistrationNumber().equalsIgnoreCase(regNumber)) {
          found = true;
          System.out.println("Found and removing: " + car.getRegistrationNumber());
        } else {
          carsToKeep.add(car);
        }
      }
      
      if (!found) {
        System.out.println("Car not found: " + regNumber);
        return false;
      }
      
      // Перезаписываем файлы только с оставшимися машинами
      try (Index idx = new Index();
           RandomAccessFile raf = new RandomAccessFile(currentDataFile, "rw")) {
        
        // Очищаем файл
        raf.setLength(0);
        
        // Записываем все машины, которые нужно сохранить
        for (Car car : carsToKeep) {
          long pos = Buffer.writeObject(raf, car, false);
          idx.put(car, pos);
        }
        
        // Сохраняем индекс
        idx.save(currentIdxFile);
        idx.close();
      }
      
      System.out.println("Car removed successfully: " + regNumber);
      System.out.println("Kept " + carsToKeep.size() + " cars.");
      return true;
      
    } catch (Exception e) {
      System.err.println("Error removing car: " + e.getMessage());
      e.printStackTrace();
      return false;
    }
  }

  public static List<Car> findCarsByRegistrationNumber(String regNumber) {
    List<Car> result = new ArrayList<>();
    try {
      initializeBinaryFiles();
      
      try (Index idx = Index.load(currentIdxFile);
          RandomAccessFile raf = new RandomAccessFile(currentDataFile, "rw")) {
        
        long pos;
        while ((pos = raf.getFilePointer()) < raf.length()) {
          try {
            boolean[] wasZipped = new boolean[] { false };
            Car car = (Car) Buffer.readObject(raf, pos, wasZipped);
            
            if (car.getRegistrationNumber().equalsIgnoreCase(regNumber)) {
              result.add(car);
            }
          } catch (Exception e) {
            System.err.println("Error reading car at position " + pos + ": " + e.getMessage());
            continue;
          }
        }
      }
    } catch (Exception e) {
      System.err.println("Search error: " + e.getMessage());
      e.printStackTrace();
    }
    return result;
  }

  // Read all cars from binary files into a List<Car>
  public static List<Car> readAllCarsFromBinaryFiles() {
    List<Car> cars = new ArrayList<>();
    try {
      initializeBinaryFiles();
      
      File dataFile = new File(currentDataFile);
      if (dataFile.length() == 0) {
        return cars;
      }

      try (Index idx = Index.load(currentIdxFile);
          RandomAccessFile raf = new RandomAccessFile(currentDataFile, "rw")) {

        long pos;
        while ((pos = raf.getFilePointer()) < raf.length()) {
          try {
            boolean[] wasZipped = new boolean[] { false };
            Car car = (Car) Buffer.readObject(raf, pos, wasZipped);
            cars.add(car);
          } catch (Exception e) {
            System.err.println("Error reading car at position " + pos + ": " + e.getMessage());
            continue;
          }
        }
      }
    } catch (Exception e) {
      System.err.println("Error reading all cars: " + e.getMessage());
      e.printStackTrace();
    }
    return cars;
  }

  // Sort cars and update table model
  public static void sortBinaryFiles(String type, boolean reverse, DefaultTableModel model) {
    try {
      List<Car> cars = readAllCarsFromBinaryFiles();
      
      Comparator<Car> comparator = null;
      switch (type) {
        case "Brand":
          comparator = Comparator.comparing(Car::getBrand, String.CASE_INSENSITIVE_ORDER);
          break;
        case "Model":
          comparator = Comparator.comparing(Car::getModel, String.CASE_INSENSITIVE_ORDER);
          break;
        case "Registration Number":
          comparator = Comparator.comparing(Car::getRegistrationNumber, String.CASE_INSENSITIVE_ORDER);
          break;
        case "Year":
          comparator = Comparator.comparingInt(Car::getYear);
          break;
        case "Price":
          comparator = Comparator.comparingDouble(Car::getPrice);
          break;
      }

      if (comparator != null) {
        if (reverse) {
          comparator = comparator.reversed();
        }
        cars.sort(comparator);
      }

      model.setRowCount(0);
      for (Car car : cars) {
        Object[] rowData = {
            car.getBrand(),
            car.getModel(),
            car.getYear(),
            car.getColor(),
            car.getPrice(),
            car.getRegistrationNumber()
        };
        model.addRow(rowData);
      }

    } catch (Exception e) {
      System.err.println("Sort error: " + e.getMessage());
      e.printStackTrace();
    }
  }

  public static void showAllFromBinaryFiles(DefaultTableModel model) {
    loadFromBinaryFiles(model);
  }

  public static boolean binaryFilesExist() {
    File dataFile = new File(currentDataFile);
    File idxFile = new File(currentIdxFile);
    return dataFile.exists() && idxFile.exists() && dataFile.length() > 0;
  }

  public static void createEmptyFiles() {
    try {
      new File(currentDataFile).createNewFile();
      new File(currentIdxFile).createNewFile();
      try (Index idx = new Index()) {
        idx.save(currentIdxFile);
        idx.close();
      }
      System.out.println("Created empty binary files");
    } catch (IOException e) {
      System.err.println("Error creating empty files: " + e.getMessage());
    }
  }

public static void loadAllCarsToTable(DefaultTableModel tableModel) {
   tableModel.setRowCount(0);
   List<Car> cars = readAllCarsFromBinaryFiles();
   
   for (Car car : cars) {
       Object[] row = {
           car.getBrand(),
           car.getModel(),
           car.getYear(),
           car.getColor(),
           String.format("%.2f", car.getPrice()),
           car.getRegistrationNumber()
       };
       tableModel.addRow(row);
   }
}
public static List<Car> getSortedCars(String sortBy, boolean reverse) {
    List<Car> cars = readAllCarsFromBinaryFiles();
    
    Comparator<Car> comparator = null;
    
    switch (sortBy) {
        case "Brand":
            comparator = Comparator.comparing(Car::getBrand, String.CASE_INSENSITIVE_ORDER);
            break;
        case "Model":
            comparator = Comparator.comparing(Car::getModel, String.CASE_INSENSITIVE_ORDER);
            break;
        case "Registration Number":
            comparator = Comparator.comparing(Car::getRegistrationNumber, String.CASE_INSENSITIVE_ORDER);
            break;
        case "Year":
            comparator = Comparator.comparingInt(Car::getYear);
            break;
        case "Price":
            comparator = Comparator.comparingDouble(Car::getPrice);
            break;
        default:
            comparator = Comparator.comparing(Car::getBrand, String.CASE_INSENSITIVE_ORDER);
    }
    
    if (reverse) {
        comparator = comparator.reversed();
    }
    
    Collections.sort(cars, comparator);
    return cars;
}
}