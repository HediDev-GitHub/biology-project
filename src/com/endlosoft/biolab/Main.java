package com.endlosoft.biolab;

import com.endlosoft.biolab.repository.mysql.MySQLMeasurementRepository;
import com.endlosoft.biolab.repository.mysql.MySQLPatientRepository;
import com.endlosoft.biolab.repository.mysql.MySQLTechnicianRepository;
import com.endlosoft.biolab.service.LabService;
import com.endlosoft.biolab.ui.MainFrame;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                LabService labService = new LabService(
                        new MySQLPatientRepository(),
                        new MySQLTechnicianRepository(),
                        new MySQLMeasurementRepository());
                new MainFrame(labService).setVisible(true);
            } catch (RuntimeException e) {
                JOptionPane.showMessageDialog(
                        null,
                        "BioLab Manager could not start: " + e.getMessage(),
                        "Startup Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
