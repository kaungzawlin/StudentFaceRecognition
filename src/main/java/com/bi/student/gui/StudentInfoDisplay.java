package com.bi.student.gui;

import com.bi.student.model.Student;

import javax.swing.*;
import java.awt.*;

/**
 * Window to display student information when face is recognized
 */
public class StudentInfoDisplay extends JFrame {
    
    public StudentInfoDisplay(Student student) {
        setTitle("Student Recognized - Face Recognition System");
        setSize(500, 400);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        
        initializeComponents(student);
    }
    
    private void initializeComponents(Student student) {
        setLayout(new BorderLayout());
        
        JPanel infoPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.anchor = GridBagConstraints.WEST;
        
        // Title
        JLabel titleLabel = new JLabel("STUDENT RECOGNIZED", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 18));
        titleLabel.setForeground(new Color(0, 100, 0));
        
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        infoPanel.add(titleLabel, gbc);
        gbc.gridwidth = 1;
        
        // Student Information
        gbc.gridx = 0; gbc.gridy = 1;
        infoPanel.add(createLabel("Student ID:"), gbc);
        gbc.gridx = 1;
        infoPanel.add(createValueLabel(String.valueOf(student.getId())), gbc);
        
        gbc.gridx = 0; gbc.gridy = 2;
        infoPanel.add(createLabel("Name:"), gbc);
        gbc.gridx = 1;
        infoPanel.add(createValueLabel(student.getName()), gbc);
        
        gbc.gridx = 0; gbc.gridy = 3;
        infoPanel.add(createLabel("Date of Birth:"), gbc);
        gbc.gridx = 1;
        infoPanel.add(createValueLabel(student.getDob()), gbc);
        
        gbc.gridx = 0; gbc.gridy = 4;
        infoPanel.add(createLabel("Class:"), gbc);
        gbc.gridx = 1;
        infoPanel.add(createValueLabel(student.getClazz()), gbc);
        
        gbc.gridx = 0; gbc.gridy = 5;
        infoPanel.add(createLabel("Father Name:"), gbc);
        gbc.gridx = 1;
        infoPanel.add(createValueLabel(student.getFatherName()), gbc);
        
        gbc.gridx = 0; gbc.gridy = 6;
        infoPanel.add(createLabel("Address:"), gbc);
        gbc.gridx = 1;
        infoPanel.add(createValueLabel(student.getAddress()), gbc);
        
        gbc.gridx = 0; gbc.gridy = 7;
        infoPanel.add(createLabel("City:"), gbc);
        gbc.gridx = 1;
        infoPanel.add(createValueLabel(student.getCity()), gbc);
        
        gbc.gridx = 0; gbc.gridy = 8;
        infoPanel.add(createLabel("Township:"), gbc);
        gbc.gridx = 1;
        infoPanel.add(createValueLabel(student.getTownship()), gbc);
        
        JButton closeButton = new JButton("Close");
        closeButton.addActionListener(e -> dispose());
        
        add(titleLabel, BorderLayout.NORTH);
        add(infoPanel, BorderLayout.CENTER);
        add(closeButton, BorderLayout.SOUTH);
    }
    
    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Arial", Font.BOLD, 12));
        return label;
    }
    
    private JLabel createValueLabel(String text) {
        JLabel label = new JLabel(text != null ? text : "N/A");
        label.setFont(new Font("Arial", Font.PLAIN, 12));
        return label;
    }
}
