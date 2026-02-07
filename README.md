# Student Face Recognition System
## IB SL Project

A Java-based face recognition system for student identification using webcam, OpenCV, and MySQL database.

### Features

- **Student Registration**: Add new students with personal information (name, DOB, class, father name, address, city, township)
- **Face Capture**: Capture and store student face images for recognition
- **Real-time Recognition**: Detect and recognize students when they appear in front of webcam
- **Student Information Display**: Automatically display student details upon recognition
- **Database Integration**: MySQL database for storing student information and face data

### Technologies Used

- **Java 17**: Core programming language
- **Java Swing**: GUI framework
- **OpenCV 4.9.0**: Face detection and recognition
- **MySQL 8.0**: Database management
- **Maven**: Dependency management

### Prerequisites

1. **Java Development Kit (JDK) 17 or higher**
   - Download from: https://www.oracle.com/java/technologies/downloads/
   - Set JAVA_HOME environment variable

2. **MySQL Server**
   - Download from: https://dev.mysql.com/downloads/mysql/
   - Default configuration: localhost:3306, user: root, password: (empty)

3. **OpenCV Native Library**
   - Download OpenCV for Windows from: https://opencv.org/releases/
   - Extract and add `opencv\build\java\x64` to system PATH
   - Or copy `opencv_java490.dll` to project root

4. **Maven** (optional, if building from command line)
   - Download from: https://maven.apache.org/download.cgi

5. **Haar Cascade File**
   - Download `haarcascade_frontalface_default.xml` from OpenCV GitHub
   - Place in project root directory
   - Download link: https://github.com/opencv/opencv/blob/master/data/haarcascades/haarcascade_frontalface_default.xml

### Installation & Setup

#### 1. Clone or Download Project

```bash
cd D:\Training\BIStudent\studentproject
```

#### 2. Database Setup

1. Start MySQL server
2. Open MySQL command line or MySQL Workbench
3. Run the schema file:

```sql
source database/schema.sql
```

Or manually execute:
```sql
CREATE DATABASE IF NOT EXISTS student_db;
USE student_db;
CREATE TABLE students (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    dob DATE,
    class VARCHAR(50),
    father_name VARCHAR(100),
    address VARCHAR(255),
    city VARCHAR(100),
    township VARCHAR(100),
    face_path VARCHAR(500),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
```

#### 3. Configure Database Connection

Edit `src/main/java/com/bi/student/db/DBConnection.java` if your MySQL settings differ:

```java
private static final String URL = "jdbc:mysql://localhost:3306/student_db";
private static final String USER = "root";
private static final String PASSWORD = ""; // Update if you have a password
```

#### 4. Download Required Files

1. **Haar Cascade File**: 
   - Download `haarcascade_frontalface_default.xml`
   - Place in project root: `D:\Training\BIStudent\studentproject\haarcascade_frontalface_default.xml`

2. **OpenCV Native Library**:
   - Ensure OpenCV Java native library is in system PATH
   - Or place `opencv_java490.dll` in project root

#### 5. Build Project

Using Maven:
```bash
mvn clean compile
mvn package
```

Using IDE (IntelliJ IDEA / Eclipse):
- Import as Maven project
- Let IDE download dependencies automatically
- Build project

### Running the Application

#### From Command Line:

```bash
mvn exec:java -Dexec.mainClass="com.bi.student.App"
```

#### From IDE:

1. Open project in IntelliJ IDEA or Eclipse
2. Navigate to `src/main/java/com/bi/student/App.java`
3. Run `main` method

### Usage Guide

#### 1. Adding a New Student

1. Launch the application
2. Click **Student → Add New Student**
3. Fill in the form:
   - Student Name (required)
   - Date of Birth (format: YYYY-MM-DD)
   - Class
   - Father Name
   - Address
   - City
   - Township
4. Click **Save Student**
5. Click **Capture Face** to register face for recognition
6. Position face in front of webcam
7. Click **Capture Face** when ready

