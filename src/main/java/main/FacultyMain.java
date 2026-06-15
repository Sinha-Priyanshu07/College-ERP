// src/main/FacultyMain.java
package main;

import java.util.List;
import java.util.Scanner;

import dao.FacultyDAO;
import dao.StudentDAO;
import model.Student;

public class FacultyMain {

	public static void start(Scanner sc, int userId) {
		FacultyDAO facultyDAO = new FacultyDAO();
		StudentDAO studentDAO = new StudentDAO();

		String[] info = facultyDAO.getFacultyByUserId(userId);
		if (info != null) {
			System.out.println("\n--- Your Profile ---");
			System.out.println("Name    : " + info[0]);
			System.out.println("Subject : " + info[1]);
			System.out.println("Email   : " + info[2]);
		}

		boolean running = true;
		while (running) {
			System.out.println("\n===== FACULTY DASHBOARD =====");
			System.out.println("1. View All Students");
			System.out.println("2. Logout");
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
				List<Student> students = studentDAO.getAllStudents();
				if (students.isEmpty()) {
					System.out.println("No students found.");
				} else {
					System.out.printf("%-12s %-20s %-8s %-22s %-5s %-12s%n", "ID", "Name", "Course", "Branch", "Sem",
							"Session");
					System.out.println(
							"--------------------------------------------------------------------------------");
					for (Student s : students) {
						System.out.printf("%-12s %-20s %-8s %-22s %-5d %-12s%n", s.getGeneratedId(), s.getName(),
								s.getCourse(), s.getBranch(), s.getSemester(),
								s.getSessionStart() + "-" + s.getSessionEnd());
					}
				}
				break;
			case 2:
				System.out.println("Logging out...");
				running = false;
				break;
			default:
				System.out.println("Invalid choice. Try again.");
			}
		}
	}
}