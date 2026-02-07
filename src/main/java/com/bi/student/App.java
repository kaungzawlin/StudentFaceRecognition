package com.bi.student;

import com.bi.student.face.FaceRecognizerService;
import com.bi.student.gui.StudentEntryForm;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

/**
 * Main Application for IB SL Student Face Recognition System
 * 
 * This application allows:
 * 1. Registering new students with their information
 * 2. Capturing student faces for recognition
 * 3. Recognizing students when they appear in front of webcam
 * 4. Displaying student information upon recognition
 */
public class App extends JFrame {
    
    private FaceRecognizerService faceRecognizerService;
    
    public App() {
        initializeComponents();
        setupMenu();
    }
    
    private void initializeComponents() {
        setTitle("Student Face Recognition System - IB SL");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(600, 400);
        setLocationRelativeTo(null);
        
        // Welcome panel
        JPanel welcomePanel = new JPanel(new BorderLayout());
        JLabel titleLabel = new JLabel("Student Face Recognition System", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(new Color(0, 100, 200));
        
        JLabel subtitleLabel = new JLabel("IB SL Project", SwingConstants.CENTER);
        subtitleLabel.setFont(new Font("Arial", Font.ITALIC, 14));
        subtitleLabel.setForeground(Color.GRAY);
        
        JTextArea descriptionArea = new JTextArea(
            "Welcome to the Student Face Recognition System!\n\n" +
            "Features:\n" +
            "• Register new students with personal information\n" +
            "• Capture student faces for recognition\n" +
            "• Real-time face recognition from webcam\n" +
            "• Display student information upon recognition\n\n" +
            "Use the menu above to navigate."
        );
        descriptionArea.setEditable(false);
        descriptionArea.setFont(new Font("Arial", Font.PLAIN, 12));
        descriptionArea.setBackground(getBackground());
        descriptionArea.setWrapStyleWord(true);
        descriptionArea.setLineWrap(true);
        
        welcomePanel.add(titleLabel, BorderLayout.NORTH);
        welcomePanel.add(subtitleLabel, BorderLayout.CENTER);
        welcomePanel.add(descriptionArea, BorderLayout.SOUTH);
        
        add(welcomePanel);
    }
    
    private void setupMenu() {
        JMenuBar menuBar = new JMenuBar();
        
        // Student Menu
        JMenu studentMenu = new JMenu("Student");
        JMenuItem addStudentItem = new JMenuItem("Add New Student");
        JMenuItem viewStudentsItem = new JMenuItem("View All Students");
        
        addStudentItem.addActionListener(e -> {
            StudentEntryForm form = new StudentEntryForm();
            form.setVisible(true);
        });
        
        viewStudentsItem.addActionListener(e -> {
            JOptionPane.showMessageDialog(this,
                "Feature coming soon!\nUse 'Start Recognition' to see recognized students.",
                "Info", JOptionPane.INFORMATION_MESSAGE);
        });
        
        studentMenu.add(addStudentItem);
        studentMenu.add(viewStudentsItem);
        
        // Recognition Menu
        JMenu recognitionMenu = new JMenu("Recognition");
        JMenuItem startRecognitionItem = new JMenuItem("Start Face Recognition");
        JMenuItem reloadFacesItem = new JMenuItem("Reload Face Database");
        
        startRecognitionItem.addActionListener(e -> {
            if (faceRecognizerService == null) {
                try {
                    faceRecognizerService = new FaceRecognizerService();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this,
                        "Error initializing face recognition: " + ex.getMessage() + 
                        "\n\nPlease ensure:\n" +
                        "1. OpenCV native library is installed and in PATH\n" +
                        "2. haarcascade_frontalface_default.xml is available\n" +
                        "3. Webcam is connected",
                        "Initialization Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            }
            
            new Thread(() -> {
                faceRecognizerService.startRecognition();
            }).start();
        });
        
        reloadFacesItem.addActionListener(e -> {
            if (faceRecognizerService != null) {
                faceRecognizerService.reloadFaces();
                JOptionPane.showMessageDialog(this,
                    "Face database reloaded successfully!",
                    "Success", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this,
                    "Please start recognition first!",
                    "Warning", JOptionPane.WARNING_MESSAGE);
            }
        });
        
        recognitionMenu.add(startRecognitionItem);
        recognitionMenu.add(reloadFacesItem);
        
        // Help Menu
        JMenu helpMenu = new JMenu("Help");
        JMenuItem aboutItem = new JMenuItem("About");
        
        aboutItem.addActionListener(e -> {
            JOptionPane.showMessageDialog(this,
                "Student Face Recognition System\n" +
                "IB SL Project\n\n" +
                "Version 1.0\n" +
                "Developed for educational purposes\n\n" +
                "Technologies:\n" +
                "• Java Swing (GUI)\n" +
                "• OpenCV (Face Recognition)\n" +
                "• MySQL (Database)",
                "About", JOptionPane.INFORMATION_MESSAGE);
        });
        
        helpMenu.add(aboutItem);
        
        menuBar.add(studentMenu);
        menuBar.add(recognitionMenu);
        menuBar.add(helpMenu);
        
        setJMenuBar(menuBar);
    }
    
    public static void main(String[] args) {
        // Set look and feel
       // try {
       //     UIManager.setLookAndFeel(UIManager.getSystemLookAndFeel());
       // } catch (Exception e) {
       //     e.printStackTrace();
       // }

                    try {
                UIManager.setLookAndFeel(
                    UIManager.getSystemLookAndFeelClassName()
                );
            } catch (Exception e) {
                e.printStackTrace();
            }

        
        SwingUtilities.invokeLater(() -> {
            new App().setVisible(true);
        });
    }
}
