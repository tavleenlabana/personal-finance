/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.personalfinance.personal.finance.ui.dialogs;

/**
 *
 * @author Tavleen
 */

import com.personalfinance.personal.finance.dao.CategoryDAO;
import com.personalfinance.personal.finance.model.Category;
import com.personalfinance.personal.finance.model.Transaction;
import com.personalfinance.personal.finance.ui.Theme;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

/**
 * Modal dialog to add a new transaction. Returns the built Transaction via
 * getTransaction() after OK.
 */
public class AddTransactionDialog extends JDialog {

    private final JComboBox<String> typeCombo = new JComboBox<>(
                new String[]{"EXPENSE", "INCOME"});
    private final JComboBox<Category> categoryCombo = new JComboBox<>();
    private final JTextField amountField = new JTextField(12);
    private final JTextField dateField = new JTextField(12);   // yyyy-MM-dd
    private final JTextField noteField = new JTextField(20);
    private final JLabel receiptLabel = new JLabel("No file chosen");
    private final JButton receiptBtn = Theme.button("Attach Receipt");
    private final JLabel statusLabel = new JLabel(" ");

    private final int userId;
    private final Transaction editing;   // null when adding
    private byte[] receiptBytes = null;
    private Transaction result = null;

    private final CategoryDAO categoryDAO = new CategoryDAO();

    public AddTransactionDialog(Frame owner, int userId, Transaction editing) {
        super(owner, editing == null ? "Add Transaction" : "Edit Transaction", true);
        this.userId = userId;
        this.editing = editing;
        buildUI();
        loadCategories("EXPENSE");
        if (editing != null) {
            fill(editing);
        }
        pack();
        setLocationRelativeTo(owner);
    }

    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBorder(BorderFactory.createEmptyBorder(20, 30, 15, 30));

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(5, 5, 5, 5);
        c.anchor = GridBagConstraints.WEST;
        c.fill = GridBagConstraints.HORIZONTAL;

        int row = 0;
        addRow(form, c, row++, "Type:", typeCombo);
        addRow(form, c, row++, "Category:", categoryCombo);
        addRow(form, c, row++, "Amount (₹):", amountField);

        dateField.setText(LocalDate.now().toString());
        addRow(form, c, row++, "Date (yyyy-MM-dd):", dateField);
        addRow(form, c, row++, "Note:", noteField);

        // receipt row
        c.gridx = 0;
        c.gridy = row;
        form.add(Theme.label("Receipt:"), c);
        JPanel receiptRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        receiptRow.add(receiptBtn);
        receiptRow.add(receiptLabel);
        c.gridx = 1;
        form.add(receiptRow, c);

        root.add(form, BorderLayout.CENTER);
        root.add(Theme.title(editing == null ? "NEW ENTRY" : "EDIT ENTRY"), BorderLayout.NORTH);
        for (JTextField field : new JTextField[]{amountField, dateField, noteField}) {
            Theme.underline(field);
        }
        typeCombo.setBackground(Theme.WHITE);
        categoryCombo.setBackground(Theme.WHITE);

        // buttons
        JButton ok = Theme.button("Save");
        JButton cancel = Theme.button("Cancel");

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        btnRow.add(ok);
        btnRow.add(cancel);

        JPanel south = new JPanel(new BorderLayout(0, 4));
        statusLabel.setForeground(Color.RED);
        statusLabel.setHorizontalAlignment(SwingConstants.CENTER);
        south.add(btnRow, BorderLayout.NORTH);
        south.add(statusLabel, BorderLayout.SOUTH);
        root.add(south, BorderLayout.SOUTH);

        add(root);
        setResizable(false);

        // reload categories when type changes
        typeCombo.addActionListener(e
                -> loadCategories((String) typeCombo.getSelectedItem()));

        receiptBtn.addActionListener(this::chooseReceipt);
        ok.addActionListener(this::onSave);
        cancel.addActionListener(e -> dispose());
    }

    private void fill(Transaction t) {
        typeCombo.setSelectedItem(t.getType());   // reloads the categories
        for (int i = 0; i < categoryCombo.getItemCount(); i++) {
            if (categoryCombo.getItemAt(i).getId() == t.getCategoryId()) {
                categoryCombo.setSelectedIndex(i);
            }
        }
        amountField.setText(t.getAmount().toPlainString());
        dateField.setText(t.getDate().toString());
        noteField.setText(t.getNote());
        receiptLabel.setText("Keep existing");
    }

    /** Returns null unless the text is a positive amount that fits DECIMAL(12,2). */
    public static BigDecimal parseAmount(String text) {
        try {
            BigDecimal value = new BigDecimal(text.trim());
            boolean fits = value.signum() > 0 && value.stripTrailingZeros().scale() <= 2
                    && value.compareTo(new BigDecimal("9999999999.99")) <= 0;
            return fits ? value : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private void addRow(JPanel p, GridBagConstraints c, int row, String label,
            JComponent field) {
        c.gridx = 0;
        c.gridy = row;
        p.add(Theme.label(label), c);
        c.gridx = 1;
        p.add(field, c);
    }

    private void loadCategories(String type) {
        categoryCombo.removeAllItems();
        try {
            List<Category> cats = categoryDAO.getByType(type);
            for (Category cat : cats) {
                categoryCombo.addItem(cat);
            }
        } catch (SQLException e) {
            statusLabel.setText("Could not load categories: " + e.getMessage());
        }
    }

    private void chooseReceipt(ActionEvent e) {
        JFileChooser fc = new JFileChooser();
        fc.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
                "Images", "jpg", "jpeg", "png", "gif"));
        if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File file = fc.getSelectedFile();
            try {
                if (Files.size(file.toPath()) > 5_000_000
                        || javax.imageio.ImageIO.read(file) == null) {
                    statusLabel.setText("Choose an image under 5 MB.");
                    return;
                }
                receiptBytes = Files.readAllBytes(file.toPath());
                receiptLabel.setText(file.getName());
            } catch (IOException ex) {
                statusLabel.setText("Could not read file.");
            }
        }
    }

    private void onSave(ActionEvent e) {
        String amountText = amountField.getText().trim();
        String dateText = dateField.getText().trim();
        String note = noteField.getText().trim();
        Category category = (Category) categoryCombo.getSelectedItem();

        if (amountText.isEmpty() || category == null) {
            statusLabel.setText("Amount and category are required.");
            return;
        }

        BigDecimal amount = parseAmount(amountText);
        if (amount == null) {
            statusLabel.setText("Enter a positive amount (max 2 decimals).");
            return;
        }
        if (note.length() > 255) {
            statusLabel.setText("Note is limited to 255 characters.");
            return;
        }

        LocalDate date;
        try {
            date = LocalDate.parse(dateText);
        } catch (DateTimeParseException ex) {
            statusLabel.setText("Date must be yyyy-MM-dd.");
            return;
        }

        result = new Transaction.Builder(userId, category.getId(), amount, date)
                .id(editing == null ? 0 : editing.getId())
                .categoryName(category.getName())
                .type(category.getType())
                .note(note)
                .receipt(receiptBytes)
                .build();

        dispose();
    }

    /**
     * Returns the built Transaction, or null if the dialog was cancelled.
     */
    public Transaction getTransaction() {
        return result;
    }
}