#### 2. Face Recognition

1. Click **Recognition → Start Face Recognition**
2. Position student in front of webcam
3. System will detect face and attempt recognition
4. If recognized, student information window will appear automatically
5. Click **Stop Recognition** to stop

#### 3. Reload Face Database

After adding new students with faces:
1. Click **Recognition → Reload Face Database**
2. This updates the recognition system with new faces

### Project Structure

```
studentproject/
├── src/
│   └── main/
│       └── java/
│           └── com/
│               └── bi/
│                   └── student/
│                       ├── App.java                 # Main application
│                       ├── db/
│                       │   ├── DBConnection.java   # Database connection
│                       │   └── StudentDAO.java     # Data access object
│                       ├── face/
│                       │   ├── FaceCaptureService.java    # Face capture
│                       │   └── FaceRecognizerService.java # Face recognition
│                       ├── gui/
│                       │   ├── FaceCaptureDialog.java     # Face capture dialog
│                       │   ├── StudentEntryForm.java     # Student entry form
│                       │   └── StudentInfoDisplay.java   # Student info display
│                       └── model/
│                           └── Student.java        # Student model
├── database/
│   └── schema.sql          # Database schema
├── faces/                  # Stored face images (created automatically)
├── pom.xml                 # Maven configuration
└── README.md              # This file
```

### Troubleshooting

#### Webcam Not Opening
- Ensure webcam is connected and not used by another application
- Check camera permissions in Windows settings
- Try changing camera index in code (0, 1, 2, etc.)

#### OpenCV Library Error
- Error: `java.lang.UnsatisfiedLinkError`
- Solution: Ensure OpenCV native library is in PATH or project root
- Download OpenCV and add to PATH: `opencv\build\java\x64`

#### Cascade File Not Found
- Error: Face detector not initialized
- Solution: Download `haarcascade_frontalface_default.xml` and place in project root

#### Database Connection Error
- Error: `Communications link failure`
- Solution: 
  - Ensure MySQL server is running
  - Check connection settings in `DBConnection.java`
  - Verify database `student_db` exists

#### Face Not Recognized
- Ensure student face was captured during registration
- Check that face image exists in `faces/` directory
- Try reloading face database
- Ensure good lighting and face is clearly visible

### Recognition Algorithm

The system uses a simple template matching approach suitable for IB SL level:

1. **Face Detection**: Haar Cascade classifier detects faces in webcam feed
2. **Face Extraction**: Detected face is extracted and resized to 100x100 pixels
3. **Template Matching**: Extracted face is compared with stored student faces using absolute difference
4. **Recognition**: If difference is below threshold (30.0), student is recognized

**Note**: For production use, consider more advanced algorithms like:
- Eigenfaces
- Fisherfaces
- LBPH (Local Binary Pattern Histograms)
- Deep learning models

### Limitations

- Simple template matching may have accuracy limitations
- Requires good lighting conditions
- Single face recognition at a time
- Face images stored as files (not in database)

### Future Enhancements

- Multiple face detection and recognition
- Improved recognition algorithm (LBPH, deep learning)
- Face images stored as BLOB in database
- Attendance tracking system
- Export/import student data
- Admin authentication

### IB SL Project Criteria

This project demonstrates:

✅ **Use of appropriate technology**: Java, OpenCV, MySQL  
✅ **Complex problem-solving**: Face detection and recognition  
✅ **Database integration**: MySQL for data persistence  
✅ **User interface**: Swing GUI for interaction  
✅ **Documentation**: Comprehensive README and code comments  
✅ **Error handling**: Try-catch blocks and user feedback  

### License

Educational project for IB SL - Free to use and modify

### Author

IB SL Student Project  
Academic Year 2024-2025

### Acknowledgments

- OpenCV community for face detection algorithms
- MySQL for database management
- Java Swing for GUI framework
