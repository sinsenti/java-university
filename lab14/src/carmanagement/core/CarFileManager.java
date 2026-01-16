package carmanagement.core;

import java.io.*;
import java.util.*;

public class CarFileManager {
  private static String currentDataFile = "cars.dat";
  private static String currentIdxFile = "cars.idx";

  private static void ensureBinaryFilesExist() throws IOException {
    File dataFile = new File(currentDataFile);
    File idxFile = new File(currentIdxFile);

    if (!dataFile.exists()) {
      dataFile.createNewFile();
      System.out.println("Created data file: " + currentDataFile);
    }

    if (!idxFile.exists()) {
      try (Index idx = new Index()) {
        idx.save(currentIdxFile);
        idx.close();
      }
      System.out.println("Created index file: " + currentIdxFile);
    }
  }

  public static int importFromTextFile(File textFile) {
    int importedCount = 0;
    try {
      ensureBinaryFilesExist();

      List<Car> cars = new ArrayList<>();
      FileInputStream fis = new FileInputStream(textFile);
      Scanner scanner = new Scanner(fis, "UTF-8");

      System.out.println("Reading text file: " + textFile.getName());

      int lineCount = 0;
      while (scanner.hasNextLine()) {
        lineCount++;
        try {
          String brand = scanner.nextLine().trim();
          if (brand.isEmpty()) {
            continue;
          }

          if (!scanner.hasNextLine()) {
            System.err.println("Error: Incomplete car data at line " + lineCount);
            break;
          }
          String model = scanner.nextLine().trim();
          lineCount++;

          if (!scanner.hasNextLine()) {
            System.err.println("Error: Incomplete car data at line " + lineCount);
            break;
          }
          String yearStr = scanner.nextLine().trim();
          lineCount++;

          if (!scanner.hasNextLine()) {
            System.err.println("Error: Incomplete car data at line " + lineCount);
            break;
          }
          String color = scanner.nextLine().trim();
          lineCount++;

          if (!scanner.hasNextLine()) {
            System.err.println("Error: Incomplete car data at line " + lineCount);
            break;
          }
          String priceStr = scanner.nextLine().trim();
          lineCount++;

          if (!scanner.hasNextLine()) {
            System.err.println("Error: Incomplete car data at line " + lineCount);
            break;
          }
          String regNumber = scanner.nextLine().trim();
          lineCount++;

          if (brand.isEmpty() || model.isEmpty() || yearStr.isEmpty() ||
              color.isEmpty() || priceStr.isEmpty() || regNumber.isEmpty()) {
            System.err.println("Warning: Incomplete car data at line " + (lineCount - 5) + ", skipping...");
            continue;
          }

          int year;
          double price;
          try {
            year = Integer.parseInt(yearStr);
            price = Double.parseDouble(priceStr);
          } catch (NumberFormatException e) {
            System.err.println("Error: Invalid number format at line " + (lineCount - 5) + ": " + e.getMessage());
            continue;
          }

          Car car = new Car();
          car.setBrand(brand);
          car.setModel(model);
          car.setYear(year);
          car.setColor(color);
          car.setPrice(price);
          car.setRegistrationNumber(regNumber);

          cars.add(car);
          System.out.println("Read car: " + brand + " " + model + " (" + regNumber + ")");

        } catch (Exception e) {
          System.err.println("Error reading car at line " + lineCount + ": " + e.getMessage());
          continue;
        }
      }
      scanner.close();
      System.out.println("Successfully read " + cars.size() + " cars from text file");

      if (cars.isEmpty()) {
        System.out.println("No valid cars found in text file.");
        return 0;
      }

      try (Index idx = Index.load(currentIdxFile);
          RandomAccessFile raf = new RandomAccessFile(currentDataFile, "rw")) {

        raf.seek(raf.length());

        int duplicates = 0;
        for (Car car : cars) {
          try {
            idx.test(car);
            long pos = Buffer.writeObject(raf, car, false);
            idx.put(car, pos);
            importedCount++;
            System.out.println("Imported: " + car.getRegistrationNumber());
          } catch (KeyNotUniqueException e) {
            duplicates++;
            System.err.println("Duplicate registration number: " + car.getRegistrationNumber());
          }
        }

        idx.close();

        if (duplicates > 0) {
          System.out.println("Skipped " + duplicates + " duplicate(s).");
        }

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
      ensureBinaryFilesExist();

      try (Index idx = Index.load(currentIdxFile);
          RandomAccessFile raf = new RandomAccessFile(currentDataFile, "rw")) {

        raf.seek(raf.length());

        idx.test(car);

        long pos = Buffer.writeObject(raf, car, false);

        idx.put(car, pos);

        idx.close();

        System.out.println("Car added at position: " + pos);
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
      ensureBinaryFilesExist();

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

      try (Index idx = new Index();
          RandomAccessFile raf = new RandomAccessFile(currentDataFile, "rw")) {

        raf.setLength(0);

        for (Car car : carsToKeep) {
          long pos = Buffer.writeObject(raf, car, false);
          idx.put(car, pos);
        }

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
    try (Index idx = Index.load(currentIdxFile);
        RandomAccessFile raf = new RandomAccessFile(currentDataFile, "r")) {

      Long[] positions = idx.regNumbers.get(regNumber);
      if (positions != null) {
        for (Long pos : positions) {
          boolean[] wasZipped = new boolean[] { false };
          Car car = (Car) Buffer.readObject(raf, pos, wasZipped);
          result.add(car);
        }
      }
    } catch (Exception e) {
    }
    return result;
  }

  public static List<Car> readAllCarsFromBinaryFiles() {
    List<Car> cars = new ArrayList<>();
    try {
      ensureBinaryFilesExist();

      File dataFile = new File(currentDataFile);
      if (dataFile.length() == 0) {
        System.out.println("Data file is empty.");
        return cars;
      }

      try (Index idx = Index.load(currentIdxFile);
          RandomAccessFile raf = new RandomAccessFile(currentDataFile, "rw")) {

        long pos;
        int count = 0;
        while ((pos = raf.getFilePointer()) < raf.length()) {
          try {
            boolean[] wasZipped = new boolean[] { false };
            Car car = (Car) Buffer.readObject(raf, pos, wasZipped);
            cars.add(car);
            count++;
          } catch (Exception e) {
            System.err.println("Error reading car at position " + pos + ": " + e.getMessage());
            continue;
          }
        }
        System.out.println("Read " + count + " cars from binary files.");
      }
    } catch (Exception e) {
      System.err.println("Error reading all cars: " + e.getMessage());
      e.printStackTrace();
    }
    return cars;
  }

  public static List<Car> findCarsByBrand(String brand) {
    List<Car> result = new ArrayList<>();
    if (brand == null) {
      return result;
    }
    String target = brand.trim().toLowerCase();

    try {
      ensureBinaryFilesExist();
      File dataFile = new File(currentDataFile);
      if (dataFile.length() == 0) {
        return result;
      }

      try (RandomAccessFile raf = new RandomAccessFile(currentDataFile, "r")) {
        long pos;
        while ((pos = raf.getFilePointer()) < raf.length()) {
          try {
            boolean[] wasZipped = new boolean[] { false };
            Car car = (Car) Buffer.readObject(raf, pos, wasZipped);
            if (car != null && car.getBrand() != null &&
                car.getBrand().trim().toLowerCase().equals(target)) {
              result.add(car);
            }
          } catch (Exception e) {
          }
        }
      }
    } catch (Exception e) {
    }
    return result;
  }

}
