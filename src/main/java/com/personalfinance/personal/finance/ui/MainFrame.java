/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.personalfinance.personal.finance.ui;

/**
 *
 * @author Tavleen
 */
import com.personalfinance.personal.finance.dao.BudgetDAO;
import com.personalfinance.personal.finance.dao.CategoryDAO;
import com.personalfinance.personal.finance.dao.TransactionDAO;
import com.personalfinance.personal.finance.model.Budget;
import com.personalfinance.personal.finance.model.Category;
import com.personalfinance.personal.finance.dao.UserDAO;
import com.personalfinance.personal.finance.model.Transaction;
import com.personalfinance.personal.finance.model.User;
import com.personalfinance.personal.finance.ui.charts.BarChartPanel;
import com.personalfinance.personal.finance.ui.charts.PieChartPanel;
import com.personalfinance.personal.finance.ui.dialogs.AddTransactionDialog;
import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.Month;
import java.time.YearMonth;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 *
 * @author himan
 */
/**
 * Main application window shown after successful loginFrame.
 *
 * Layout: NORTH — top bar (greeting, avatar, logout) CENTER — JTabbedPane Tab
 * 1: Dashboard (summary cards + pie chart) Tab 2: Transactions table Tab 3: Budgets Tab 4: Bar
 * chart (by category)
 */
public class MainFrame extends JFrame {

    private final User user;
    private final TransactionDAO txDAO = new TransactionDAO();

    private final BudgetDAO budgetDAO = new BudgetDAO();

    // rows currently shown, in the same order as the table models
    private List<Transaction> shownTransactions = List.of();
    private List<Budget> shownBudgets = List.of();

    private final JComboBox<String> historyTypeCombo = new JComboBox<>(
            new String[]{"ALL", "EXPENSE", "INCOME"});
    private final JCheckBox allMonthsBox = new JCheckBox("All months");

    private final DefaultTableModel budgetModel = new DefaultTableModel(
            new String[]{"Category", "Budget (₹)", "Spent (₹)", "Remaining (₹)", "Status"}, 0) {
        @Override
        public boolean isCellEditable(int r, int c) {
            return false;
        }
    };
    private final JTable budgetTable = new JTable(budgetModel);

    // month/year filter (shared across tabs)
    private final JComboBox<String> monthCombo;
    private final JComboBox<Integer> yearCombo;

    // Dashboard tab
    private final JLabel incomeLabel = new JLabel("₹0.00");
    private final JLabel expenseLabel = new JLabel("₹0.00");
    private final JLabel balanceLabel = new JLabel("₹0.00");
    private final PieChartPanel pieChart = new PieChartPanel();

    // Transactions tab
    private final DefaultTableModel tableModel;
    private final JTable txTable;

    // Bar chart tab
    private final BarChartPanel barChart = new BarChartPanel();
    private final JComboBox<String> barTypeCombo = new JComboBox<>(
                new String[]{"EXPENSE", "INCOME"});

    // Avatar
    private final JLabel avatarLabel = new JLabel();

    public MainFrame(User user) {
        this.user = user;
        setTitle("Personal Finance Tracker — " + user.getFullName());
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(900, 600));

        // init month/year combos
        String[] months = {"January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December"};
        monthCombo = new JComboBox<>(months);
        monthCombo.setSelectedIndex(LocalDate.now().getMonthValue() - 1);

        yearCombo = new JComboBox<>();
        int currentYear = LocalDate.now().getYear();
        for (int y = currentYear - 5; y <= currentYear + 1; y++) {
            yearCombo.addItem(y);
        }
        yearCombo.setSelectedItem(currentYear);

        // table
        String[] cols = {"#", "Date", "Type", "Category", "Amount (₹)", "Note"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        txTable = new JTable(tableModel);
        txTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        txTable.getColumnModel().getColumn(0).setMaxWidth(40);
        txTable.getColumnModel().getColumn(4).setPreferredWidth(100);

        Theme.table(txTable);
        Theme.table(budgetTable);
        buildUI();
        pack();
        setLocationRelativeTo(null);
        refresh();
    }

    // ------------------------------------------------------------------
    // UI construction
    // ------------------------------------------------------------------
    private void buildUI() {
        add(buildTopBar(), BorderLayout.NORTH);
        add(buildTabs(), BorderLayout.CENTER);
    }

