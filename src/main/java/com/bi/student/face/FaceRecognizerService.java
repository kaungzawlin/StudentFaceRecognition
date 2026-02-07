package com.bi.student.face;

import com.bi.student.db.StudentDAO;
import com.bi.student.model.Student;
import org.opencv.core.*;
import org.opencv.imgcodecs.Imgcodecs;
import org.opencv.imgproc.Imgproc;
import org.opencv.objdetect.CascadeClassifier;
import org.opencv.videoio.VideoCapture;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferByte;
import java.io.File;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Service for recognizing student faces from webcam
 * IB SL Student Face Recognition System
 */
public class FaceRecognizerService {

    static {
        System.loadLibrary(Core.NATIVE_LIBRARY_NAME);
    }

    private CascadeClassifier faceDetector;
    private VideoCapture camera;
    private StudentDAO studentDAO;
    private Map<Integer, Mat> studentFaceDatabase;
    private String cascadePath = "haarcascade_frontalface_default.xml";
    private String facesDirectory = "faces";
    private boolean isRunning = false;
    private JFrame recognitionFrame;
    private JLabel cameraLabel;
    private JLabel infoLabel;

    public FaceRecognizerService() {
        studentDAO = new StudentDAO();
        studentFaceDatabase = new HashMap<>();
        
        // Try multiple possible paths for cascade file
        String[] possiblePaths = {
            cascadePath,
            "src/main/resources/" + cascadePath,
            "resources/" + cascadePath
        };
        
        for (String path : possiblePaths) {
            File file = new File(path);
            if (file.exists()) {
                faceDetector = new CascadeClassifier(path);
                if (!faceDetector.empty()) {
                    cascadePath = path;
                    break;
                }
            }
        }
        
        if (faceDetector == null || faceDetector.empty()) {
            System.err.println("Warning: Could not load face cascade. Please ensure haarcascade_frontalface_default.xml is available.");
            faceDetector = new CascadeClassifier();
        }
        
        loadStudentFaces();
    }
    
