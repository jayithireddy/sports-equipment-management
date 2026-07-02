package com.sportsequip.ui;

import javax.swing.*;
import java.awt.*;

/**
 * First screen the app shows: pick whether you are logging in as a
 * student or a teacher.
 */
public class WelcomeFrame extends JFrame {

    public WelcomeFrame() {
        setTitle("Sports Equipment Management System");
        setSize(480, 340);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));
        panel.setBackground(Color.WHITE);

        JLabel heading = new JLabel("Sports Equipment Management");
        heading.setFont(new Font("SansSerif", Font.BOLD, 20));
        heading.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subheading = new JLabel("School Sports Department");
        subheading.setFont(new Font("SansSerif", Font.PLAIN, 13));
        subheading.setForeground(Color.GRAY);
        subheading.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton studentBtn = new JButton("Student Login");
        JButton teacherBtn = new JButton("Teacher Login");
        studentBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        teacherBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        studentBtn.setMaximumSize(new Dimension(220, 40));
        teacherBtn.setMaximumSize(new Dimension(220, 40));

        studentBtn.addActionListener(e -> new LoginFrame("STUDENT", this).setVisible(true));
        teacherBtn.addActionListener(e -> new LoginFrame("TEACHER", this).setVisible(true));

        panel.add(heading);
        panel.add(Box.createRigidArea(new Dimension(0, 6)));
        panel.add(subheading);
        panel.add(Box.createRigidArea(new Dimension(0, 30)));
        panel.add(studentBtn);
        panel.add(Box.createRigidArea(new Dimension(0, 12)));
        panel.add(teacherBtn);

        add(panel);
    }
}
