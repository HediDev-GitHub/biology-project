package com.endlosoft.biolab.ui;

import com.endlosoft.biolab.service.LabService;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.util.ArrayList;
import java.util.List;

public class MainFrame extends JFrame {

    private static final String PATIENTS_CARD = "patients";
    private static final String TECHNICIANS_CARD = "technicians";
    private static final String MEASUREMENTS_CARD = "measurements";

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout);
    private final MeasurementPanel measurementPanel;
    private final List<JButton> navigationButtons = new ArrayList<>();

    public MainFrame(LabService labService) {
        super("BioLab Manager");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1000, 650));
        setSize(1150, 720);
        setLocationRelativeTo(null);

        PatientPanel patientPanel = new PatientPanel(labService);
        TechnicianPanel technicianPanel = new TechnicianPanel(labService);
        measurementPanel = new MeasurementPanel(labService);

        contentPanel.add(patientPanel, PATIENTS_CARD);
        contentPanel.add(technicianPanel, TECHNICIANS_CARD);
        contentPanel.add(measurementPanel, MEASUREMENTS_CARD);

        add(createSidebar(), BorderLayout.WEST);
        add(contentPanel, BorderLayout.CENTER);

        showPanel(PATIENTS_CARD);
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(UiStyle.SIDEBAR_BACKGROUND);
        sidebar.setBorder(BorderFactory.createEmptyBorder(24, 18, 24, 18));
        sidebar.setPreferredSize(new Dimension(210, 0));

        JLabel titleLabel = new JLabel("BioLab Manager");
        titleLabel.setFont(UiStyle.TITLE_FONT);
        titleLabel.setForeground(Color.WHITE);
        sidebar.add(titleLabel);

        JLabel subtitleLabel = new JLabel("Laboratory Records");
        subtitleLabel.setFont(UiStyle.SMALL_FONT);
        subtitleLabel.setForeground(UiStyle.LIGHT_TEXT);
        sidebar.add(subtitleLabel);
        sidebar.add(Box.createVerticalStrut(28));

        JButton patientsButton = createNavigationButton("Patients", PATIENTS_CARD, false);
        sidebar.add(patientsButton);
        sidebar.add(Box.createVerticalStrut(8));

        JButton techniciansButton = createNavigationButton("Technicians", TECHNICIANS_CARD, false);
        sidebar.add(techniciansButton);
        sidebar.add(Box.createVerticalStrut(8));

        JButton measurementsButton = createNavigationButton("Measurements", MEASUREMENTS_CARD, false);
        sidebar.add(measurementsButton);

        sidebar.add(Box.createVerticalGlue());
        return sidebar;
    }

    private JButton createNavigationButton(String text, String cardName, boolean selected) {
        JButton button = new JButton(text);
        button.setFont(UiStyle.BODY_FONT);
        button.setForeground(Color.WHITE);
        button.setBackground(selected ? UiStyle.ACCENT : UiStyle.SIDEBAR_BACKGROUND);
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        button.setAlignmentX(0.0f);
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        button.putClientProperty("card", cardName);
        button.addActionListener(event -> showPanel(cardName));
        navigationButtons.add(button);
        return button;
    }

    private void showPanel(String cardName) {
        cardLayout.show(contentPanel, cardName);
        for (JButton button : navigationButtons) {
            boolean selected = cardName.equals(button.getClientProperty("card"));
            button.setBackground(selected ? UiStyle.ACCENT : UiStyle.SIDEBAR_BACKGROUND);
        }
        if (MEASUREMENTS_CARD.equals(cardName)) {
            measurementPanel.refreshData();
        }
    }
}
