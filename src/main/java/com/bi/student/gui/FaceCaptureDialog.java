package com.bi.student.gui;

import com.bi.student.face.FaceCaptureService;
import org.opencv.core.Mat;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;

/**
 * Dialog for capturing student face images
 */
public class FaceCaptureDialog extends JDialog {
    
    private FaceCaptureService faceCaptureService;
    private JLabel cameraLabel;
    private JButton captureButton;
    private JButton cancelButton;
    private int studentId;
    private Mat currentFrame;
    private boolean capturing = false;
    private JLabel statusLabel;
    
    public FaceCaptureDialog(JFrame parent, int studentId) {
        super(parent, "Capture Student Face", true);
        this.studentId = studentId;
        this.faceCaptureService = new FaceCaptureService();
        
        initializeComponents();
        setupLayout();
        startCameraPreview();
    }
    
    private void initializeComponents() {
        setSize(800, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        
        cameraLabel = new JLabel("Initializing camera...", SwingConstants.CENTER);
        cameraLabel.setPreferredSize(new Dimension(640, 480));
        
        captureButton = new JButton("Capture Face");
        cancelButton = new JButton("Cancel");
        statusLabel = new JLabel("🙂 Please position your face clearly in the frame", SwingConstants.CENTER);
        statusLabel.setForeground(new Color(0, 120, 0));
    }
    
    private void setupLayout() {
        setLayout(new BorderLayout());
        
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.add(captureButton);
        buttonPanel.add(cancelButton);
        
        add(statusLabel, BorderLayout.NORTH);
        add(cameraLabel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
        
        captureButton.addActionListener(e -> captureFace());
        cancelButton.addActionListener(e -> {
            faceCaptureService.stopCamera();
            dispose();
        });
    }
    
    private void startCameraPreview() {
        capturing = true;
        new Thread(() -> {
            faceCaptureService.startPreview((frame, hasFace) -> {
                if (capturing) {
                    SwingUtilities.invokeLater(() -> {
                        currentFrame = frame;
                        BufferedImage img = faceCaptureService.matToBufferedImage(frame);
                        ImageIcon icon = new ImageIcon(img.getScaledInstance(640, 480, Image.SCALE_SMOOTH));
                        cameraLabel.setIcon(icon);
                        captureButton.setEnabled(hasFace);
                        if (hasFace) {
                            statusLabel.setText("😀 Face detected! Click 'Capture Face' to save.");
                            statusLabel.setForeground(new Color(0, 120, 0));
                        } else {
                            statusLabel.setText("🙁 Face not detected. Please move closer and face the camera.");
                            statusLabel.setForeground(new Color(180, 60, 0));
                        }
                    });
                }
            });
        }).start();
    }
    
    private void captureFace() {
        if (currentFrame != null) {
            try {
                faceCaptureService.saveFaceImage(studentId, currentFrame);
                JOptionPane.showMessageDialog(this,
                    "Face captured successfully!\nStudent ID: " + studentId,
                    "Success", JOptionPane.INFORMATION_MESSAGE);
                statusLabel.setText("✅ Face saved. You can close this window.");
                statusLabel.setForeground(new Color(0, 120, 0));
                capturing = false;
                faceCaptureService.stopCamera();
                dispose();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this,
                    "Error capturing face: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
                statusLabel.setText("⚠️ Capture failed: " + e.getMessage());
                statusLabel.setForeground(Color.RED);
            }
        }
    }
    
    @Override
    public void dispose() {
        capturing = false;
        if (faceCaptureService != null) {
            faceCaptureService.stopCamera();
        }
        super.dispose();
    }
}
