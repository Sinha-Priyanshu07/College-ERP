// src/main/AdminMain.java
package main;

import java.util.List;
import java.util.Scanner;

import dao.StudentDAO;
import model.Student;

public class AdminMain {

	public static void start(Scanner sc) {
		StudentDAO studentDAO = new StudentDAO();
		boolean running = true;

		while (running) {
			System.out.println("\n===== ADMIN DASHBOARD =====");
			System.out.println("1. Add Student");
			System.out.println("2. View All Students");
			System.out.println("3. View Students by Session");
			System.out.println("4. Update Student");
			System.out.println("5. Delete Student");
			System.out.println("6. Mark Attendance");
			System.out.println("7. Enter Marks");
			System.out.println("8. Logout");
			System.out.print("Enter choice: ");

			int choice;
			try {
				choice = Integer.parseInt(sc.nextLine().trim());
			} catch (NumberFormatException e) {
				System.out.println("Invalid input. Enter a number.");
				continue;
			}

			switch (choice) {
			case 1:
				addStudent(sc, studentDAO);
				break;
			case 2:
				viewAllStudents(studentDAO);
				break;
			case 3:
				viewStudentsBySession(sc, studentDAO);
				break;
			case 4:
				updateStudent(sc, studentDAO);
				break;
			case 5:
				deleteStudent(sc, studentDAO);
				break;
			case 6:
				markAttendance(sc, studentDAO);
				break;
			case 7:
				enterMarks(sc, studentDAO);
				break;
			case 8:
				System.out.println("Logging out...");
				running = false;
				break;
			default:
				System.out.println("Invalid choice. Try again.");
			}
		}
	}

	// ─────────────────────────────────────────
	private static void addStudent(Scanner sc, StudentDAO dao) {
		System.out.print("Name: ");
		String name = readNonEmpty(sc, "Name: ");

		System.out.print("College Code (e.g. AC): ");
		String collegeCode = readNonEmpty(sc, "College Code (e.g. AC): ");

		int sessionStart = readIntInRange(sc, "Session Start Year (e.g. 2021): ", 2000, 2100);
		int sessionEnd = readIntInRange(sc, "Session End Year (e.g. 2024): ", sessionStart + 1, sessionStart + 6);

		String course = readNonEmpty(sc, "Course (e.g. BCA, MCA): ").toUpperCase();
		String branch = readNonEmpty(sc, "Branch (e.g. Computer Science): ");

		int semester = readIntInRange(sc, "Semester (1-8): ", 1, 8);

		boolean success = dao.addStudent(name, collegeCode, sessionStart, sessionEnd, course, branch, semester);

		if (!success) {
			System.out.println("❌ Failed to add student.");
		}
	}

	// ─────────────────────────────────────────
	private static void viewAllStudents(StudentDAO dao) {
		System.out.println("\n--- All Students ---");
		List<Student> students = dao.getAllStudents();

		if (students.isEmpty()) {
			System.out.println("No students found.");
			return;
		}

		printTable(students);
	}

	// ─────────────────────────────────────────
	private static void viewStudentsBySession(Scanner sc, StudentDAO dao) {
		System.out.println("\n--- View Students by Session ---");
		int sessionStart = readInt(sc, "Session Start Year (e.g. 2021): ");
		int sessionEnd = readInt(sc, "Session End Year (e.g. 2024): ");

		List<Student> students = dao.getStudentsBySession(sessionStart, sessionEnd);

		if (students.isEmpty()) {
			System.out.println("No students found for this session.");
			return;
		}

		printTable(students);
	}

