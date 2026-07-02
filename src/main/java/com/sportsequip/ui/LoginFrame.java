package com.sportsequip.ui;

import com.sportsequip.dao.UserDAO;
import com.sportsequip.model.User;
import com.sportsequip.util.Validator;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

public class LoginFrame extends JFrame {

    private final JTextField usernameField = new JTextField(18);
    private final JPasswordField passwordField = new JPasswordField(18);
    private final JLabel errorLabel = new JLabel(" ");
    private final String role;
    private final JFrame parent;

    public LoginFrame(String role, JFrame parent) {
        this.role = role;
        this.parent = parent;

        setTitle(role.equals("STUDENT") ? "Student Login" : "Teacher Login");
        setSize(360, 280);
        setLocationRelativeTo(parent);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0; gbc.gridy = 0;
        panel.add(new JLabel("Username"), gbc);
        gbc.gridx = 1;
        panel.add(usernameField, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        panel.add(new JLabel("Password"), gbc);
        gbc.gridx = 1;
        panel.add(passwordField, gbc);

        errorLabel.setForeground(UiTheme.DANGER);
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        panel.add(errorLabel, gbc);

        JButton loginBtn = new JButton("Login");
        gbc.gridy = 3;
        panel.add(loginBtn, gbc);

        loginBtn.addActionListener(e -> attemptLogin());
        passwordField.addActionListener(e -> attemptLogin());

        add(panel);
    }

    private void attemptLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        var check = Validator.checkNotEmpty(username, "Username");
        if (!check.isSuccess()) {
            errorLabel.setText(check.getMessage());
            return;
        }
        check = Validator.checkNotEmpty(password, "Password");
        if (!check.isSuccess()) {
            errorLabel.setText(check.getMessage());
            return;
        }

        try {
            User user = new UserDAO().login(username, password, role);
            if (user == null) {
                errorLabel.setText("Incorrect username or password");
                return;
            }

            if (role.equals("STUDENT")) {
                new StudentDashboard(user).setVisible(true);
            } else {
                new TeacherDashboard(user).setVisible(true);
            }
            parent.dispose();
            dispose();

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Could not reach the database:\n" + ex.getMessage(),
                    "Database error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
