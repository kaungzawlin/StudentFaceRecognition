# How to Run – Student Face Recognition System

Quick steps to run the project on your machine.

---

## 1. Prerequisites (one-time)

| Requirement | Check |
|-------------|--------|
| **Java 17+** | `java -version` (must show 17 or higher) |
| **Maven** | `mvn -version` (optional; IDE can run without it) |
| **MySQL** | Server running on `localhost:3306` |
| **Webcam** | Connected and allowed in Windows |

---

## 2. Database setup (one-time)

1. Start **MySQL** (service or from MySQL Workbench/command line).
2. Create DB and table. In MySQL:

```sql
CREATE DATABASE IF NOT EXISTS student_db;
USE student_db;

CREATE TABLE IF NOT EXISTS students (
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

Or run the project’s schema file:

```bash
mysql -u root -p < database/schema.sql
```

3. If your MySQL user/password is not `root` with no password, edit:
   - **File:** `src/main/java/com/bi/student/db/DBConnection.java`
   - Set `URL`, `USER`, `PASSWORD` to your values.

---

## 3. Required files (already in project)

- `haarcascade_frontalface_default.xml` – in project root ✅  
- `opencv_java490.dll` – in project root ✅  

If you get “cascade not found” or “OpenCV not found”, ensure both files are in:

`D:\Training\BIStudent\studentproject\`

---

## 4. Run the application

### Option A: Command line (Maven)

```bash
cd D:\Training\BIStudent\studentproject

# Build
mvn clean compile

# Run
mvn exec:java -Dexec.mainClass="com.bi.student.App"
```

### Option B: IDE (IntelliJ / Eclipse)

1. **Open project:** File → Open → `D:\Training\BIStudent\studentproject` (open the folder that contains `pom.xml`).
2. **Import as Maven project** if the IDE asks.
3. Wait for Maven to download dependencies (first time may take a few minutes).
4. Open: `src/main/java/com/bi/student/App.java`.
5. Run the **main** method (green Run button or Right‑click → Run ‘App.main()’).

---

## 5. Using the app (guideline)

| Step | Action |
|------|--------|
| 1 | App starts → main window with menu (Student, Recognition). |
| 2 | **Add student:** Menu **Student → Add New Student** → fill form → **Save Student** → **Capture Face** (position face, then click **Capture Face** again). |
| 3 | **Recognize:** Menu **Recognition → Start Face Recognition** → face the webcam; if matched, student info window appears. |
| 4 | **Reload faces:** After adding new students with faces, use **Recognition → Reload Face Database**. |
| 5 | **Stop:** Use **Stop Recognition** when done. |

---

## 6. Troubleshooting

| Problem | What to do |
|--------|------------|
| **Webcam not opening** | Close other apps using the camera; check Windows camera permissions. |
| **OpenCV / UnsatisfiedLinkError** | Ensure `opencv_java490.dll` is in project root; or add OpenCV `build\java\x64` to system PATH. |
| **Cascade file not found** | Put `haarcascade_frontalface_default.xml` in project root; check exact file name. |
| **Database connection failed** | Start MySQL; check `DBConnection.java` (URL, USER, PASSWORD); ensure DB `student_db` exists. |
| **Face not recognized** | Capture face again for that student; ensure good light; use **Reload Face Database**. |

---

## 7. Project layout (reference)

```
D:\Training\BIStudent\studentproject\
├── pom.xml
├── haarcascade_frontalface_default.xml
├── opencv_java490.dll
├── database\
│   └── schema.sql
├── src\main\java\com\bi\student\
│   ├── App.java              ← main class to run
│   ├── db\
│   ├── face\
│   ├── gui\
│   └── model\
├── README.md
├── SETUP_GUIDE.md
└── RUN_GUIDE.md              ← this file
```

---

**Summary:** Set up MySQL and DB once, then run with `mvn exec:java -Dexec.mainClass="com.bi.student.App"` or by running `App.java` from your IDE.