	// ─────────────────────────────────────────
	private static void updateStudent(Scanner sc, StudentDAO dao) {
		System.out.println("\n--- Update Student ---");
		System.out.print("Enter Student ID (e.g. AC212401): ");
		String generatedId = sc.nextLine().trim().toUpperCase();

		Student existing = dao.getStudentByGeneratedId(generatedId);
		if (existing == null) {
			System.out.println("❌ Student not found.");
			return;
		}

		System.out.println("Current details: " + existing);
		System.out.println("Enter new values (leave blank to keep current):");

		System.out.print("Name [" + existing.getName() + "]: ");
		String name = sc.nextLine().trim();
		if (name.isEmpty()) {
			name = existing.getName();
		}

		System.out.print("Course [" + existing.getCourse() + "]: ");
		String course = sc.nextLine().trim();
		if (course.isEmpty()) {
			course = existing.getCourse();
		}

		System.out.print("Branch [" + existing.getBranch() + "]: ");
		String branch = sc.nextLine().trim();
		if (branch.isEmpty()) {
			branch = existing.getBranch();
		}

		System.out.print("Semester [" + existing.getSemester() + "]: ");
		String semInput = sc.nextLine().trim();
		int semester = semInput.isEmpty() ? existing.getSemester() : Integer.parseInt(semInput);

		boolean success = dao.updateStudent(generatedId, name, course, branch, semester);

		if (success) {
			System.out.println("✅ Student updated successfully.");
		} else {
			System.out.println("❌ Failed to update student.");
		}
	}

	private static void markAttendance(Scanner sc, StudentDAO studentDAO) {
		System.out.println("\n--- Mark Attendance ---");
		System.out.print("Enter Student ID (e.g. AC212401): ");
		String generatedId = sc.nextLine().trim().toUpperCase();

		Student student = studentDAO.getStudentByGeneratedId(generatedId);
		if (student == null) {
			System.out.println("❌ Student not found.");
			return;
		}

		dao.SubjectDAO subjectDAO = new dao.SubjectDAO();
		java.util.List<String> names = new java.util.ArrayList<>();
		java.util.List<int[]> ids = subjectDAO.getSubjectIdsAndNames(student.getCourse(), student.getSemester(), names);

		if (ids.isEmpty()) {
			System.out.println("No subjects found for this course/semester.");
			return;
		}

		System.out.println("Subjects:");
		for (int i = 0; i < names.size(); i++) {
			System.out.println((i + 1) + ". " + names.get(i));
		}

		int subIndex = readInt(sc, "Select subject number: ") - 1;
		if (subIndex < 0 || subIndex >= ids.size()) {
			System.out.println("Invalid selection.");
			return;
		}
		int subjectId = ids.get(subIndex)[0];

		String date = readDate(sc, "Date (YYYY-MM-DD): ");

		System.out.print("Status (P/A): ");
		String statusStr = sc.nextLine().trim().toUpperCase();
		if (!statusStr.equals("P") && !statusStr.equals("A")) {
			System.out.println("Invalid status. Use P or A.");
			return;
		}

		dao.AttendanceDAO attendanceDAO = new dao.AttendanceDAO();
		boolean success = attendanceDAO.markAttendance(student.getStudentId(), subjectId, date, statusStr.charAt(0));
		System.out.println(success ? "✅ Attendance marked." : "❌ Failed to mark attendance.");
	}

	private static void enterMarks(Scanner sc, StudentDAO studentDAO) {
		System.out.println("\n--- Enter Marks ---");
		System.out.print("Enter Student ID (e.g. AC212401): ");
		String generatedId = sc.nextLine().trim().toUpperCase();

		Student student = studentDAO.getStudentByGeneratedId(generatedId);
		if (student == null) {
			System.out.println("❌ Student not found.");
			return;
		}

		dao.SubjectDAO subjectDAO = new dao.SubjectDAO();
		java.util.List<String> names = new java.util.ArrayList<>();
		java.util.List<int[]> ids = subjectDAO.getSubjectIdsAndNames(student.getCourse(), student.getSemester(), names);

		if (ids.isEmpty()) {
			System.out.println("No subjects found for this course/semester.");
			return;
		}

		System.out.println("Subjects:");
		for (int i = 0; i < names.size(); i++) {
			System.out.println((i + 1) + ". " + names.get(i));
		}

		int subIndex = readInt(sc, "Select subject number: ") - 1;
		if (subIndex < 0 || subIndex >= ids.size()) {
			System.out.println("Invalid selection.");
			return;
		}
		int subjectId = ids.get(subIndex)[0];

		int total = readIntInRange(sc, "Total Marks (e.g. 100): ", 1, 1000);
		int obtained = readNonNegativeInt(sc, "Marks Obtained: ");
		if (obtained > total) {
			System.out.println("❌ Marks obtained cannot exceed total.");
			return;
		}

		dao.MarksDAO marksDAO = new dao.MarksDAO();
		boolean success = marksDAO.enterMarks(student.getStudentId(), subjectId, obtained, total);
		System.out.println(success ? "✅ Marks entered." : "❌ Failed to enter marks.");
	}

