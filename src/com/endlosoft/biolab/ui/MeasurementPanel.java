package com.endlosoft.biolab.ui;

import com.endlosoft.biolab.model.Measurement;
import com.endlosoft.biolab.model.MeasurementType;
import com.endlosoft.biolab.model.Patient;
import com.endlosoft.biolab.model.Technician;
import com.endlosoft.biolab.service.LabService;

import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MeasurementPanel extends JPanel {

    private static final DateTimeFormatter DATE_TIME_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final LabService labService;
    private final JComboBox<Patient> patientComboBox = new JComboBox<>();
    private final JComboBox<Technician> technicianComboBox = new JComboBox<>();
    private final JComboBox<MeasurementType> typeComboBox = new JComboBox<>(MeasurementType.values());
    private final JTextField valueField = UiStyle.textField();
    private final JTextField unitField = UiStyle.textField();
    private final JTextField notesField = UiStyle.textField();
    private final JComboBox<String> typeFilterComboBox = new JComboBox<>(new String[]{"All Types"});
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new Object[]{"ID", "Date", "Type", "Value", "Unit", "Result", "Technician", "Notes"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JTable measurementTable = new JTable(tableModel);
    private List<Measurement> allMeasurements = new ArrayList<>();
    private List<Measurement> displayedMeasurements = new ArrayList<>();
    private final Map<Integer, String> technicianNamesById = new HashMap<>();

    public MeasurementPanel(LabService labService) {
        this.labService = labService;
        setLayout(new BorderLayout(12, 12));
        setBackground(UiStyle.BACKGROUND);
        setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        patientComboBox.setRenderer(new PersonComboRenderer());
        technicianComboBox.setRenderer(new PersonComboRenderer());
        patientComboBox.addActionListener(event -> loadHistory());
        for (MeasurementType type : MeasurementType.values()) {
            typeFilterComboBox.addItem(type.name());
        }
        typeFilterComboBox.addActionListener(event -> applyTypeFilter());

        add(createFormPanel(), BorderLayout.NORTH);

        UiStyle.styleTable(measurementTable);
        add(createHistoryPanel(), BorderLayout.CENTER);

        refreshData();
    }

    public void refreshData() {
        try {
            List<Patient> patients = labService.getPatients();
            List<Technician> technicians = labService.getTechnicians();

            patientComboBox.removeAllItems();
            for (Patient patient : patients) {
                patientComboBox.addItem(patient);
            }

            technicianComboBox.removeAllItems();
            technicianNamesById.clear();
            for (Technician technician : technicians) {
                technicianComboBox.addItem(technician);
                technicianNamesById.put(technician.getId(), technician.getFullName());
            }

            loadHistory();
        } catch (RuntimeException e) {
            showError("Could not load patients and technicians: " + e.getMessage());
        }
    }

    private JPanel createFormPanel() {
        JPanel formPanel = new JPanel(new BorderLayout(12, 12));
        formPanel.setBackground(UiStyle.BACKGROUND);
        TitledBorder border = BorderFactory.createTitledBorder("Record Measurement");
        border.setTitleFont(UiStyle.HEADING_FONT);
        formPanel.setBorder(border);

        JPanel fieldsPanel = new JPanel(new GridLayout(0, 2, 8, 8));
        fieldsPanel.setBackground(UiStyle.BACKGROUND);
        addField(fieldsPanel, "Patient", patientComboBox);
        addField(fieldsPanel, "Technician", technicianComboBox);
        addField(fieldsPanel, "Type", typeComboBox);
        addField(fieldsPanel, "Value", valueField);
        addField(fieldsPanel, "Unit (e.g. mmol/L)", unitField);
        addField(fieldsPanel, "Notes", notesField);
        formPanel.add(fieldsPanel, BorderLayout.CENTER);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        buttonPanel.setBackground(UiStyle.BACKGROUND);

        JButton saveButton = UiStyle.primaryButton("Save Measurement");
        saveButton.addActionListener(event -> saveMeasurement());
        buttonPanel.add(saveButton);

        JButton deleteButton = UiStyle.dangerButton("Delete Selected");
        deleteButton.addActionListener(event -> deleteSelectedMeasurement());
        buttonPanel.add(deleteButton);

        JButton refreshButton = UiStyle.secondaryButton("Refresh");
        refreshButton.addActionListener(event -> refreshData());
        buttonPanel.add(refreshButton);

        formPanel.add(buttonPanel, BorderLayout.SOUTH);
        return formPanel;
    }

    private void addField(JPanel panel, String label, Component field) {
        JLabel fieldLabel = new JLabel(label);
        fieldLabel.setFont(UiStyle.BODY_FONT);
        panel.add(fieldLabel);
        panel.add(field);
    }

    private void saveMeasurement() {
        Patient patient = (Patient) patientComboBox.getSelectedItem();
        Technician technician = (Technician) technicianComboBox.getSelectedItem();
        if (patient == null || technician == null) {
            showError("Please register at least one patient and one technician first.");
            return;
        }

        double value;
        try {
            value = Double.parseDouble(valueField.getText().trim());
        } catch (NumberFormatException e) {
            showError("Measurement value must be a number.");
            return;
        }

        try {
            Measurement measurement = new Measurement(
                    patient.getId(),
                    technician.getId(),
                    (MeasurementType) typeComboBox.getSelectedItem(),
                    value,
                    unitField.getText().trim(),
                    null,
                    notesField.getText().trim());
            labService.addMeasurement(measurement);
            valueField.setText("");
            unitField.setText("");
            notesField.setText("");
            loadHistory();
            showSuccess("Measurement saved successfully.");
        } catch (IllegalArgumentException e) {
            showError(e.getMessage());
        } catch (RuntimeException e) {
            showError("Could not save measurement: " + e.getMessage());
        }
    }

    private void deleteSelectedMeasurement() {
        int selectedRow = measurementTable.getSelectedRow();
        if (selectedRow < 0 || selectedRow >= displayedMeasurements.size()) {
            showError("Please select a measurement first.");
            return;
        }
        Measurement measurement = displayedMeasurements.get(selectedRow);
        int confirmation = JOptionPane.showConfirmDialog(
                this,
                "Delete measurement " + measurement.getFormattedResult() + "?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION);
        if (confirmation != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            labService.deleteMeasurement(measurement.getId());
            loadHistory();
            showSuccess("Measurement deleted successfully.");
        } catch (RuntimeException e) {
            showError("Could not delete measurement: " + e.getMessage());
        }
    }

    private JPanel createHistoryPanel() {
        JPanel historyPanel = new JPanel(new BorderLayout(8, 8));
        historyPanel.setBackground(UiStyle.BACKGROUND);

        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        filterPanel.setBackground(UiStyle.BACKGROUND);
        JLabel headingLabel = new JLabel("Measurement History");
        headingLabel.setFont(UiStyle.HEADING_FONT);
        filterPanel.add(headingLabel);
        filterPanel.add(new JLabel("Filter by type:"));
        filterPanel.add(typeFilterComboBox);
        historyPanel.add(filterPanel, BorderLayout.NORTH);

        historyPanel.add(new JScrollPane(measurementTable), BorderLayout.CENTER);
        return historyPanel;
    }

    private void loadHistory() {
        Patient patient = (Patient) patientComboBox.getSelectedItem();
        allMeasurements = new ArrayList<>();
        displayedMeasurements = new ArrayList<>();
        tableModel.setRowCount(0);
        if (patient == null) {
            return;
        }
        try {
            allMeasurements = labService.getPatientMeasurements(patient.getId());
            applyTypeFilter();
        } catch (RuntimeException e) {
            showError("Could not load measurement history: " + e.getMessage());
        }
    }

    private void applyTypeFilter() {
        displayedMeasurements = filterBySelectedType(allMeasurements);
        fillHistoryTable();
    }

    private List<Measurement> filterBySelectedType(List<Measurement> measurements) {
        String selectedType = (String) typeFilterComboBox.getSelectedItem();
        if (selectedType == null || "All Types".equals(selectedType)) {
            return new ArrayList<>(measurements);
        }
        List<Measurement> filtered = new ArrayList<>();
        for (Measurement measurement : measurements) {
            if (measurement.getType() != null && measurement.getType().name().equals(selectedType)) {
                filtered.add(measurement);
            }
        }
        return filtered;
    }

    private void fillHistoryTable() {
        tableModel.setRowCount(0);
        for (Measurement measurement : displayedMeasurements) {
            tableModel.addRow(new Object[]{
                    measurement.getId(),
                    measurement.getDate() == null ? "" : measurement.getDate().format(DATE_TIME_FORMATTER),
                    measurement.getType(),
                    measurement.getValue(),
                    measurement.getUnit(),
                    measurement.getFormattedResult(),
                    technicianNamesById.getOrDefault(measurement.getTechnicianId(),
                            "Technician #" + measurement.getTechnicianId()),
                    measurement.getNotes()
            });
        }
    }

    private void showSuccess(String message) {
        JOptionPane.showMessageDialog(this, message, "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private static class PersonComboRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                      boolean isSelected, boolean cellHasFocus) {
            Component component = super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            if (value instanceof Patient patient) {
                setText(patient.getFullName() + " (#" + patient.getId() + ")");
            } else if (value instanceof Technician technician) {
                setText(technician.getFullName() + " (#" + technician.getId() + ")");
            }
            return component;
        }
    }
}
