package com.endlosoft.biolab.ui;

import com.endlosoft.biolab.model.Patient;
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
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

public class PatientPanel extends JPanel {

    private final LabService labService;
    private final JTextField firstNameField = UiStyle.textField();
    private final JTextField lastNameField = UiStyle.textField();
    private final JTextField phoneField = UiStyle.textField();
    private final JTextField dateOfBirthField = UiStyle.textField();
    private final JTextField genderField = UiStyle.textField();
    private final JTextField addressField = UiStyle.textField();
    private final JTextField searchField = UiStyle.textField();
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"ID", "First Name", "Last Name", "Phone", "Date of Birth", "Gender", "Address", "Age"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable patientTable = new JTable(tableModel);
    private List<Patient> allPatients = new ArrayList<>();
    private List<Patient> displayedPatients = new ArrayList<>();

    public PatientPanel(LabService labService) {
        this.labService = labService;
        setLayout(new BorderLayout(12, 12));
        setBackground(UiStyle.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        add(createFormPanel(), BorderLayout.NORTH);

        UiStyle.styleTable(patientTable);
        patientTable.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent event) {
                if (event.getClickCount() == 2) {
                    viewSelectedPatient();
                }
            }
        });
        add(new JScrollPane(patientTable), BorderLayout.CENTER);

        refreshData();
    }

    public void refreshData() {
        try {
            allPatients = labService.getPatients();
            showPatients(allPatients);
        } catch (RuntimeException e) {
            showError("Could not load patients: " + e.getMessage());
        }
    }

    private JPanel createFormPanel() {
        JPanel formPanel = new JPanel(new BorderLayout(12, 12));
        formPanel.setBackground(UiStyle.BACKGROUND);
        TitledBorder border = BorderFactory.createTitledBorder("Add Patient");
        border.setTitleFont(UiStyle.HEADING_FONT);
        formPanel.setBorder(border);

        JPanel fieldsPanel = new JPanel(new GridLayout(0, 2, 8, 8));
        fieldsPanel.setBackground(UiStyle.BACKGROUND);
        dateOfBirthField.setToolTipText("Format: YYYY-MM-DD");
        addField(fieldsPanel, "First Name", firstNameField);
        addField(fieldsPanel, "Last Name", lastNameField);
        addField(fieldsPanel, "Phone", phoneField);
        addField(fieldsPanel, "Date of Birth (YYYY-MM-DD)", dateOfBirthField);
        addField(fieldsPanel, "Gender", genderField);
        addField(fieldsPanel, "Address", addressField);
        formPanel.add(fieldsPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        buttonPanel.setBackground(UiStyle.BACKGROUND);

        JButton addButton = UiStyle.primaryButton("Add Patient");
        addButton.addActionListener(event -> addPatient());
        buttonPanel.add(addButton);

        JButton viewButton = UiStyle.secondaryButton("View Details");
        viewButton.addActionListener(event -> viewSelectedPatient());
        buttonPanel.add(viewButton);

        JButton deleteButton = UiStyle.dangerButton("Delete Selected");
        deleteButton.addActionListener(event -> deleteSelectedPatient());
        buttonPanel.add(deleteButton);

        JButton refreshButton = UiStyle.secondaryButton("Refresh");
        refreshButton.addActionListener(event -> refreshData());
        buttonPanel.add(refreshButton);

        searchField.setColumns(16);
        searchField.setToolTipText("Search by patient name or phone");
        buttonPanel.add(new JLabel("Search:"));
        buttonPanel.add(searchField);

        JButton searchButton = UiStyle.secondaryButton("Search");
        searchButton.addActionListener(event -> searchPatients());
        buttonPanel.add(searchButton);
        searchField.addActionListener(event -> searchPatients());

        JButton clearSearchButton = UiStyle.secondaryButton("Clear");
        clearSearchButton.addActionListener(event -> {
            searchField.setText("");
            showPatients(allPatients);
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

    private void addPatient() {
        try {
            LocalDate dateOfBirth = parseDateOfBirth();
            Patient patient = new Patient(
                    firstNameField.getText().trim(),
                    lastNameField.getText().trim(),
                    phoneField.getText().trim(),
                    dateOfBirth,
                    genderField.getText().trim(),
                    addressField.getText().trim());
            labService.registerPatient(patient);
            clearFields();
            searchField.setText("");
            refreshData();
            showSuccess("Patient registered successfully.");
        } catch (IllegalArgumentException e) {
            showError(e.getMessage());
        } catch (RuntimeException e) {
            showError("Could not save patient: " + e.getMessage());
        }
    }

    private LocalDate parseDateOfBirth() {
        try {
            return LocalDate.parse(dateOfBirthField.getText().trim());
        } catch (DateTimeParseException | NullPointerException e) {
            throw new IllegalArgumentException("Date of birth must use the YYYY-MM-DD format.");
        }
    }

    private void viewSelectedPatient() {
        Patient patient = getSelectedPatient();
        if (patient == null) {
            showError("Please select a patient first.");
            return;
        }
        String details = "Name: " + patient.getFullName()
                + "\nID: " + patient.getId()
                + "\nPhone: " + patient.getPhone()
                + "\nDate of Birth: " + patient.getDateOfBirth()
                + "\nAge: " + patient.getAge()
                + "\nGender: " + patient.getGender()
                + "\nAddress: " + patient.getAddress();
        JOptionPane.showMessageDialog(this, details, "Patient Details", JOptionPane.INFORMATION_MESSAGE);
    }

    private void deleteSelectedPatient() {
        Patient patient = getSelectedPatient();
        if (patient == null) {
            showError("Please select a patient first.");
            return;
        }
        int confirmation = JOptionPane.showConfirmDialog(
                this,
                "Delete patient " + patient.getFullName() + "? Their measurements will also be deleted.",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION);
        if (confirmation != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            labService.deletePatient(patient.getId());
            refreshData();
            showSuccess("Patient deleted successfully.");
        } catch (RuntimeException e) {
            showError("Could not delete patient: " + e.getMessage());
        }
    }

    private void searchPatients() {
        String query = searchField.getText().trim().toLowerCase();
        if (query.isEmpty()) {
            showPatients(allPatients);
            return;
        }
        List<Patient> results = new ArrayList<>();
        for (Patient patient : allPatients) {
            if (patient.getFullName().toLowerCase().contains(query)
                    || patient.getPhone().toLowerCase().contains(query)) {
                results.add(patient);
            }
        }
        showPatients(results);
    }

    private void showPatients(List<Patient> patients) {
        displayedPatients = new ArrayList<>(patients);
        tableModel.setRowCount(0);
        for (Patient patient : displayedPatients) {
            tableModel.addRow(new Object[]{
                    patient.getId(),
                    patient.getFirstName(),
                    patient.getLastName(),
                    patient.getPhone(),
                    patient.getDateOfBirth(),
                    patient.getGender(),
                    patient.getAddress(),
                    patient.getAge()
            });
        }
    }

    private Patient getSelectedPatient() {
        int selectedRow = patientTable.getSelectedRow();
        if (selectedRow < 0 || selectedRow >= displayedPatients.size()) {
            return null;
        }
        return displayedPatients.get(selectedRow);
    }

    private void clearFields() {
        firstNameField.setText("");
        lastNameField.setText("");
        phoneField.setText("");
        dateOfBirthField.setText("");
        genderField.setText("");
        addressField.setText("");
    }

    private void showSuccess(String message) {
        JOptionPane.showMessageDialog(this, message, "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
}
