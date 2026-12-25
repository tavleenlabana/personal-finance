package com.personalfinance.personal.finance.ui.dialogs;

import com.personalfinance.personal.finance.dao.UserDAO;
import com.personalfinance.personal.finance.ui.Theme;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;
import java.util.Arrays;
import javax.swing.*;

/**
 *
 * @author Tavleen
 */
public class RegisterDialog extends JDialog {

    private final JTextField fullNameField = new JTextField(18);
    private final JTextField usernameField = new JTextField(18);
    private final JPasswordField passwordField = new JPasswordField(18);
    private final JPasswordField confirmField = new JPasswordField(18);

    public RegisterDialog(Frame owner) {
        super(owner, "Create Account", true);
        setUndecorated(true);

        JLabel illustration = new JLabel(new ImageIcon(getClass().getResource(
                "/com/personalfinance/personal/finance/resources/loginillustration.jpg")));
        illustration.setPreferredSize(new Dimension(295, 0));

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 30));
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;

        c.insets = new Insets(0, 0, 18, 0);
        form.add(Theme.title("REGISTER"), c);
        addField(form, c, "Full name", fullNameField);
        addField(form, c, "Username", usernameField);
        addField(form, c, "Password", passwordField);
        addField(form, c, "Confirm password", confirmField);

        JButton register = Theme.button("Sign Up");
        register.addActionListener(e -> onRegister());
        c.insets = new Insets(14, 60, 10, 60);
        form.add(register, c);

        JLabel back = Theme.label("Already registered? Sign in");
        back.setFont(Theme.LABEL.deriveFont(12f));
        back.setHorizontalAlignment(SwingConstants.CENTER);
        closeOnClick(back);
        c.insets = new Insets(0, 0, 0, 0);
        form.add(back, c);

        JLabel close = new JLabel("x", SwingConstants.CENTER);
        close.setOpaque(true);
        close.setBackground(new Color(204, 0, 51));
        close.setForeground(Theme.WHITE);
        close.setFont(new Font("Verdana", Font.BOLD, 18));
        close.setPreferredSize(new Dimension(28, 27));
        closeOnClick(close);

        JPanel titleBar = new JPanel(new BorderLayout());
        titleBar.setBackground(new Color(240, 240, 240));
        titleBar.add(new JLabel("Personal Finance"), BorderLayout.WEST);
        titleBar.add(close, BorderLayout.EAST);

        JPanel root = new JPanel(new BorderLayout());
        root.setPreferredSize(new Dimension(600, 500));
        root.add(titleBar, BorderLayout.NORTH);
        root.add(illustration, BorderLayout.WEST);
        root.add(form, BorderLayout.CENTER);

        add(root);
        getRootPane().setDefaultButton(register);
        pack();
        setLocationRelativeTo(owner);
    }

    private void addField(JPanel form, GridBagConstraints c, String text, JTextField field) {
        Theme.underline(field);
        c.insets = new Insets(0, 0, 0, 0);
        form.add(Theme.label(text), c);
        c.insets = new Insets(0, 0, 10, 0);
        form.add(field, c);
    }

    private void closeOnClick(JLabel label) {
        label.setCursor(new Cursor(Cursor.HAND_CURSOR));
        label.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                dispose();
            }
        });
    }

    private void onRegister() {
        String fullName = fullNameField.getText().trim();
        String username = usernameField.getText().trim();
        char[] password = passwordField.getPassword();

        if (fullName.isEmpty() || fullName.length() > 100) {
            show("Enter your name (up to 100 characters).");
        } else if (!username.matches("[A-Za-z0-9_]{3,50}")) {
            show("Username: 3-50 letters, digits or underscores.");
        } else if (password.length < 8) {
            show("Password must be at least 8 characters.");
        } else if (!Arrays.equals(password, confirmField.getPassword())) {
            show("Passwords do not match.");
        } else {
            try {
                if (new UserDAO().register(username, new String(password), fullName) == null) {
                    show("That username is already taken.");
                } else {
                    show("Account created. You can sign in now.");
                    dispose();
                }
            } catch (SQLException e) {
                show("Could not register: " + e.getMessage());
            }
        }
    }

    private void show(String message) {
        JOptionPane.showMessageDialog(this, message);
    }
}
