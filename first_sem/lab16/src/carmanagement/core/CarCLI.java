package carmanagement.core;

import java.util.*;
import java.io.*;

public class CarCLI {
  private static Scanner scanner = new Scanner(System.in);
  private static final String DEFAULT_TXT_FILE = "cars.txt";

  public static void main(String[] args) {
    // Инициализируем файловую систему при запуске
    initializeBinaryFiles();
    
    while (true) {
      printMenu();
      String choice = scanner.nextLine().trim();
      switch (choice) {
        case "1": // Import from text file
          importFromText();
          break;
        case "2": // Show all cars
          showAllCars();
          break;
        case "3": // Add a car
          addCar();
          break;
        case "4": // Remove by registration
          removeCar();
          break;
        case "5": // Find by registration
          findCar();
          break;
        case "6": // Show sorted cars
          showSorted();
          break;
        case "7": // Показать информацию о файлах
          showFileInfo();
          break;
        case "0":
          System.out.println("Goodbye!");
          return;
        default:
          System.out.println("Unknown option. Try again.");
      }
      System.out.println("\nPress Enter to continue...");
      scanner.nextLine();
    }
  }

  private static void printMenu() {
    System.out.println("\n--- Car Management CLI ---");
    System.out.println("1. Import cars from text file (cars.txt)");
    System.out.println("2. Show all cars");
    System.out.println("3. Add a car");
    System.out.println("4. Remove car by registration number");
    System.out.println("5. Find car by registration number");
    System.out.println("6. Show cars sorted");
    System.out.println("7. Show file information");
    System.out.println("0. Exit");
    System.out.print("Choose menu option: ");
  }

  private static void initializeBinaryFiles() {
    try {
      File dataFile = new File("cars.dat");
      File idxFile = new File("cars.idx");
      
      // Если файлы не существуют, создаем пустые
      if (!dataFile.exists() || !idxFile.exists()) {
        System.out.println("Initializing binary files...");
        // Создаем пустые файлы
        dataFile.createNewFile();
        idxFile.createNewFile();
        // Сохраняем пустой индекс
        try (Index idx = new Index()) {
          idx.save("cars.idx");
          idx.close();
        }
        System.out.println("Binary files created: cars.dat, cars.idx");
      } else {
        System.out.println("Binary files found: cars.dat (" + dataFile.length() + " bytes), " +
                          "cars.idx (" + idxFile.length() + " bytes)");
      }
    } catch (IOException e) {
      System.err.println("Error initializing binary files: " + e.getMessage());
    }
  }

  private static void importFromText() {
    // Пытаемся найти файл в нескольких местах
    String[] possiblePaths = {
      DEFAULT_TXT_FILE,
      "data/" + DEFAULT_TXT_FILE,
      "src/" + DEFAULT_TXT_FILE,
      "resources/" + DEFAULT_TXT_FILE
    };
    
    File textFile = null;
    for (String path : possiblePaths) {
      File f = new File(path);
      if (f.exists() && f.isFile()) {
        textFile = f;
        break;
      }
    }
    
    if (textFile == null) {
      System.out.println("Text file not found. Please enter path manually or");
      System.out.println("create a 'cars.txt' file in the project directory.");
      System.out.print("Enter path to text file (or press Enter to cancel): ");
      String path = scanner.nextLine().trim();
      if (path.isEmpty()) {
        return;
      }
      textFile = new File(path);
      if (!textFile.exists()) {
        System.out.println("File not found: " + path);
        return;
      }
    } else {
      System.out.println("Found text file: " + textFile.getPath());
    }
    
    System.out.print("Import from " + textFile.getName() + "? (y/n): ");
    String confirm = scanner.nextLine().trim().toLowerCase();
    if (!confirm.equals("y")) {
      System.out.println("Import cancelled.");
      return;
    }
    
    int count = CarFileManager.importFromTextFile(textFile);
    if (count > 0) {
      System.out.println("Successfully imported " + count + " cars from " + textFile.getName());
      System.out.println("Data saved to binary files: cars.dat, cars.idx");
    } else {
      System.out.println("No cars were imported. File might be empty or in wrong format.");
    }
  }

