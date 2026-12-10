package com.endlosoft.biolab.ui;

import com.endlosoft.biolab.model.Technician;
import com.endlosoft.biolab.service.LabService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

public class TechnicianPanel extends JPanel {

    private final LabService labService;
    private final JTextField firstNameField = UiStyle.textField();
    private final JTextField lastNameField = UiStyle.textField();
    private final JTextField phoneField = UiStyle.textField();
    private final JTextField specializationField = UiStyle.textField();
    private final JTextField searchField = UiStyle.textField();
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"ID", "First Name", "Last Name", "Phone", "Specialization"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable technicianTable = new JTable(tableModel);
    private List<Technician> allTechnicians = new ArrayList<>();
    private List<Technician> displayedTechnicians = new ArrayList<>();

    public TechnicianPanel(LabService labService) {
        this.labService = labService;
        setLayout(new BorderLayout(12, 12));
        setBackground(UiStyle.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        add(createFormPanel(), BorderLayout.NORTH);

        UiStyle.styleTable(technicianTable);
        technicianTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                if (event.getClickCount() == 2) {
                    viewSelectedTechnician();
                }
            }
        });
        add(new JScrollPane(technicianTable), BorderLayout.CENTER);

        refreshData();
    }

    public void refreshData() {
        try {
            allTechnicians = labService.getTechnicians();
            searchTechnicians();
        } catch (RuntimeException e) {
            showError("Could not load technicians: " + e.getMessage());
        }
    }

    private void searchTechnicians() {
        String query = searchField.getText().trim().toLowerCase();
        if (query.isEmpty()) {
            showTechnicians(allTechnicians);
            return;
        }
        List<Technician> results = new ArrayList<>();
        for (Technician technician : allTechnicians) {
            if (technician.getFullName().toLowerCase().contains(query)
                    || technician.getSpecialization().toLowerCase().contains(query)) {
                results.add(technician);
            }
        }
        showTechnicians(results);
    }

    private void showTechnicians(List<Technician> techniciansToShow) {
        displayedTechnicians = new ArrayList<>(techniciansToShow);
        tableModel.setRowCount(0);
        for (Technician technician : displayedTechnicians) {
            tableModel.addRow(new Object[]{
                    technician.getId(),
                    technician.getFirstName(),
                    technician.getLastName(),
                    technician.getPhone(),
                    technician.getSpecialization()
            });
        }
    }

    private JPanel createFormPanel() {
        JPanel formPanel = new JPanel(new BorderLayout(12, 12));
        formPanel.setBackground(UiStyle.BACKGROUND);
        TitledBorder border = BorderFactory.createTitledBorder("Add Technician");
        border.setTitleFont(UiStyle.HEADING_FONT);
        formPanel.setBorder(border);

        JPanel fieldsPanel = new JPanel(new GridLayout(0, 2, 8, 8));
        fieldsPanel.setBackground(UiStyle.BACKGROUND);
        addField(fieldsPanel, "First Name", firstNameField);
        addField(fieldsPanel, "Last Name", lastNameField);
        addField(fieldsPanel, "Phone", phoneField);
        addField(fieldsPanel, "Specialization", specializationField);
        formPanel.add(fieldsPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        buttonPanel.setBackground(UiStyle.BACKGROUND);

        JButton addButton = UiStyle.primaryButton("Add Technician");
        addButton.addActionListener(event -> addTechnician());
        buttonPanel.add(addButton);

        JButton viewButton = UiStyle.secondaryButton("View Details");
        viewButton.addActionListener(event -> viewSelectedTechnician());
        buttonPanel.add(viewButton);

        JButton deleteButton = UiStyle.dangerButton("Delete Selected");
        deleteButton.addActionListener(event -> deleteSelectedTechnician());
        buttonPanel.add(deleteButton);

        JButton refreshButton = UiStyle.secondaryButton("Refresh");
        refreshButton.addActionListener(event -> refreshData());
        buttonPanel.add(refreshButton);

        searchField.setColumns(16);
        searchField.setToolTipText("Search by technician name or specialization");
        buttonPanel.add(new JLabel("Search:"));
        buttonPanel.add(searchField);

        JButton searchButton = UiStyle.secondaryButton("Search");
        searchButton.addActionListener(event -> searchTechnicians());
        buttonPanel.add(searchButton);
        searchField.addActionListener(event -> searchTechnicians());

        JButton clearSearchButton = UiStyle.secondaryButton("Clear");
        clearSearchButton.addActionListener(event -> {
            searchField.setText("");
            showTechnicians(allTechnicians);
        });
        buttonPanel.add(clearSearchButton);

        formPanel.add(buttonPanel, BorderLayout.SOUTH);
        return formPanel;
    }

    private void addField(JPanel panel, String label, JTextField field) {
        JLabel fieldLabel = new JLabel(label);
        fieldLabel.setFont(UiStyle.BODY_FONT);
        panel.add(fieldLabel);
        panel.add(field);
    }

    private void addTechnician() {
        try {
            Technician technician = new Technician(
                    firstNameField.getText().trim(),
                    lastNameField.getText().trim(),
                    phoneField.getText().trim(),
                    specializationField.getText().trim());
            labService.registerTechnician(technician);
            clearFields();
            refreshData();
            showSuccess("Technician registered successfully.");
        } catch (IllegalArgumentException e) {
            showError(e.getMessage());
        } catch (RuntimeException e) {
            showError("Could not save technician: " + e.getMessage());
        }
    }

    private void viewSelectedTechnician() {
        Technician technician = getSelectedTechnician();
        if (technician == null) {
            showError("Please select a technician first.");
            return;
        }
        String details = "Name: " + technician.getFullName()
                + "\nID: " + technician.getId()
                + "\nPhone: " + technician.getPhone()
                + "\nSpecialization: " + technician.getSpecialization();
        JOptionPane.showMessageDialog(this, details, "Technician Details", JOptionPane.INFORMATION_MESSAGE);
    }

    private void deleteSelectedTechnician() {
        Technician technician = getSelectedTechnician();
        if (technician == null) {
            showError("Please select a technician first.");
            return;
        }
        int confirmation = JOptionPane.showConfirmDialog(
                this,
                "Delete technician " + technician.getFullName() + "?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION);
        if (confirmation != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            labService.deleteTechnician(technician.getId());
            refreshData();
            showSuccess("Technician deleted successfully.");
        } catch (RuntimeException e) {
            showError("Could not delete technician: " + e.getMessage());
        }
    }

    private Technician getSelectedTechnician() {
        int selectedRow = technicianTable.getSelectedRow();
        if (selectedRow < 0 || selectedRow >= displayedTechnicians.size()) {
            return null;
        }
        return displayedTechnicians.get(selectedRow);
    }

    private void clearFields() {
        firstNameField.setText("");
        lastNameField.setText("");
        phoneField.setText("");
        specializationField.setText("");
    }

    private void showSuccess(String message) {
        JOptionPane.showMessageDialog(this, message, "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
