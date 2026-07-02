package com.sportsequip;

import com.sportsequip.ui.WelcomeFrame;

import javax.swing.*;

public class Main {

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // fall back to the default look and feel
        }

        SwingUtilities.invokeLater(() -> new WelcomeFrame().setVisible(true));
    }
}
