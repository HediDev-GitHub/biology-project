package com.endlosoft.biolab.ui;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JTable;
import javax.swing.JTextField;
import java.awt.Color;
import java.awt.Font;

public final class UiStyle {

    public static final Color SIDEBAR_BACKGROUND = new Color(0x14, 0x45, 0x3D);
    public static final Color ACCENT = new Color(0x1B, 0x7A, 0x6E);
    public static final Color BACKGROUND = new Color(0xF2, 0xF5, 0xF5);
    public static final Color DANGER = new Color(0xB4, 0x23, 0x18);
    public static final Color LIGHT_TEXT = new Color(0xD9, 0xE8, 0xE4);
    public static final Color DARK_TEXT = new Color(0x1F, 0x2A, 0x2E);

    public static final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 20);
    public static final Font HEADING_FONT = new Font("Segoe UI", Font.BOLD, 15);
    public static final Font BODY_FONT = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font SMALL_FONT = new Font("Segoe UI", Font.PLAIN, 12);

    private UiStyle() {
    }

    public static JButton primaryButton(String text) {
        JButton button = new JButton(text);
        styleButton(button, ACCENT, Color.WHITE);
        return button;
    }

    public static JButton secondaryButton(String text) {
        JButton button = new JButton(text);
        styleButton(button, Color.WHITE, DARK_TEXT);
        return button;
    }

    public static JButton dangerButton(String text) {
        JButton button = new JButton(text);
        styleButton(button, DANGER, Color.WHITE);
        return button;
    }

    public static JTextField textField() {
        JTextField field = new JTextField();
        field.setFont(BODY_FONT);
        return field;
    }

    public static void styleTable(JTable table) {
        table.setFont(BODY_FONT);
        table.setRowHeight(24);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        table.getTableHeader().setBackground(new Color(0xE3, 0xEC, 0xEA));
        table.setSelectionMode(javax.swing.ListSelectionModel.SINGLE_SELECTION);
    }

    private static void styleButton(JButton button, Color background, Color foreground) {
        button.setBackground(background);
        button.setForeground(foreground);
        button.setFont(BODY_FONT);
        button.setFocusPainted(false);
        button.setOpaque(true);
        button.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
    }
}
