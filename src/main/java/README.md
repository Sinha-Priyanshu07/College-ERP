# College ERP System

A console-based College ERP (Enterprise Resource Planning) system built with Core Java, JDBC, and MariaDB. Supports role-based access for Admin, Faculty, and Students with student management, attendance tracking, and marks/grading.

## Features

### Admin
- Add students with auto-generated unique IDs and login credentials
- View all students or filter by session
- Update student details (name, course, branch, semester)
- Delete students (cascades to remove their login)
- Mark attendance per subject per day
- Enter/update marks per subject with automatic grade calculation

### Faculty
- View personal profile (name, subject, email)
- View list of all students

### Student
- Login using auto-generated ID and roll number as password
- View personal details
- View marks with calculated grades (A+, A, B, C, D, E, F)
- View subject-wise attendance percentage

## Auto-Generated Student IDs

Student IDs follow the format: `[CollegeCode][SessionStartYY][SessionEndYY][RollNo]`

Example: `AC212401`
- `AC` — College Code (Alpha College)
- `21` — Session start year (2021)
- `24` — Session end year (2024)
- `01` — Roll number within that session

Roll numbers auto-increment per session — if session 2021-2024 already has 10 students, the next one added gets roll `11`.

Student login password is their roll number.

## Tech Stack

- **Backend:** Core Java
- **Database:** MariaDB (via JDBC)
- **Architecture:** DAO (Data Access Object) pattern
- **Frontend:** Console-based (HTML/CSS interface planned)

## Database Schema

- `users` — login credentials and roles (admin, faculty, student)
- `students` — student details linked to users
- `faculty` — faculty details linked to users
- `subjects` — subjects per course and semester
- `attendance` — per-subject per-day attendance records
- `marks` — subject-wise marks and grades

## Setup Instructions

1. **Database setup**
   - Install MariaDB
   - Run the provided SQL script (`college_erp.sql`) to create the database, tables, and dummy data

2. **Configure JDBC connection**
   - Open `src/util/DBConnection.java`
   - Update `USER` and `PASSWORD` with your MariaDB credentials

3. **Add MariaDB JDBC driver**
   - Download `mariadb-java-client-x.x.x.jar`
   - Add it to your project's classpath/libraries

4. **Run the application**
   - Compile and run `src/main/LoginMain.java`

## Default Login Credentials

| Role    | Username   | Password |
|---------|-----------|----------|
| Admin   | admin     | admin123 |
| Faculty | faculty   | fac123   |
| Student | AC212401  | 01       |

## Project Structure

CollegeERP/

├── src/
│   ├── main/
│   │   ├── LoginMain.java
│   │   ├── AdminMain.java
│   │   └── FacultyMain.java
│   ├── dao/
│   │   ├── UserDAO.java
│   │   ├── StudentDAO.java
│   │   ├── FacultyDAO.java
│   │   ├── SubjectDAO.java
│   │   ├── AttendanceDAO.java
│   │   └── MarksDAO.java
│   ├── model/
│   │   ├── User.java
│   │   └── Student.java
│   └── util/
│       └── DBConnection.java
└── sql/
	└── college_erp.sql
	
	
## Future Enhancements

- Web-based UI (HTML/CSS/JS frontend)
- Faculty ability to enter marks/attendance for their own subjects only
- Password hashing for security
- Export reports to PDF/Excel