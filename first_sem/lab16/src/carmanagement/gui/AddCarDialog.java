package carmanagement.gui;

import carmanagement.core.Car;
import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.awt.event.*;

public class AddCarDialog extends JDialog {
  private JPanel contentPane;
  private JButton btnOK;
  private JButton btnCancel;
  private JTextField brandField;
  private JTextField modelField;
  private JTextField yearField;
  private JTextField colorField;
  private JTextField priceField;
  private JTextField regNumberField;

  private boolean success = false;
  private Car car;

  public AddCarDialog(JFrame parent) {
    super(parent, "Add New Car", true);
    initializeComponents();
    setupEventHandlers();
    pack();
    setLocationRelativeTo(parent);
  }

  private void initializeComponents() {
    contentPane = new JPanel();
    contentPane.setLayout(new BorderLayout());
    setContentPane(contentPane);

    JPanel fieldsPanel = new JPanel();
    fieldsPanel.setLayout(new GridLayout(6, 2, 5, 5));
    fieldsPanel.setBorder(new TitledBorder("Car Information"));

    fieldsPanel.add(new JLabel("Brand:"));
    brandField = new JTextField(20);
    fieldsPanel.add(brandField);

    fieldsPanel.add(new JLabel("Model:"));
    modelField = new JTextField(20);
    fieldsPanel.add(modelField);

    fieldsPanel.add(new JLabel("Year:"));
    yearField = new JTextField(20);
    fieldsPanel.add(yearField);

    fieldsPanel.add(new JLabel("Color:"));
    colorField = new JTextField(20);
    fieldsPanel.add(colorField);

    fieldsPanel.add(new JLabel("Price:"));
    priceField = new JTextField(20);
    fieldsPanel.add(priceField);

    fieldsPanel.add(new JLabel("Registration Number:"));
    regNumberField = new JTextField(20);
    fieldsPanel.add(regNumberField);

    contentPane.add(fieldsPanel, BorderLayout.CENTER);

    JPanel buttonPanel = new JPanel();
    btnOK = new JButton("OK");
    btnCancel = new JButton("Cancel");
    buttonPanel.add(btnOK);
    buttonPanel.add(btnCancel);

    contentPane.add(buttonPanel, BorderLayout.SOUTH);
  }

  private void setupEventHandlers() {
    btnOK.addActionListener(e -> onOK());
    btnCancel.addActionListener(e -> onCancel());

    contentPane.registerKeyboardAction(e -> onCancel(),
        KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
        JComponent.WHEN_ANCESTOR_OF_FOCUSED_COMPONENT);
  }

  private void onOK() {
    if (validateInput()) {
      car = new Car();
      car.setBrand(brandField.getText().trim());
      car.setModel(modelField.getText().trim());
      car.setYear(Integer.parseInt(yearField.getText().trim()));
      car.setColor(colorField.getText().trim());
      car.setPrice(Double.parseDouble(priceField.getText().trim()));
      car.setRegistrationNumber(regNumberField.getText().trim());

      success = true;
      dispose();
    }
  }

  private void onCancel() {
    success = false;
    dispose();
  }

  private boolean validateInput() {
    try {
      if (brandField.getText().trim().isEmpty()) {
        showError("Brand cannot be empty");
        return false;
      }

      if (modelField.getText().trim().isEmpty()) {
        showError("Model cannot be empty");
        return false;
      }

      int year = Integer.parseInt(yearField.getText().trim());
      if (year < 1900 || year > java.time.Year.now().getValue()) {
        showError("Invalid year. Must be between 1900 and current year");
        return false;
      }

      if (colorField.getText().trim().isEmpty()) {
        showError("Color cannot be empty");
        return false;
      }

      double price = Double.parseDouble(priceField.getText().trim());
      if (price < 0) {
        showError("Price must be non-negative");
        return false;
      }

      String regNumber = regNumberField.getText().trim();
      if (regNumber.isEmpty()) {
        showError("Registration number cannot be empty");
        return false;
      }

      return true;

    } catch (NumberFormatException e) {
      showError("Please enter valid numbers for year and price");
      return false;
    }
  }

  private void showError(String message) {
    JOptionPane.showMessageDialog(this, message, "Input Error",
        JOptionPane.ERROR_MESSAGE);
  }

  public boolean isSuccess() {
    return success;
  }

  public Car getCar() {
    return car;
  }
}
