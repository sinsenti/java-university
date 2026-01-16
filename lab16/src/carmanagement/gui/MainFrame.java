package carmanagement.gui;

import carmanagement.core.Car;
import carmanagement.core.CarFileManager;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.util.List;
import java.util.Comparator;
import java.util.Collections;

public class MainFrame extends JFrame {
  private JPanel contentPane;
  private JTable carTable;
  private JTextField statusField;

  private static final String[] TABLE_HEADER = {
      "Brand", "Model", "Year", "Color", "Price", "Registration Number"
  };

  private static final int[] TABLE_COLUMN_WIDTHS = { 120, 150, 60, 100, 80, 120 };

  public static void main(String[] args) {
    EventQueue.invokeLater(() -> {
      try {
        MainFrame frame = new MainFrame();
        frame.setVisible(true);
      } catch (Exception e) {
        e.printStackTrace();
      }
    });
  }

  public MainFrame() {
    initializeUI();
    loadCarsFromBinary();
  }

  private void initializeUI() {
    setTitle("Car Management System");
    setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    setBounds(100, 100, 900, 600);

    contentPane = new JPanel();
    contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
    contentPane.setLayout(new BorderLayout(0, 0));
    setContentPane(contentPane);

    createMenuBar();
    createTable();
    createStatusBar();

    setLocationRelativeTo(null);
  }

  private void createMenuBar() {
    JMenuBar menuBar = new JMenuBar();

    JMenu mnFile = new JMenu("File");
    JMenuItem mntmOpenText = new JMenuItem("Import from Text File");
    JMenuItem mntmReload = new JMenuItem("Reload from Binary");
    JMenuItem mntmExit = new JMenuItem("Exit");

    mnFile.add(mntmOpenText);
    mnFile.add(mntmReload);
    mnFile.addSeparator();
    mnFile.add(mntmExit);

    JMenu mnCommands = new JMenu("Commands");
    JMenuItem mntmAddCar = new JMenuItem("Add Car");
    JMenuItem mntmRemoveCar = new JMenuItem("Remove Car");
    JMenuItem mntmShowAll = new JMenuItem("Show All Cars");
    JMenuItem mntmSortCars = new JMenuItem("Sort Cars");
    JMenuItem mntmFindCar = new JMenuItem("Find Car");

    mnCommands.add(mntmAddCar);
    mnCommands.add(mntmRemoveCar);
    mnCommands.addSeparator();
    mnCommands.add(mntmShowAll);
    mnCommands.add(mntmSortCars);
    mnCommands.add(mntmFindCar);

    JMenu mnHelp = new JMenu("Help");
    JMenuItem mntmAbout = new JMenuItem("About");
    mnHelp.add(mntmAbout);

    menuBar.add(mnFile);
    menuBar.add(mnCommands);
    menuBar.add(mnHelp);

    setJMenuBar(menuBar);

    mntmOpenText.addActionListener(e -> importFromTextFile());
    mntmReload.addActionListener(e -> loadCarsFromBinary());
    mntmExit.addActionListener(e -> System.exit(0));
    mntmAddCar.addActionListener(e -> showAddCarDialog());
    mntmRemoveCar.addActionListener(e -> removeSelectedCar());
    mntmShowAll.addActionListener(e -> loadCarsFromBinary());
    mntmSortCars.addActionListener(e -> showSortDialog());
    mntmFindCar.addActionListener(e -> showFindDialog());
    mntmAbout.addActionListener(e -> showAbout());
  }

  private void createTable() {
    DefaultTableModel model = new DefaultTableModel(TABLE_HEADER, 0) {
      @Override
      public boolean isCellEditable(int row, int column) {
        return false;
      }
    };

    carTable = new JTable(model);
    carTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

    for (int i = 0; i < TABLE_COLUMN_WIDTHS.length; i++) {
      carTable.getColumnModel().getColumn(i).setPreferredWidth(TABLE_COLUMN_WIDTHS[i]);
    }

    JScrollPane scrollPane = new JScrollPane(carTable);
    contentPane.add(scrollPane, BorderLayout.CENTER);
  }

  private void createStatusBar() {
    statusField = new JTextField();
    statusField.setEditable(false);
    statusField.setText("Ready");
    contentPane.add(statusField, BorderLayout.SOUTH);
  }