    /**
     * Load all student face images from database
     */
    private void loadStudentFaces() {
        try {
            List<Student> students = studentDAO.getAllStudents();
            for (Student student : students) {
                if (student.getFacePath() != null && !student.getFacePath().isEmpty()) {
                    File faceFile = new File(student.getFacePath());
                    if (faceFile.exists()) {
                        Mat faceMat = Imgcodecs.imread(student.getFacePath(), Imgcodecs.IMREAD_GRAYSCALE);
                        if (!faceMat.empty()) {
                            studentFaceDatabase.put(student.getId(), faceMat);
                        }
                    }
                }
            }
            System.out.println("Loaded " + studentFaceDatabase.size() + " student faces from database");
        } catch (Exception e) {
            System.err.println("Error loading student faces: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Start face recognition from webcam
     */
    public void startRecognition() {
        camera = new VideoCapture(0);
        if (!camera.isOpened()) {
            JOptionPane.showMessageDialog(null, "Cannot open webcam. Please check if webcam is connected.",
                "Camera Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Create GUI
        recognitionFrame = new JFrame("Student Face Recognition System - IB SL");
        recognitionFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        recognitionFrame.setSize(900, 700);
        recognitionFrame.setLocationRelativeTo(null);
        
        cameraLabel = new JLabel("Initializing camera...", SwingConstants.CENTER);
        cameraLabel.setPreferredSize(new Dimension(640, 480));
        
        infoLabel = new JLabel("Position your face in front of the camera", SwingConstants.CENTER);
        infoLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        infoLabel.setForeground(Color.BLUE);
        
        JButton stopButton = new JButton("Stop Recognition");
        stopButton.addActionListener(e -> stopRecognition());
        
        recognitionFrame.setLayout(new BorderLayout());
        recognitionFrame.add(cameraLabel, BorderLayout.CENTER);
        recognitionFrame.add(infoLabel, BorderLayout.NORTH);
        recognitionFrame.add(stopButton, BorderLayout.SOUTH);
        recognitionFrame.setVisible(true);

        isRunning = true;
        Mat frame = new Mat();
        Mat grayFrame = new Mat();
        MatOfRect faces = new MatOfRect();
        long lastRecognitionTime = 0;
        final long RECOGNITION_INTERVAL = 2000; // Recognize every 2 seconds

        while (isRunning && recognitionFrame.isVisible() && camera.isOpened()) {
            if (!camera.read(frame) || frame.empty()) {
                break;
            }

            // Convert to grayscale
            Imgproc.cvtColor(frame, grayFrame, Imgproc.COLOR_BGR2GRAY);
            Imgproc.equalizeHist(grayFrame, grayFrame);

            // Detect faces
            if (!faceDetector.empty()) {
                faceDetector.detectMultiScale(grayFrame, faces, 1.1, 3, 0, 
                    new Size(80, 80), new Size());

                Rect[] facesArray = faces.toArray();
                
                // Draw rectangles around detected faces
                for (Rect rect : facesArray) {
                    Imgproc.rectangle(frame, rect.tl(), rect.br(), new Scalar(0, 255, 0), 2);
                }
                
                // Recognize face every 2 seconds
                long currentTime = System.currentTimeMillis();
                if (facesArray.length > 0 && (currentTime - lastRecognitionTime) > RECOGNITION_INTERVAL) {
                    Mat detectedFace = new Mat(grayFrame, facesArray[0]);
                    Mat resizedFace = new Mat();
                    Imgproc.resize(detectedFace, resizedFace, new Size(100, 100));
                    
                    Student recognizedStudent = recognizeFace(resizedFace);
                    if (recognizedStudent != null) {
                        SwingUtilities.invokeLater(() -> {
                            infoLabel.setText("Student Recognized: " + recognizedStudent.getName() + 
                                " (ID: " + recognizedStudent.getId() + ")");
                            infoLabel.setForeground(new Color(0, 150, 0));
                            
                            // Show student info window
                            new com.bi.student.gui.StudentInfoDisplay(recognizedStudent).setVisible(true);
                        });
                    } else {
                        SwingUtilities.invokeLater(() -> {
                            infoLabel.setText("Face detected but student not recognized. Please register first.");
                            infoLabel.setForeground(Color.ORANGE);
                        });
                    }
                    lastRecognitionTime = currentTime;
                }
            }

            // Update camera preview
            BufferedImage img = matToBufferedImage(frame);
            ImageIcon icon = new ImageIcon(img.getScaledInstance(640, 480, Image.SCALE_SMOOTH));
            SwingUtilities.invokeLater(() -> {
                cameraLabel.setIcon(icon);
            });

            try {
                Thread.sleep(30);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }

        stopRecognition();
    }
    
    /**
     * Recognize a face by comparing with database
     * Uses simple template matching (for IB SL level)
     */
    private Student recognizeFace(Mat detectedFace) {
        if (studentFaceDatabase.isEmpty()) {
            return null;
        }
        
        double bestMatch = Double.MAX_VALUE;
        int bestMatchId = -1;
        
        for (Map.Entry<Integer, Mat> entry : studentFaceDatabase.entrySet()) {
            Mat storedFace = entry.getValue();
            
            // Resize to match if needed
            if (storedFace.width() != detectedFace.width() || storedFace.height() != detectedFace.height()) {
                Mat resized = new Mat();
                Imgproc.resize(storedFace, resized, detectedFace.size());
                storedFace = resized;
            }
            
            // Calculate difference (simple template matching)
            Mat diff = new Mat();
            Core.absdiff(detectedFace, storedFace, diff);
            Scalar meanDiff = Core.mean(diff);
            double matchScore = meanDiff.val[0];
            
            if (matchScore < bestMatch) {
                bestMatch = matchScore;
                bestMatchId = entry.getKey();
            }
        }
        
        // Threshold for recognition (adjust based on testing)
        if (bestMatch < 30.0 && bestMatchId != -1) {
            try {
                return studentDAO.findById(bestMatchId);
            } catch (Exception e) {
                System.err.println("Error retrieving student: " + e.getMessage());
            }
        }
        
        return null;
    }

    private BufferedImage matToBufferedImage(Mat mat) {
        int type = BufferedImage.TYPE_BYTE_GRAY;
        if (mat.channels() > 1) {
            type = BufferedImage.TYPE_3BYTE_BGR;
        }
        
        int bufferSize = mat.channels() * mat.cols() * mat.rows();
        byte[] buffer = new byte[bufferSize];
        mat.get(0, 0, buffer);
        
        BufferedImage image = new BufferedImage(mat.cols(), mat.rows(), type);
        final byte[] targetPixels = ((DataBufferByte) image.getRaster().getDataBuffer()).getData();
        System.arraycopy(buffer, 0, targetPixels, 0, buffer.length);
        
        return image;
    }
    
    public void stopRecognition() {
        isRunning = false;
        if (camera != null && camera.isOpened()) {
            camera.release();
        }
        if (recognitionFrame != null) {
            recognitionFrame.dispose();
        }
    }
    
    /**
     * Reload student faces from database (call after adding new students)
     */
    public void reloadFaces() {
        studentFaceDatabase.clear();
        loadStudentFaces();
    }
}
