// src/main/LoginMain.java
package main;

import java.util.Scanner;

import dao.UserDAO;
import model.Student;
import model.User;

public class LoginMain {

	public static void main(String[] args) {
		Scanner sc = new Scanner(System.in);
		UserDAO userDAO = new UserDAO();

		System.out.println("=============================");
		System.out.println("   COLLEGE ERP SYSTEM LOGIN  ");
		System.out.println("=============================");

		System.out.print("Enter Username: ");
		String username = sc.nextLine().trim();

		System.out.print("Enter Password: ");
		String password = sc.nextLine().trim();

		User user = userDAO.login(username, password);

		if (user == null) {
			System.out.println("\n❌ Invalid credentials. Access denied.");
		} else {
			switch (user.getRole()) {
			case "admin":
				System.out.println("\n✅ Login successful! Welcome, " + user.getUsername());
				AdminMain.start(sc);
				break;

			case "faculty":
				System.out.println("\n✅ Login successful! Welcome, " + user.getUsername());
				System.out.println("\n👩‍🏫 Faculty Dashboard");
				System.out.println("(Faculty features coming in a later phase)");
				break;

			case "student":
				Student student = userDAO.getStudentByUserId(user.getUserId());
				if (student != null) {
					String firstName = student.getName().split(" ")[0];
					System.out.println("\n✅ Login successful! Welcome, " + firstName);
					System.out.println("\n🎓 Student Dashboard");
					System.out.println("--- Your Details ---");
					System.out.println(student);

					// Marks
					dao.MarksDAO marksDAO = new dao.MarksDAO();
					java.util.List<String[]> marksList = marksDAO.getMarksForStudent(student.getStudentId());
					System.out.println("\n--- Your Marks ---");
					if (marksList.isEmpty()) {
						System.out.println("No marks entered yet.");
					} else {
						System.out.printf("%-25s %-10s %-10s %-6s%n", "Subject", "Obtained", "Total", "Grade");
						for (String[] row : marksList) {
							System.out.printf("%-25s %-10s %-10s %-6s%n", row[0], row[1], row[2], row[3]);
						}
					}

					// Attendance
					dao.AttendanceDAO attendanceDAO = new dao.AttendanceDAO();
					dao.SubjectDAO subjectDAO = new dao.SubjectDAO();
					java.util.List<Integer> subIds = attendanceDAO.getSubjectIdsWithAttendance(student.getStudentId());
					System.out.println("\n--- Your Attendance ---");
					if (subIds.isEmpty()) {
						System.out.println("No attendance recorded yet.");
					} else {
						for (int subId : subIds) {
							String subName = subjectDAO.getSubjectName(subId);
							double percent = attendanceDAO.getAttendancePercent(student.getStudentId(), subId);
							System.out.printf("%-25s : %.2f%%%n", subName, percent);
						}
					}
				} else {
					System.out.println("Student record not found.");
				}
				break;

			default:
				System.out.println("Unknown role.");
			}
		}

		sc.close();
	}
}