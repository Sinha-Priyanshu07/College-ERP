// src/dao/MarksDAO.java
package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import util.DBConnection;

public class MarksDAO {

	// Enter or update marks for a student in a subject
	public boolean enterMarks(int studentId, int subjectId, int marksObtained, int totalMarks) {
		String query = "INSERT INTO marks (student_id, subject_id, marks_obtained, total_marks) "
				+ "VALUES (?, ?, ?, ?) " + "ON DUPLICATE KEY UPDATE marks_obtained = ?, total_marks = ?";

		try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(query)) {

			ps.setInt(1, studentId);
			ps.setInt(2, subjectId);
			ps.setInt(3, marksObtained);
			ps.setInt(4, totalMarks);
			ps.setInt(5, marksObtained);
			ps.setInt(6, totalMarks);

			return ps.executeUpdate() > 0;

		} catch (SQLException e) {
			System.out.println("Error entering marks: " + e.getMessage());
			return false;
		}
	}

	// result row: [subjectName, marksObtained, totalMarks, grade]
	public List<String[]> getMarksForStudent(int studentId) {
		List<String[]> results = new ArrayList<>();
		String query = "SELECT s.subject_name, m.marks_obtained, m.total_marks "
				+ "FROM marks m JOIN subjects s ON m.subject_id = s.subject_id " + "WHERE m.student_id = ?";

		try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(query)) {

			ps.setInt(1, studentId);
			ResultSet rs = ps.executeQuery();

			while (rs.next()) {
				int obtained = rs.getInt("marks_obtained");
				int total = rs.getInt("total_marks");
				String grade = calculateGrade(obtained, total);

				results.add(new String[] { rs.getString("subject_name"), String.valueOf(obtained),
						String.valueOf(total), grade });
			}

		} catch (SQLException e) {
			System.out.println("Error: " + e.getMessage());
		}
		return results;
	}

	public static String calculateGrade(int obtained, int total) {
		double percent = (obtained * 100.0) / total;
		if (percent >= 90) {
			return "A+";
		}
		if (percent >= 80) {
			return "A";
		}
		if (percent >= 70) {
			return "B";
		}
		if (percent >= 60) {
			return "C";
		}
		if (percent >= 50) {
			return "D";
		}
		if (percent >= 40) {
			return "E";
		}
		return "F";
	}
}