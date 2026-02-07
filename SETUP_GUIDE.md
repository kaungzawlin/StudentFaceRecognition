# Quick Setup Guide - Student Face Recognition System

## Step-by-Step Installation

### Step 1: Install Java JDK 17+
- Download from: https://www.oracle.com/java/technologies/downloads/
- Install and set JAVA_HOME environment variable
- Verify: `java -version`

### Step 2: Install MySQL
- Download MySQL Server from: https://dev.mysql.com/downloads/mysql/
- Install with default settings (port 3306, root user)
- Start MySQL service

### Step 3: Setup Database
1. Open MySQL command line or MySQL Workbench
2. Run:
```sql
CREATE DATABASE student_db;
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

### Step 4: Download OpenCV Files

#### Option A: Using Maven (Recommended)
- Maven will download OpenCV Java library automatically
- You still need the native DLL file

#### Option B: Manual Installation
1. Download OpenCV for Windows: https://opencv.org/releases/
2. Extract to `C:\opencv`
3. Add to PATH: `C:\opencv\build\java\x64`
4. Or copy `opencv_java490.dll` to project root

### Step 5: Download Haar Cascade File
1. Download from: https://raw.githubusercontent.com/opencv/opencv/master/data/haarcascades/haarcascade_frontalface_default.xml
2. Save as `haarcascade_frontalface_default.xml` in project root:
   ```
   D:\Training\BIStudent\studentproject\haarcascade_frontalface_default.xml
   ```

### Step 6: Configure Database (if needed)
Edit `src/main/java/com/bi/student/db/DBConnection.java`:
```java
private static final String URL = "jdbc:mysql://localhost:3306/student_db";
private static final String USER = "root";
private static final String PASSWORD = ""; // Your MySQL password
```

### Step 7: Build and Run

#### Using Maven:
```bash
cd D:\Training\BIStudent\studentproject
mvn clean compile
mvn exec:java -Dexec.mainClass="com.bi.student.App"
```
mvn exec:java

#### Using IDE (IntelliJ IDEA):
1. File → Open → Select project folder
2. Wait for Maven to download dependencies
3. Right-click `App.java` → Run 'App.main()'

### Step 8: Test the Application

1. **Add a Student**:
   - Menu → Student → Add New Student
   - Fill form and click "Save Student"
   - Click "Capture Face" and position face in camera
   - Click "Capture Face" button

2. **Test Recognition**:
   - Menu → Recognition → Start Face Recognition
   - Position same student in front of camera
   - Student info should appear automatically

## Troubleshooting

### "Cannot open webcam"
- Close other applications using webcam (Zoom, Teams, etc.)
- Check Windows camera permissions

### "OpenCV library not found"
- Ensure OpenCV DLL is in PATH or project root
- Check file name matches version (opencv_java490.dll for version 4.9.0)

### "Cascade file not found"
- Verify `haarcascade_frontalface_default.xml` is in project root
- Check file name spelling

### "Database connection failed"
- Ensure MySQL is running
- Check username/password in DBConnection.java
- Verify database `student_db` exists

## Project Structure After Setup

```
studentproject/
├── haarcascade_frontalface_default.xml  ← You need to add this
├── opencv_java490.dll                    ← You need to add this (optional if in PATH)
├── faces/                                ← Created automatically
├── database/
│   └── schema.sql
├── src/
│   └── main/java/com/bi/student/...
└── pom.xml
```

## Need Help?

Check the main README.md for detailed documentation and troubleshooting.
