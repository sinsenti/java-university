package carmanagement.gui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.List;
import java.util.Collections;
import java.util.Comparator;

import carmanagement.core.Car;
import carmanagement.core.CarFileManager;

public class SortedDialog extends JDialog {
  private JComboBox<String> sortComboBox;
  private JCheckBox reverseCheckBox;
  private JButton btnSort;
  private JButton btnCancel;

  private boolean confirmed = false;

  public SortedDialog(JFrame parent) {
    super(parent, "Sort Cars", true);
    initializeComponents();
    pack();
    setLocationRelativeTo(parent);
  }

  private void initializeComponents() {
    setLayout(new BorderLayout());
    setPreferredSize(new Dimension(300, 150));

    JPanel mainPanel = new JPanel();
    mainPanel.setLayout(new GridLayout(3, 1, 5, 5));
    mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

    mainPanel.add(new JLabel("Sort by:"));

    sortComboBox = new JComboBox<>(new String[] {
        "Brand", "Model", "Year", "Price", "Registration Number"
    });
    mainPanel.add(sortComboBox);

    reverseCheckBox = new JCheckBox("Reverse order");
    mainPanel.add(reverseCheckBox);

    add(mainPanel, BorderLayout.CENTER);

    JPanel buttonPanel = new JPanel();
    btnSort = new JButton("Sort");
    btnCancel = new JButton("Cancel");
    buttonPanel.add(btnSort);
    buttonPanel.add(btnCancel);

    add(buttonPanel, BorderLayout.SOUTH);

    btnSort.addActionListener(e -> {
      confirmed = true;
      dispose();
    });

    btnCancel.addActionListener(e -> dispose());
  }

  public boolean isConfirmed() {
    return confirmed;
  }

  public String getSortField() {
    return (String) sortComboBox.getSelectedItem();
  }

  public boolean isReverse() {
    return reverseCheckBox.isSelected();
  }
}