  private static void showAllCars() {
    System.out.println("\n=== All Cars in Database ===");
    List<Car> cars = CarFileManager.readAllCarsFromBinaryFiles();
    if (cars.isEmpty()) {
      System.out.println("No cars in database.");
    } else {
      printCarsList(cars);
      System.out.println("Total: " + cars.size() + " cars");
    }
  }

  private static void addCar() {
    System.out.println("\n=== Add New Car ===");
    System.out.println("Enter car data (leave empty to cancel):");
    try {
      Car car = readCarFromConsole();
      if (car == null) {
        System.out.println("Operation cancelled.");
        return;
      }
      boolean ok = CarFileManager.addCarToBinaryFiles(car);
      if (ok) {
        System.out.println("✓ Car added successfully: " + car.getRegistrationNumber());
        System.out.println("Data saved to binary files.");
      } else {
        System.out.println("✗ Failed to add car. Registration number might already exist.");
      }
    } catch (Exception e) {
      System.out.println("Error: " + e.getMessage());
      System.out.println("Please check your input and try again.");
    }
  }

  private static void removeCar() {
    System.out.println("\n=== Remove Car ===");
    System.out.print("Enter registration number to remove: ");
    String reg = scanner.nextLine().trim();
    if (reg.isEmpty()) {
      System.out.println("Operation cancelled.");
      return;
    }
    
    System.out.print("Remove car with registration '" + reg + "'? (y/n): ");
    String confirm = scanner.nextLine().trim().toLowerCase();
    if (!confirm.equals("y")) {
      System.out.println("Operation cancelled.");
      return;
    }
    
    boolean ok = CarFileManager.removeCarFromBinaryFiles(reg);
    if (ok) {
      System.out.println("✓ Car removed successfully.");
      System.out.println("Binary files updated.");
    } else {
      System.out.println("✗ Car not found: " + reg);
    }
  }

  private static void findCar() {
    System.out.println("\n=== Find Car ===");
    System.out.print("Enter registration number to find: ");
    String reg = scanner.nextLine().trim();
    if (reg.isEmpty()) {
      System.out.println("Operation cancelled.");
      return;
    }
    
    List<Car> result = CarFileManager.findCarsByRegistrationNumber(reg);
    if (result.isEmpty()) {
      System.out.println("No cars found with registration: " + reg);
    } else {
      System.out.println("Found " + result.size() + " car(s):");
      printCarsList(result);
    }
  }

  private static void showSorted() {
    System.out.println("\n=== Sort Cars ===");
    System.out.println("Available sort fields: brand, model, year, color, price, registration");
    System.out.print("Sort by: ");
    String sortField = scanner.nextLine().trim().toLowerCase();
    
    if (sortField.isEmpty()) {
      System.out.println("Using default sort: brand");
      sortField = "brand";
    }
    
    List<Car> cars = CarFileManager.readAllCarsFromBinaryFiles();
    if (cars.isEmpty()) {
      System.out.println("No cars to sort.");
      return;
    }
    
    System.out.print("Sort direction (asc/desc) [asc]: ");
    String direction = scanner.nextLine().trim().toLowerCase();
    boolean reverse = direction.equals("desc");
    
    Comparator<Car> comparator = getComparator(sortField);
    if (reverse) {
      comparator = comparator.reversed();
      System.out.println("Sorting by " + sortField + " in descending order...");
    } else {
      System.out.println("Sorting by " + sortField + " in ascending order...");
    }
    
    cars.sort(comparator);
    printCarsList(cars);
    System.out.println("Sorted " + cars.size() + " cars");
  }

