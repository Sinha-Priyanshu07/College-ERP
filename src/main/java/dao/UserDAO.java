// src/dao/UserDAO.java
package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

import model.Student;
import model.User;
import util.DBConnection;

public class UserDAO {

	// ─────────────────────────────────────────
	// LOGIN — returns User if credentials match
	// ─────────────────────────────────────────
	public User login(String username, String password) {
		User user = null;
		String query = "SELECT * FROM users WHERE username = ? AND password = ?";

		try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(query)) {

			ps.setString(1, username);
			ps.setString(2, password);

			ResultSet rs = ps.executeQuery();

			if (rs.next()) {
				user = new User(rs.getInt("user_id"), rs.getString("username"), rs.getString("password"),
						rs.getString("role"));
			}

		} catch (SQLException e) {
			System.out.println("Login error: " + e.getMessage());
		}

		return user;
	}

	// ─────────────────────────────────────────────────────────
	// GET STUDENT BY USER ID — called after student login
	// ─────────────────────────────────────────────────────────
	public Student getStudentByUserId(int userId) {
		Student student = null;
		String query = "SELECT * FROM students WHERE user_id = ?";

		try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(query)) {

			ps.setInt(1, userId);
			ResultSet rs = ps.executeQuery();

			if (rs.next()) {
				student = new Student(rs.getInt("student_id"), rs.getString("name"), rs.getString("generated_id"),
						rs.getString("course"), rs.getString("branch"), rs.getInt("semester"),
						rs.getString("college_code"), rs.getInt("session_start"), rs.getInt("session_end"),
						rs.getString("roll_no"));
			}

		} catch (SQLException e) {
			System.out.println("Error fetching student: " + e.getMessage());
		}

		return student;
	}

	// ─────────────────────────────────────────────────────────
	// CREATE USER — called by admin when adding a new student
	// returns the generated user_id, or -1 if failed
	// ─────────────────────────────────────────────────────────
	public int createUser(String username, String password, String role) {
		int generatedId = -1;
		String query = "INSERT INTO users (username, password, role) VALUES (?, ?, ?)";

		try (Connection con = DBConnection.getConnection();
				PreparedStatement ps = con.prepareStatement(query, Statement.RETURN_GENERATED_KEYS)) {

			ps.setString(1, username); // student's generated ID e.g. AC212412
			ps.setString(2, password); // student's roll number e.g. 12
			ps.setString(3, role); // "student"

			int rows = ps.executeUpdate();

			if (rows > 0) {
				ResultSet keys = ps.getGeneratedKeys();
				if (keys.next()) {
					generatedId = keys.getInt(1);
				}
			}

		} catch (SQLException e) {
			System.out.println("Error creating user: " + e.getMessage());
		}

		return generatedId;
	}

	// ─────────────────────────────────────────────────────────
	// DELETE USER — called when admin removes a student
	// ─────────────────────────────────────────────────────────
	public boolean deleteUser(int userId) {
		String query = "DELETE FROM users WHERE user_id = ?";

		try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(query)) {

			ps.setInt(1, userId);
			int rows = ps.executeUpdate();
			return rows > 0;

		} catch (SQLException e) {
			System.out.println("Error deleting user: " + e.getMessage());
		}

		return false;
	}

	// ─────────────────────────────────────────────────────────
	// CHECK IF USERNAME EXISTS — prevent duplicate student IDs
	// ─────────────────────────────────────────────────────────
	public boolean usernameExists(String username) {
		String query = "SELECT user_id FROM users WHERE username = ?";

		try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(query)) {

			ps.setString(1, username);
			ResultSet rs = ps.executeQuery();
			return rs.next(); // true if found

		} catch (SQLException e) {
			System.out.println("Error checking username: " + e.getMessage());
		}

		return false;
	}
	
	public boolean changePassword(int userId, String newPassword) {
	    String query = "UPDATE users SET password = ? WHERE user_id = ?";

	    try (Connection con = DBConnection.getConnection();
	         PreparedStatement ps = con.prepareStatement(query)) {

	        ps.setString(1, newPassword);
	        ps.setInt(2, userId);
	        return ps.executeUpdate() > 0;

	    } catch (SQLException e) {
	        System.out.println("Error changing password: " + e.getMessage());
	        return false;
	    }
	}

	public boolean verifyPassword(int userId, String currentPassword) {
	    String query = "SELECT 1 FROM users WHERE user_id = ? AND password = ?";

	    try (Connection con = DBConnection.getConnection();
	         PreparedStatement ps = con.prepareStatement(query)) {

	        ps.setInt(1, userId);
	        ps.setString(2, currentPassword);
	        return ps.executeQuery().next();

	    } catch (SQLException e) {
	        System.out.println("Error: " + e.getMessage());
	        return false;
	    }
	}
}