  private void loadCarsFromBinary() {
    DefaultTableModel model = (DefaultTableModel) carTable.getModel();
    model.setRowCount(0);

    List<Car> cars = CarFileManager.readAllCarsFromBinaryFiles();
    for (Car car : cars) {
      Object[] row = {
          car.getBrand(),
          car.getModel(),
          car.getYear(),
          car.getColor(),
          String.format("%.2f", car.getPrice()),
          car.getRegistrationNumber()
      };
      model.addRow(row);
    }

    statusField.setText("Loaded " + cars.size() + " cars from binary files");
  }

  private void importFromTextFile() {
    JFileChooser fileChooser = new JFileChooser();
    fileChooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
        "Text files (*.txt)", "txt"));

    if (fileChooser.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
      File selectedFile = fileChooser.getSelectedFile();
      int count = CarFileManager.importFromTextFile(selectedFile);

      if (count > 0) {
        loadCarsFromBinary();
        JOptionPane.showMessageDialog(this,
            "Successfully imported " + count + " cars",
            "Import Successful", JOptionPane.INFORMATION_MESSAGE);
      } else {
        JOptionPane.showMessageDialog(this,
            "No cars imported. Check file format.",
            "Import Failed", JOptionPane.WARNING_MESSAGE);
      }
    }
  }

  private void showAddCarDialog() {
    AddCarDialog dialog = new AddCarDialog(this);
    dialog.setVisible(true);

    if (dialog.isSuccess()) {
      Car car = dialog.getCar();
      if (CarFileManager.addCarToBinaryFiles(car)) {
        loadCarsFromBinary();
        JOptionPane.showMessageDialog(this,
            "Car added successfully",
            "Success", JOptionPane.INFORMATION_MESSAGE);
      } else {
        JOptionPane.showMessageDialog(this,
            "Failed to add car. Registration number might already exist.",
            "Error", JOptionPane.ERROR_MESSAGE);
      }
    }
  }

  private void removeSelectedCar() {
    int selectedRow = carTable.getSelectedRow();
    if (selectedRow == -1) {
      JOptionPane.showMessageDialog(this,
          "Please select a car to remove",
          "No Selection", JOptionPane.WARNING_MESSAGE);
      return;
    }

    String regNumber = (String) carTable.getValueAt(selectedRow, 5);
    int confirm = JOptionPane.showConfirmDialog(this,
        "Remove car with registration number: " + regNumber + "?",
        "Confirm Removal", JOptionPane.YES_NO_OPTION);

    if (confirm == JOptionPane.YES_OPTION) {
      if (CarFileManager.removeCarFromBinaryFiles(regNumber)) {
        loadCarsFromBinary();
        JOptionPane.showMessageDialog(this,
            "Car removed successfully",
            "Success", JOptionPane.INFORMATION_MESSAGE);
      } else {
        JOptionPane.showMessageDialog(this,
            "Failed to remove car",
            "Error", JOptionPane.ERROR_MESSAGE);
      }
    }
  }

  private void showSortDialog() {
    SortedDialog dialog = new SortedDialog(this);
    dialog.setVisible(true);

    if (dialog.isConfirmed()) {
      String sortField = dialog.getSortField();
      boolean reverse = dialog.isReverse();

      List<Car> cars = CarFileManager.readAllCarsFromBinaryFiles();

      Comparator<Car> comparator = createComparator(sortField);

      if (reverse) {
        comparator = comparator.reversed();
      }

      Collections.sort(cars, comparator);

      DefaultTableModel model = (DefaultTableModel) carTable.getModel();
      model.setRowCount(0);

      for (Car car : cars) {
        Object[] row = {
            car.getBrand(),
            car.getModel(),
            car.getYear(),
            car.getColor(),
            String.format("%.2f", car.getPrice()),
            car.getRegistrationNumber()
        };
        model.addRow(row);
      }

      String direction = reverse ? "descending" : "ascending";
      statusField.setText("Sorted by " + sortField + " (" + direction + ") - " + cars.size() + " cars");

      JOptionPane.showMessageDialog(this,
          "Cars sorted by " + sortField + " in " + direction + " order",
          "Sort Complete", JOptionPane.INFORMATION_MESSAGE);
    }
  }

  private Comparator<Car> createComparator(String sortField) {
    switch (sortField) {
      case "Brand":
        return Comparator.comparing(Car::getBrand, String.CASE_INSENSITIVE_ORDER);
      case "Model":
        return Comparator.comparing(Car::getModel, String.CASE_INSENSITIVE_ORDER);
      case "Year":
        return Comparator.comparingInt(Car::getYear);
      case "Price":
        return Comparator.comparingDouble(Car::getPrice);
      case "Registration Number":
        return Comparator.comparing(Car::getRegistrationNumber, String.CASE_INSENSITIVE_ORDER);
      default:
        return Comparator.comparing(Car::getBrand, String.CASE_INSENSITIVE_ORDER);
    }
  }

  private void showFindDialog() {
    FindCarDialog dialog = new FindCarDialog(this);
    dialog.setVisible(true);

    if (dialog.isConfirmed()) {
      String searchType = dialog.getSearchType();
      String searchCondition = dialog.getSearchCondition();
      String searchValue = dialog.getSearchValue();

      DefaultTableModel model = (DefaultTableModel) carTable.getModel();
      model.setRowCount(0);

      List<Car> cars = CarFileManager.readAllCarsFromBinaryFiles();
      int count = 0;

      try {
        for (Car car : cars) {
          boolean match = false;

          switch (searchType) {
            case "Brand":
              if ("Equals".equals(searchCondition)) {
                match = car.getBrand().equalsIgnoreCase(searchValue.trim());
              } else if ("Contains".equals(searchCondition)) {
                match = car.getBrand().toLowerCase().contains(searchValue.toLowerCase().trim());
              }
              break;

            case "Model":
              if ("Equals".equals(searchCondition)) {
                match = car.getModel().equalsIgnoreCase(searchValue.trim());
              } else if ("Contains".equals(searchCondition)) {
                match = car.getModel().toLowerCase().contains(searchValue.toLowerCase().trim());
              }
              break;

            case "Registration Number":
              if ("Equals".equals(searchCondition)) {
                match = car.getRegistrationNumber().equalsIgnoreCase(searchValue.trim());
              } else if ("Contains".equals(searchCondition)) {
                match = car.getRegistrationNumber().toLowerCase().contains(searchValue.toLowerCase().trim());
              }
              break;

            case "Year":
              try {
                int searchYear = Integer.parseInt(searchValue.trim());
                int carYear = car.getYear();

                if ("Equals".equals(searchCondition)) {
                  match = carYear == searchYear;
                } else if ("Greater than".equals(searchCondition)) {
                  match = carYear > searchYear;
                } else if ("Less than".equals(searchCondition)) {
                  match = carYear < searchYear;
                }
              } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this,
                    "Please enter a valid number for year search",
                    "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
              }
              break;

            case "Price":
              try {
                double searchPrice = Double.parseDouble(searchValue.trim());
                double carPrice = car.getPrice();

                if ("Equals".equals(searchCondition)) {
                  match = Math.abs(carPrice - searchPrice) < 0.01;
                } else if ("Greater than".equals(searchCondition)) {
                  match = carPrice > searchPrice;
                } else if ("Less than".equals(searchCondition)) {
                  match = carPrice < searchPrice;
                }
              } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this,
                    "Please enter a valid number for price search",
                    "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
              }
              break;
          }

          if (match) {
            Object[] row = {
                car.getBrand(),
                car.getModel(),
                car.getYear(),
                car.getColor(),
                String.format("%.2f", car.getPrice()),
                car.getRegistrationNumber()
            };
            model.addRow(row);
            count++;
          }
        }

        statusField.setText("Found " + count + " cars where " +
            searchType + " " + searchCondition.toLowerCase() +
            " " + searchValue);

        if (count == 0) {
          JOptionPane.showMessageDialog(this,
              "No cars found matching the search criteria",
              "No Results", JOptionPane.INFORMATION_MESSAGE);
        }

      } catch (Exception e) {
        JOptionPane.showMessageDialog(this,
            "Error during search: " + e.getMessage(),
            "Search Error", JOptionPane.ERROR_MESSAGE);
      }
    }
  }

  private void showAbout() {
    JOptionPane.showMessageDialog(this,
        "Car Management System\n" +
            "Laboratory Work #8\n" +
            "Using binary files: cars.dat, cars.idx\n" +
            "Features: Import, Add, Remove, Find, Sort",
        "About", JOptionPane.INFORMATION_MESSAGE);
  }
}