    private JPanel buildTopBar() {
        JPanel bar = new JPanel(new BorderLayout(10, 0));
        bar.setBackground(Theme.PRIMARY);
        bar.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));

        // left: avatar + name
        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        left.setOpaque(false);
        avatarLabel.setPreferredSize(new Dimension(40, 40));
        refreshAvatar();
        left.add(avatarLabel);

        JLabel nameLabel = new JLabel("Hello, " + user.getFullName() + "!");
        nameLabel.setForeground(Color.WHITE);
        nameLabel.setFont(Theme.BUTTON.deriveFont(16f));
        left.add(nameLabel);

        // right: filter + upload avatar + logout
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        right.setOpaque(false);

        JLabel filterLabel = new JLabel("Showing:");
        filterLabel.setForeground(Color.WHITE);
        right.add(filterLabel);
        right.add(monthCombo);
        right.add(yearCombo);

        JButton avatarBtn = Theme.button("Upload Photo");
        avatarBtn.addActionListener(this::uploadAvatar);
        right.add(avatarBtn);

        JButton logoutBtn = Theme.button("Logout");
        logoutBtn.addActionListener(e -> {
            new loginFrame().setVisible(true);
            dispose();
        });
        right.add(logoutBtn);

        bar.add(left, BorderLayout.WEST);
        bar.add(right, BorderLayout.EAST);

        // refresh when filter changes
        monthCombo.addActionListener(e -> refresh());
        yearCombo.addActionListener(e -> refresh());

        return bar;
    }

    private JTabbedPane buildTabs() {
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(Theme.BUTTON.deriveFont(13f));
        tabs.setForeground(Theme.PRIMARY);
        tabs.setBackground(Theme.WHITE);
        tabs.addTab("Dashboard", buildDashboardTab());
        tabs.addTab("Transactions", buildTransactionsTab());
        tabs.addTab("Budgets", buildBudgetsTab());
        tabs.addTab("Bar Chart", buildBarChartTab());
        return tabs;
    }

    // --- Dashboard tab ---
    private JPanel buildDashboardTab() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        // summary cards at top
        panel.add(buildSummaryCards(), BorderLayout.NORTH);

        // pie chart in centre
        pieChart.setBorder(BorderFactory.createTitledBorder(
                "Expenses by Category"));
        panel.add(pieChart, BorderLayout.CENTER);

        return panel;
    }

    private JPanel buildSummaryCards() {
        JPanel cards = new JPanel(new GridLayout(1, 3, 12, 0));

        cards.add(makeCard("Total Income", incomeLabel, new Color(39, 174, 96)));
        cards.add(
                makeCard("Total Expense", expenseLabel, new Color(231, 76, 60)));
        cards.add(makeCard("Balance", balanceLabel, Theme.PRIMARY));

        for (JLabel lbl : new JLabel[]{incomeLabel, expenseLabel, balanceLabel}) {
            lbl.setFont(new Font("SansSerif", Font.BOLD, 22));
            lbl.setForeground(Color.WHITE);
        }
        return cards;
    }

    private JPanel makeCard(String title, JLabel valueLabel, Color bg) {
        JPanel card = new JPanel(new BorderLayout(0, 4));
        card.setBackground(bg);
        card.setBorder(BorderFactory.createEmptyBorder(14, 18, 14, 18));

        JLabel titleLbl = new JLabel(title, SwingConstants.CENTER);
        titleLbl.setForeground(new Color(220, 240, 255));
        titleLbl.setFont(new Font("SansSerif", Font.PLAIN, 13));

        valueLabel.setHorizontalAlignment(SwingConstants.CENTER);
        card.add(titleLbl, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    // --- Transactions tab ---
    private JPanel buildTransactionsTab() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JScrollPane scroll = new JScrollPane(txTable);
        panel.add(scroll, BorderLayout.CENTER);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        JButton addBtn = Theme.button("+ Add Transaction");
        addBtn.addActionListener(this::onAddTransaction);

        JButton deleteBtn = Theme.button("Delete Selected");
        deleteBtn.addActionListener(this::onDeleteTransaction);

        JButton editBtn = Theme.button("Edit Selected");
        editBtn.addActionListener(this::onEditTransaction);

        JButton viewReceiptBtn = Theme.button("View Receipt");
        viewReceiptBtn.addActionListener(this::onViewReceipt);

        btnRow.add(addBtn);
        btnRow.add(editBtn);
        btnRow.add(deleteBtn);
        btnRow.add(viewReceiptBtn);
        panel.add(btnRow, BorderLayout.SOUTH);

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filters.add(new JLabel("Type:"));
        filters.add(historyTypeCombo);
        filters.add(allMonthsBox);
        historyTypeCombo.addActionListener(e -> refresh());
        allMonthsBox.addActionListener(e -> refresh());
        panel.add(filters, BorderLayout.NORTH);

        return panel;
    }

    // --- Budgets tab ---
    private JPanel buildBudgetsTab() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        budgetTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        panel.add(new JScrollPane(budgetTable), BorderLayout.CENTER);

        JButton setBtn = Theme.button("Set Budget");
        setBtn.addActionListener(this::onSetBudget);
        JButton removeBtn = Theme.button("Remove Selected");
        removeBtn.addActionListener(this::onRemoveBudget);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        btnRow.add(setBtn);
        btnRow.add(removeBtn);
        panel.add(btnRow, BorderLayout.SOUTH);
        return panel;
    }

    // --- Bar chart tab ---
    private JPanel buildBarChartTab() {
        JPanel panel = new JPanel(new BorderLayout(8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT));
        controls.add(new JLabel("Show:"));
        controls.add(barTypeCombo);

        panel.add(controls, BorderLayout.NORTH);
        panel.add(barChart, BorderLayout.CENTER);
        barTypeCombo.addActionListener(e -> refresh());
        return panel;
    }

    // ------------------------------------------------------------------
    // Data refresh
    // ------------------------------------------------------------------
    private YearMonth selectedMonth() {
        return YearMonth.of((Integer) yearCombo.getSelectedItem(),
                monthCombo.getSelectedIndex() + 1);
    }

    private void refresh() {
        YearMonth month = selectedMonth();
        try {
            BigDecimal[] totals = txDAO.getMonthTotals(user.getId(), month);
            BigDecimal balance = totals[0].subtract(totals[1]);

            incomeLabel.setText(String.format("₹%.2f", totals[0]));
            expenseLabel.setText(String.format("₹%.2f", totals[1]));
            balanceLabel.setText(String.format("₹%.2f", balance));
            balanceLabel.setForeground(balance.signum() >= 0 ? Color.WHITE : new Color(
                    255, 200, 200));

            pieChart.setData(txDAO.getSummaryByCategory(user.getId(), month, "EXPENSE"));
            barChart.setData(txDAO.getSummaryByCategory(user.getId(), month,
                    (String) barTypeCombo.getSelectedItem()));

            // transactions table
            String type = (String) historyTypeCombo.getSelectedItem();
            shownTransactions = txDAO.find(user.getId(),
                    allMonthsBox.isSelected() ? null : month,
                    "ALL".equals(type) ? null : type);
            tableModel.setRowCount(0);
            int rowNum = 1;
            for (Transaction t : shownTransactions) {
                tableModel.addRow(new Object[]{
                    rowNum++,
                    t.getDate(),
                    t.getType(),
                    t.getCategoryName(),
                    String.format("%.2f", t.getAmount()),
                    t.getNote()
                });
            }

            // budgets table
            shownBudgets = budgetDAO.getByMonth(user.getId(), month);
            budgetModel.setRowCount(0);
            for (Budget b : shownBudgets) {
                budgetModel.addRow(new Object[]{
                    b.categoryName(),
                    String.format("%.2f", b.limit()),
                    String.format("%.2f", b.spent()),
                    String.format("%.2f", b.remaining()),
                    b.status()
                });
            }
        } catch (SQLException e) {
            showError("Error loading data", e);
        }
    }

    // ------------------------------------------------------------------
    // Actions
    // ------------------------------------------------------------------
    private Transaction selectedTransaction() {
        int row = txTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a transaction first.");
            return null;
        }
        return shownTransactions.get(txTable.convertRowIndexToModel(row));
    }

    private void showError(String what, Exception e) {
        JOptionPane.showMessageDialog(this, what + ": " + e.getMessage(),
                "Error", JOptionPane.ERROR_MESSAGE);
    }

    private void onAddTransaction(ActionEvent e) {
        saveFromDialog(new AddTransactionDialog(this, user.getId(), null), false);
    }

    private void onEditTransaction(ActionEvent e) {
        Transaction selected = selectedTransaction();
        if (selected != null) {
            saveFromDialog(new AddTransactionDialog(this, user.getId(), selected), true);
        }
    }

    private void saveFromDialog(AddTransactionDialog dlg, boolean editing) {
        dlg.setVisible(true);
        Transaction t = dlg.getTransaction();
        if (t == null) {
            return;
        }
        try {
            if (editing) {
                txDAO.update(t);
            } else {
                txDAO.insert(t);
            }
            refresh();
            warnIfOverBudget(t);
        } catch (SQLException ex) {
            showError("Could not save", ex);
        }
    }

    private void warnIfOverBudget(Transaction t) throws SQLException {
        for (Budget b : budgetDAO.getByMonth(user.getId(), YearMonth.from(t.getDate()))) {
            if (b.categoryId() == t.getCategoryId() && b.remaining().signum() < 0) {
                JOptionPane.showMessageDialog(this, String.format(
                        "%s is over budget by ₹%.2f", b.categoryName(), b.remaining().negate()),
                        "Budget", JOptionPane.WARNING_MESSAGE);
            }
        }
    }

    private void onDeleteTransaction(ActionEvent e) {
        Transaction selected = selectedTransaction();
        if (selected == null || JOptionPane.showConfirmDialog(this,
                "Delete this transaction?", "Confirm",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            txDAO.delete(selected.getId(), user.getId());
            refresh();
        } catch (SQLException ex) {
            showError("Delete failed", ex);
        }
    }

    private void onViewReceipt(ActionEvent e) {
        Transaction selected = selectedTransaction();
        if (selected == null) {
            return;
        }
        try {
            byte[] bytes = txDAO.getReceipt(selected.getId(), user.getId());
            if (bytes == null || bytes.length == 0) {
                JOptionPane.showMessageDialog(this,
                        "No receipt attached to this transaction.");
                return;
            }
            BufferedImage img = ImageIO.read(new ByteArrayInputStream(bytes));
            if (img == null) {
                JOptionPane.showMessageDialog(this, "Cannot read image.");
                return;
            }

            JLabel imgLabel = new JLabel(new ImageIcon(
                    img.getScaledInstance(400, -1, Image.SCALE_SMOOTH)));
            JOptionPane.showMessageDialog(this, imgLabel, "Receipt",
                    JOptionPane.PLAIN_MESSAGE);
        } catch (SQLException | IOException ex) {
            showError("Could not open receipt", ex);
        }
    }

    private void onSetBudget(ActionEvent e) {
        try {
            JComboBox<Category> category = new JComboBox<>();
            new CategoryDAO().getByType("EXPENSE").forEach(category::addItem);
            JTextField limit = new JTextField(10);
            Theme.underline(limit);
            Object[] form = {Theme.label("Category:"), category, Theme.label("Monthly limit (₹):"), limit};
            if (JOptionPane.showConfirmDialog(this, form, "Set Budget for " + selectedMonth(),
                    JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) {
                return;
            }
            BigDecimal amount = AddTransactionDialog.parseAmount(limit.getText());
            if (amount == null) {
                JOptionPane.showMessageDialog(this, "Enter a positive amount (max 2 decimals).");
                return;
            }
            budgetDAO.save(user.getId(), ((Category) category.getSelectedItem()).getId(),
                    selectedMonth(), amount);
            refresh();
        } catch (SQLException ex) {
            showError("Could not save budget", ex);
        }
    }

    private void onRemoveBudget(ActionEvent e) {
        int row = budgetTable.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Select a budget first.");
            return;
        }
        try {
            budgetDAO.delete(user.getId(), shownBudgets.get(row).categoryId(), selectedMonth());
            refresh();
        } catch (SQLException ex) {
            showError("Could not remove budget", ex);
        }
    }

    private void uploadAvatar(ActionEvent e) {
        JFileChooser fc = new JFileChooser();
        fc.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
                "Images", "jpg", "jpeg", "png"));
        if (fc.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }
        File file = fc.getSelectedFile();
        try {
            byte[] bytes = Files.readAllBytes(file.toPath());
            BufferedImage img = ImageIO.read(new ByteArrayInputStream(bytes));
            if (img == null || bytes.length > 2_000_000) {
                JOptionPane.showMessageDialog(this, "Choose a JPG or PNG image under 2 MB.");
                return;
            }
            new UserDAO().updateAvatar(user.getId(), bytes);
            // update avatar display
            if (img != null) {
                Image scaled = img.getScaledInstance(40, 40, Image.SCALE_SMOOTH);
                avatarLabel.setText(null);
                avatarLabel.setIcon(new ImageIcon(scaled));
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Could not upload photo: " + ex.
                    getMessage());
        }
    }

    private void refreshAvatar() {
        byte[] bytes = user.getAvatar();
        if (bytes != null && bytes.length > 0) {
            try {
                BufferedImage img = ImageIO.
                        read(new ByteArrayInputStream(bytes));
                if (img != null) {
                    avatarLabel.setIcon(new ImageIcon(img.getScaledInstance(40,
                            40, Image.SCALE_SMOOTH)));
                    return;
                }
            } catch (IOException ignored) {
            }
        }
        // default placeholder
        avatarLabel.setIcon(null);
        avatarLabel.setText("👤");
        avatarLabel.setForeground(Color.WHITE);
        avatarLabel.setFont(new Font("SansSerif", Font.PLAIN, 24));
    }
}

