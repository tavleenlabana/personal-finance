package com.personalfinance.personal.finance.ui;

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.table.DefaultTableCellRenderer;

/**
 * The look of the login screen, shared by every other screen.
 *
 * @author Tavleen
 */
public final class Theme {

    public static final Color PRIMARY = new Color(105, 117, 239);
    public static final Color INDIGO = new Color(53, 52, 92);
    public static final Color LINE = new Color(204, 204, 204);
    public static final Color WHITE = Color.WHITE;

    public static final Font TITLE = new Font("Rockwell Extra Bold", Font.BOLD, 28);
    public static final Font LABEL = new Font("Verdana", Font.PLAIN, 14);
    public static final Font BUTTON = new Font("Tahoma", Font.BOLD, 14);

    private Theme() {
    }

    /** Call once at start-up so message boxes and panels are white too. */
    public static void install() {
        for (String key : new String[]{"Panel.background", "OptionPane.background",
            "CheckBox.background", "TabbedPane.selected"}) {
            UIManager.put(key, WHITE);
        }
        UIManager.put("OptionPane.messageFont", LABEL);
    }

    public static JLabel label(String text) {
        JLabel label = new JLabel(text);
        label.setFont(LABEL);
        label.setForeground(PRIMARY);
        return label;
    }

    public static JLabel title(String text) {
        JLabel title = new JLabel(text, SwingConstants.CENTER);
        title.setFont(TITLE);
        title.setForeground(PRIMARY);
        return title;
    }

    /** Underlined field: grey line, black while focused. */
    public static void underline(JTextField field) {
        setLine(field, LINE);
        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                setLine(field, Color.BLACK);
            }

            @Override
            public void focusLost(FocusEvent e) {
                setLine(field, LINE);
            }
        });
    }

    private static void setLine(JTextField field, Color color) {
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, color),
                BorderFactory.createEmptyBorder(4, 0, 4, 0)));
    }

    /** White button with a coloured outline that darkens on hover, like SignIn. */
    public static JButton button(String text) {
        JButton button = new JButton(text);
        button.setUI(new BasicButtonUI());   // the Windows look ignores custom colours
        button.setFont(BUTTON);
        button.setBackground(WHITE);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        outline(button, PRIMARY);
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                outline(button, INDIGO);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                outline(button, PRIMARY);
            }
        });
        return button;
    }

    private static void outline(JButton button, Color color) {
        button.setForeground(color);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(color),
                BorderFactory.createEmptyBorder(6, 16, 6, 16)));
    }

    public static void table(JTable table) {
        table.setRowHeight(28);
        table.setGridColor(LINE);
        table.setShowVerticalLines(false);
        table.setSelectionBackground(PRIMARY);
        table.setSelectionForeground(WHITE);
        DefaultTableCellRenderer header = new DefaultTableCellRenderer();
        header.setBackground(PRIMARY);
        header.setForeground(WHITE);
        header.setFont(BUTTON.deriveFont(13f));
        header.setHorizontalAlignment(SwingConstants.CENTER);
        table.getTableHeader().setDefaultRenderer(header);
    }
}