	// ─────────────────────────────────────────
	private static void deleteStudent(Scanner sc, StudentDAO dao) {
		System.out.println("\n--- Delete Student ---");
		System.out.print("Enter Student ID (e.g. AC212401): ");
		String generatedId = sc.nextLine().trim().toUpperCase();

		Student existing = dao.getStudentByGeneratedId(generatedId);
		if (existing == null) {
			System.out.println("❌ Student not found.");
			return;
		}

		System.out.println("Student found: " + existing);
		System.out.print("Are you sure you want to delete this student? (yes/no): ");
		String confirm = sc.nextLine().trim().toLowerCase();

		if (confirm.equals("yes")) {
			boolean success = dao.deleteStudent(generatedId);
			if (success) {
				System.out.println("✅ Student deleted successfully.");
			} else {
				System.out.println("❌ Failed to delete student.");
			}
		} else {
			System.out.println("Cancelled.");
		}
	}

	// ─────────────────────────────────────────
	// Helpers
	// ─────────────────────────────────────────
	private static int readInt(Scanner sc, String prompt) {
		while (true) {
			System.out.print(prompt);
			try {
				return Integer.parseInt(sc.nextLine().trim());
			} catch (NumberFormatException e) {
				System.out.println("Invalid number. Try again.");
			}
		}
	}

	private static void printTable(List<Student> students) {
		System.out.printf("%-12s %-20s %-8s %-22s %-5s %-12s%n", "ID", "Name", "Course", "Branch", "Sem", "Session");
		System.out.println("--------------------------------------------------------------------------------");

		for (Student s : students) {
			System.out.printf("%-12s %-20s %-8s %-22s %-5d %-12s%n", s.getGeneratedId(), s.getName(), s.getCourse(),
					s.getBranch(), s.getSemester(), s.getSessionStart() + "-" + s.getSessionEnd());
		}
	}

	// Add these helper methods to AdminMain

	private static String readNonEmpty(Scanner sc, String prompt) {
		while (true) {
			System.out.print(prompt);
			String val = sc.nextLine().trim();
			if (!val.isEmpty()) {
				return val;
			}
			System.out.println("This field cannot be empty.");
		}
	}

	private static int readIntInRange(Scanner sc, String prompt, int min, int max) {
		while (true) {
			int val = readInt(sc, prompt);
			if (val >= min && val <= max) {
				return val;
			}
			System.out.println("Enter a value between " + min + " and " + max + ".");
		}
	}

	private static String readDate(Scanner sc, String prompt) {
		while (true) {
			System.out.print(prompt);
			String date = sc.nextLine().trim();
			if (date.matches("\\d{4}-\\d{2}-\\d{2}")) {
				return date;
			}
			System.out.println("Invalid format. Use YYYY-MM-DD.");
		}
	}

	private static int readNonNegativeInt(Scanner sc, String prompt) {
		while (true) {
			int val = readInt(sc, prompt);
			if (val >= 0) {
				return val;
			}
			System.out.println("Value cannot be negative.");
		}
	}
}