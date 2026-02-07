package com.bi.student.gui;

import com.bi.student.db.StudentDAO;
import com.bi.student.model.Student;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;

/**
 * GUI Form for entering new student information
 * IB SL Student Face Recognition System
 */
public class StudentEntryForm extends JFrame {
    
    private JTextField nameField;
    private JTextField dobField;
    private JTextField classField;
    private JTextField fatherNameField;
    private JTextField addressField;
    private JTextField cityField;
    private JTextField townshipField;
    private JButton saveButton;
    private JButton captureFaceButton;
    private StudentDAO studentDAO;
    private int capturedStudentId = -1;
    
    public StudentEntryForm() {
        studentDAO = new StudentDAO();
        initializeComponents();
        setupLayout();
        attachEventHandlers();
    }
    
    private void initializeComponents() {
        setTitle("Student Entry Form - Face Recognition System");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(500, 500);
        setLocationRelativeTo(null);
        
        nameField = new JTextField(20);
        dobField = new JTextField(20);
        classField = new JTextField(20);
        fatherNameField = new JTextField(20);
        addressField = new JTextField(20);
        cityField = new JTextField(20);
        townshipField = new JTextField(20);
        
        saveButton = new JButton("Save Student");
        captureFaceButton = new JButton("Capture Face");
        
        // Set placeholder hints
        dobField.setToolTipText("Format: YYYY-MM-DD (e.g., 2005-03-15)");
    }
    
    private void setupLayout() {
        setLayout(new BorderLayout());
        
        JPanel formPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        
        // Student Name
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("Student Name:"), gbc);
        gbc.gridx = 1;
        formPanel.add(nameField, gbc);
        
        // Date of Birth
        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(new JLabel("Date of Birth:"), gbc);
        gbc.gridx = 1;
        formPanel.add(dobField, gbc);
        
        // Class
        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(new JLabel("Class:"), gbc);
        gbc.gridx = 1;
        formPanel.add(classField, gbc);
        
        // Father Name
        gbc.gridx = 0; gbc.gridy = 3;
        formPanel.add(new JLabel("Father Name:"), gbc);
        gbc.gridx = 1;
        formPanel.add(fatherNameField, gbc);
        
        // Address
        gbc.gridx = 0; gbc.gridy = 4;
        formPanel.add(new JLabel("Address:"), gbc);
        gbc.gridx = 1;
        formPanel.add(addressField, gbc);
        
        // City
        gbc.gridx = 0; gbc.gridy = 5;
        formPanel.add(new JLabel("City:"), gbc);
        gbc.gridx = 1;
        formPanel.add(cityField, gbc);
        
        // Township
        gbc.gridx = 0; gbc.gridy = 6;
        formPanel.add(new JLabel("Township:"), gbc);
        gbc.gridx = 1;
        formPanel.add(townshipField, gbc);
        
        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.add(saveButton);
        buttonPanel.add(captureFaceButton);
        
        add(formPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }
    
    private void attachEventHandlers() {
        saveButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                saveStudent();
            }
        });
        
        captureFaceButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                captureFaceForStudent();
            }
        });
    }
    
    private void saveStudent() {
        if (nameField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Student name is required!", 
                "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        try {
            Student student = new Student();
            student.setName(nameField.getText().trim());
            student.setDob(dobField.getText().trim());
            student.setClazz(classField.getText().trim());
            student.setFatherName(fatherNameField.getText().trim());
            student.setAddress(addressField.getText().trim());
            student.setCity(cityField.getText().trim());
            student.setTownship(townshipField.getText().trim());
            
            studentDAO.insertStudent(student);
            
            // Get the inserted student ID
            capturedStudentId = student.getId();
            
            JOptionPane.showMessageDialog(this, 
                "Student saved successfully!\nStudent ID: " + capturedStudentId + 
                "\n\nPlease click 'Capture Face' to register face for recognition.",
                "Success", JOptionPane.INFORMATION_MESSAGE);
            
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, 
                "Error saving student: " + ex.getMessage(),
                "Database Error", JOptionPane.ERROR_MESSAGE);
            ex.printStackTrace();
        }
    }
    
    private void captureFaceForStudent() {
        if (capturedStudentId == -1) {
            JOptionPane.showMessageDialog(this, 
                "Please save student information first!",
                "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // Open face capture dialog
        JDialog captureDialog = new JDialog(this, "Capture Face", true);
        captureDialog.setSize(640, 480);
        captureDialog.setLocationRelativeTo(this);
        
        JLabel instructionLabel = new JLabel(
            "<html><center>Position face in front of camera<br/>Click 'Capture' when ready</center></html>",
            SwingConstants.CENTER);
        JButton captureBtn = new JButton("Capture Face");
        
        captureBtn.addActionListener(e -> {
            // This will be handled by FaceCaptureService
            captureDialog.dispose();
            new FaceCaptureDialog(this, capturedStudentId).setVisible(true);
        });
        
        captureDialog.add(instructionLabel, BorderLayout.CENTER);
        captureDialog.add(captureBtn, BorderLayout.SOUTH);
        captureDialog.setVisible(true);
    }
}
