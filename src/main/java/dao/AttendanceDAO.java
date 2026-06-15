// src/dao/AttendanceDAO.java
package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import util.DBConnection;

public class AttendanceDAO {

	// Mark attendance (insert or update if already marked for that date+subject)
	public boolean markAttendance(int studentId, int subjectId, String date, char status) {
		String query = "INSERT INTO attendance (student_id, subject_id, att_date, status) " + "VALUES (?, ?, ?, ?) "
				+ "ON DUPLICATE KEY UPDATE status = ?";

		try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(query)) {

			ps.setInt(1, studentId);
			ps.setInt(2, subjectId);
			ps.setString(3, date);
			ps.setString(4, String.valueOf(status));
			ps.setString(5, String.valueOf(status));

			return ps.executeUpdate() > 0;

		} catch (SQLException e) {
			System.out.println("Error marking attendance: " + e.getMessage());
			return false;
		}
	}

	// Get attendance % for a student in a subject
	public double getAttendancePercent(int studentId, int subjectId) {
		String query = "SELECT " + "SUM(CASE WHEN status='P' THEN 1 ELSE 0 END) AS present, " + "COUNT(*) AS total "
				+ "FROM attendance WHERE student_id = ? AND subject_id = ?";

		try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(query)) {

			ps.setInt(1, studentId);
			ps.setInt(2, subjectId);
			ResultSet rs = ps.executeQuery();

			if (rs.next()) {
				int total = rs.getInt("total");
				if (total == 0) {
					return -1; // no records yet
				}
				int present = rs.getInt("present");
				return (present * 100.0) / total;
			}

		} catch (SQLException e) {
			System.out.println("Error: " + e.getMessage());
		}
		return -1;
	}

	// Get all subject IDs a student has attendance recorded for (for student
	// dashboard)
	public List<Integer> getSubjectIdsWithAttendance(int studentId) {
		List<Integer> ids = new ArrayList<>();
		String query = "SELECT DISTINCT subject_id FROM attendance WHERE student_id = ?";

		try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(query)) {

			ps.setInt(1, studentId);
			ResultSet rs = ps.executeQuery();
			while (rs.next()) {
				ids.add(rs.getInt("subject_id"));
			}

		} catch (SQLException e) {
			System.out.println("Error: " + e.getMessage());
		}
		return ids;
	}
	
	// Check if attendance already exists for this student+subject+date
	public boolean attendanceExists(int studentId, int subjectId, String date) {
	    String query = "SELECT 1 FROM attendance WHERE student_id = ? AND subject_id = ? AND att_date = ?";

	    try (Connection con = util.DBConnection.getConnection();
	         PreparedStatement ps = con.prepareStatement(query)) {

	        ps.setInt(1, studentId);
	        ps.setInt(2, subjectId);
	        ps.setString(3, date);
	        ResultSet rs = ps.executeQuery();
	        return rs.next();

	    } catch (SQLException e) {
	        System.out.println("Error: " + e.getMessage());
	    }
	    return false;
	}

	// Insert-only attendance (no update) - for faculty
	public boolean markAttendanceOnce(int studentId, int subjectId, String date, char status) {
	    String query = "INSERT INTO attendance (student_id, subject_id, att_date, status) VALUES (?, ?, ?, ?)";

	    try (Connection con = util.DBConnection.getConnection();
	         PreparedStatement ps = con.prepareStatement(query)) {

	        ps.setInt(1, studentId);
	        ps.setInt(2, subjectId);
	        ps.setString(3, date);
	        ps.setString(4, String.valueOf(status));

	        return ps.executeUpdate() > 0;

	    } catch (SQLException e) {
	        System.out.println("Error marking attendance: " + e.getMessage());
	        return false;
	    }
	}
	
	// Get attendance history for a specific subject, joined with student names
	public List<String[]> getAttendanceHistoryBySubject(int subjectId) {
	    List<String[]> history = new ArrayList<>();
	    String query = "SELECT s.generated_id, s.name, a.att_date, a.status " +
	                    "FROM attendance a JOIN students s ON a.student_id = s.student_id " +
	                    "WHERE a.subject_id = ? " +
	                    "ORDER BY a.att_date DESC, s.generated_id";

	    try (Connection con = util.DBConnection.getConnection();
	         PreparedStatement ps = con.prepareStatement(query)) {

	        ps.setInt(1, subjectId);
	        ResultSet rs = ps.executeQuery();

	        while (rs.next()) {
	            history.add(new String[]{
	                rs.getString("generated_id"),
	                rs.getString("name"),
	                rs.getDate("att_date").toString(),
	                rs.getString("status")
	            });
	        }

	    } catch (SQLException e) {
	        System.out.println("Error fetching attendance history: " + e.getMessage());
	    }
	    return history;
	}
	
	// Get attendance history for a subject, optionally filtered by exact date or month
	public List<String[]> getAttendanceHistoryBySubject(int subjectId, String exactDate, String month) {
	    List<String[]> history = new ArrayList<>();
	    StringBuilder query = new StringBuilder(
	        "SELECT s.generated_id, s.name, a.att_date, a.status " +
	        "FROM attendance a JOIN students s ON a.student_id = s.student_id " +
	        "WHERE a.subject_id = ?"
	    );

	    if (exactDate != null && !exactDate.isEmpty()) {
	        query.append(" AND a.att_date = ?");
	    } else if (month != null && !month.isEmpty()) {
	        query.append(" AND DATE_FORMAT(a.att_date, '%Y-%m') = ?");
	    }

	    query.append(" ORDER BY a.att_date DESC, s.generated_id");

	    try (Connection con = util.DBConnection.getConnection();
	         PreparedStatement ps = con.prepareStatement(query.toString())) {

	        ps.setInt(1, subjectId);
	        if (exactDate != null && !exactDate.isEmpty()) {
	            ps.setString(2, exactDate);
	        } else if (month != null && !month.isEmpty()) {
	            ps.setString(2, month);
	        }

	        ResultSet rs = ps.executeQuery();
	        while (rs.next()) {
	            history.add(new String[]{
	                rs.getString("generated_id"),
	                rs.getString("name"),
	                rs.getDate("att_date").toString(),
	                rs.getString("status")
	            });
	        }

	    } catch (SQLException e) {
	        System.out.println("Error fetching attendance history: " + e.getMessage());
	    }
	    return history;
	}
}