  private static void showFileInfo() {
    System.out.println("\n=== File Information ===");
    
    // Проверяем текстовый файл
    File txtFile = new File(DEFAULT_TXT_FILE);
    if (txtFile.exists()) {
      System.out.println("Text file: " + txtFile.getPath() + 
                        " (" + txtFile.length() + " bytes)");
    } else {
      System.out.println("Text file not found: " + DEFAULT_TXT_FILE);
    }
    
    // Проверяем бинарные файлы
    File dataFile = new File("cars.dat");
    File idxFile = new File("cars.idx");
    
    if (dataFile.exists() && idxFile.exists()) {
      System.out.println("Binary data file: cars.dat (" + dataFile.length() + " bytes)");
      System.out.println("Binary index file: cars.idx (" + idxFile.length() + " bytes)");
      
      // Читаем количество машин из бинарных файлов
      List<Car> cars = CarFileManager.readAllCarsFromBinaryFiles();
      System.out.println("Cars in database: " + cars.size());
      
      if (!cars.isEmpty()) {
        System.out.println("\nSample car from database:");
        System.out.printf("%-10s %-10s %-6s %-10s %-10s %-15s\n",
            "Brand", "Model", "Year", "Color", "Price", "Registration");
        Car sample = cars.get(0);
        System.out.printf("%-10s %-10s %-6d %-10s %-10.2f %-15s\n",
            sample.getBrand(), sample.getModel(), sample.getYear(), 
            sample.getColor(), sample.getPrice(), sample.getRegistrationNumber());
      }
    } else {
      System.out.println("Binary files not found or incomplete.");
      System.out.println("Use option 1 to import data from text file.");
    }
  }

  // Reads full car data from console
  private static Car readCarFromConsole() throws IOException {
    Car car = new Car();
    
    System.out.print("Brand: ");
    String brand = scanner.nextLine().trim();
    if (brand.isEmpty()) return null;
    car.setBrand(brand);

    System.out.print("Model: ");
    String model = scanner.nextLine().trim();
    if (model.isEmpty()) return null;
    car.setModel(model);

    System.out.print("Year: ");
    String yearStr = scanner.nextLine().trim();
    if (yearStr.isEmpty()) return null;
    int year = Integer.parseInt(yearStr);
    car.setYear(year);

    System.out.print("Color: ");
    String color = scanner.nextLine().trim();
    if (color.isEmpty()) return null;
    car.setColor(color);

    System.out.print("Price: ");
    String priceStr = scanner.nextLine().trim();
    if (priceStr.isEmpty()) return null;
    double price = Double.parseDouble(priceStr);
    car.setPrice(price);

    System.out.print("Registration Number: ");
    String reg = scanner.nextLine().trim();
    if (reg.isEmpty()) return null;
    car.setRegistrationNumber(reg);

    return car;
  }

  // Prints a list of cars
  private static void printCarsList(List<Car> cars) {
    System.out.println("\n" + "-".repeat(80));
    System.out.printf("%-15s %-15s %-6s %-12s %-12s %-15s\n",
        "Brand", "Model", "Year", "Color", "Price", "Registration");
    System.out.println("-".repeat(80));
    
    for (Car c : cars) {
      System.out.printf("%-15s %-15s %-6d %-12s %-12.2f %-15s\n",
          c.getBrand(), c.getModel(), c.getYear(), c.getColor(), 
          c.getPrice(), c.getRegistrationNumber());
    }
    System.out.println("-".repeat(80));
  }

  // Returns appropriate Comparator<Car>
  private static Comparator<Car> getComparator(String key) {
    switch (key) {
      case "brand":
        return Comparator.comparing(Car::getBrand, String.CASE_INSENSITIVE_ORDER);
      case "model":
        return Comparator.comparing(Car::getModel, String.CASE_INSENSITIVE_ORDER);
      case "year":
        return Comparator.comparingInt(Car::getYear);
      case "color":
        return Comparator.comparing(Car::getColor, String.CASE_INSENSITIVE_ORDER);
      case "price":
        return Comparator.comparingDouble(Car::getPrice);
      case "registration":
        return Comparator.comparing(Car::getRegistrationNumber, String.CASE_INSENSITIVE_ORDER);
      default:
        System.out.println("Unknown sort field '" + key + "'. Using brand.");
        return Comparator.comparing(Car::getBrand, String.CASE_INSENSITIVE_ORDER);
    }
  }
}