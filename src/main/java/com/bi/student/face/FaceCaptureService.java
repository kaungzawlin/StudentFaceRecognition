package com.bi.student.face;

import com.bi.student.db.StudentDAO;
import org.opencv.core.*;
import org.opencv.imgcodecs.Imgcodecs;
import org.opencv.imgproc.Imgproc;
import org.opencv.objdetect.CascadeClassifier;
import org.opencv.videoio.VideoCapture;

import java.awt.image.BufferedImage;
import java.awt.image.DataBufferByte;
import java.io.File;
import java.util.function.BiConsumer;

/**
 * Service for capturing and saving student face images
 */
public class FaceCaptureService {
    
    static {
        System.loadLibrary(Core.NATIVE_LIBRARY_NAME);
    }
    
    private CascadeClassifier faceDetector;
    private VideoCapture camera;
    private boolean isRunning = false;
    private String cascadePath = "haarcascade_frontalface_default.xml";
    private String facesDirectory = "faces";
    
    public FaceCaptureService() {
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
        
        // Create faces directory if it doesn't exist
        File dir = new File(facesDirectory);
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }
    
    public void startPreview(BiConsumer<Mat, Boolean> frameCallback) {
        camera = new VideoCapture(0);
        if (!camera.isOpened()) {
            System.err.println("Cannot open webcam");
            return;
        }
        
        isRunning = true;
        Mat frame = new Mat();
        Mat grayFrame = new Mat();
        MatOfRect faces = new MatOfRect();
        
        while (isRunning && camera.isOpened()) {
            if (!camera.read(frame) || frame.empty()) {
                break;
            }
            
            // Convert to grayscale for face detection
            Imgproc.cvtColor(frame, grayFrame, Imgproc.COLOR_BGR2GRAY);
            Imgproc.equalizeHist(grayFrame, grayFrame);
            
            // Detect faces
            boolean hasFace = false;
            if (!faceDetector.empty()) {
                faceDetector.detectMultiScale(grayFrame, faces, 1.1, 3, 0, 
                    new Size(80, 80), new Size());
                
                Rect[] facesArray = faces.toArray();
                hasFace = facesArray.length > 0;
                
                // Draw rectangle around detected face
                for (Rect rect : facesArray) {
                    Imgproc.rectangle(frame, rect.tl(), rect.br(), new Scalar(0, 255, 0), 2);
                }
            }
            
            frameCallback.accept(frame.clone(), hasFace);
            
            try {
                Thread.sleep(30);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
    }
    
    public void saveFaceImage(int studentId, Mat frame) throws Exception {
        Mat grayFrame = new Mat();
        Imgproc.cvtColor(frame, grayFrame, Imgproc.COLOR_BGR2GRAY);
        Imgproc.equalizeHist(grayFrame, grayFrame);
        
        MatOfRect faces = new MatOfRect();
        if (!faceDetector.empty()) {
            faceDetector.detectMultiScale(grayFrame, faces, 1.1, 3, 0, 
                new Size(80, 80), new Size());
            
            Rect[] facesArray = faces.toArray();
            if (facesArray.length > 0) {
                // Extract the first detected face
                Rect faceRect = facesArray[0];
                Mat faceROI = new Mat(grayFrame, faceRect);
                
                // Resize to standard size for recognition
                Mat resizedFace = new Mat();
                Imgproc.resize(faceROI, resizedFace, new Size(100, 100));
                
                // Save face image
                String facePath = facesDirectory + File.separator + "student_" + studentId + ".jpg";
                Imgcodecs.imwrite(facePath, resizedFace);
                
                // Save face path to database
                StudentDAO dao = new StudentDAO();
                dao.updateFacePath(studentId, facePath);
                
                System.out.println("Face saved: " + facePath);
            } else {
                throw new Exception("No face detected in frame. Please try again with better lighting or move closer.");
            }
        } else {
            throw new Exception("Face detector not initialized. Ensure haarcascade file exists.");
        }
    }
    
    public BufferedImage matToBufferedImage(Mat mat) {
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
    
    public void stopCamera() {
        isRunning = false;
        if (camera != null && camera.isOpened()) {
            camera.release();
        }
    }
}
