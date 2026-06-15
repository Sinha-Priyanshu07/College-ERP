// src/dao/FacultyDAO.java
package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import util.DBConnection;

public class FacultyDAO {

	public String[] getFacultyByUserId(int userId) {
		String query = "SELECT name, subject, email FROM faculty WHERE user_id = ?";

		try (Connection con = DBConnection.getConnection(); PreparedStatement ps = con.prepareStatement(query)) {

			ps.setInt(1, userId);
			ResultSet rs = ps.executeQuery();

			if (rs.next()) {
				return new String[] { rs.getString("name"), rs.getString("subject"), rs.getString("email") };
			}

		} catch (SQLException e) {
			System.out.println("Error fetching faculty: " + e.getMessage());
		}
		return null;
	}
	
	public int getTotalFacultyCount() {
	    String query = "SELECT COUNT(*) AS total FROM faculty";
	    try (Connection con = util.DBConnection.getConnection();
	         PreparedStatement ps = con.prepareStatement(query);
	         ResultSet rs = ps.executeQuery()) {
	        if (rs.next()) return rs.getInt("total");
	    } catch (SQLException e) {
	        System.out.println("Error: " + e.getMessage());
	    }
	    return 0;
	}
	
	public List<Object[]> getAllFaculty() {
	    List<Object[]> list = new ArrayList<>();
	    String query = "SELECT f.faculty_id, f.name, f.subject, f.email, f.user_id, u.username " +
	                    "FROM faculty f JOIN users u ON f.user_id = u.user_id ORDER BY f.name";

	    try (Connection con = util.DBConnection.getConnection();
	         PreparedStatement ps = con.prepareStatement(query);
	         ResultSet rs = ps.executeQuery()) {

	        while (rs.next()) {
	            list.add(new Object[]{
	                rs.getInt("faculty_id"),
	                rs.getString("name"),
	                rs.getString("subject"),
	                rs.getString("email"),
	                rs.getInt("user_id"),
	                rs.getString("username")
	            });
	        }

	    } catch (SQLException e) {
	        System.out.println("Error: " + e.getMessage());
	    }
	    return list;
	}

	public Object[] getFacultyById(int facultyId) {
	    String query = "SELECT f.faculty_id, f.name, f.subject, f.email, f.user_id, u.username " +
	                    "FROM faculty f JOIN users u ON f.user_id = u.user_id WHERE f.faculty_id = ?";

	    try (Connection con = util.DBConnection.getConnection();
	         PreparedStatement ps = con.prepareStatement(query)) {

	        ps.setInt(1, facultyId);
	        ResultSet rs = ps.executeQuery();
	        if (rs.next()) {
	            return new Object[]{
	                rs.getInt("faculty_id"), rs.getString("name"), rs.getString("subject"),
	                rs.getString("email"), rs.getInt("user_id"), rs.getString("username")
	            };
	        }

	    } catch (SQLException e) {
	        System.out.println("Error: " + e.getMessage());
	    }
	    return null;
	}

	// Add faculty: creates both users and faculty rows
	public boolean addFaculty(String name, String subject, String email, String username, String password) {
	    Connection con = null;
	    try {
	        con = util.DBConnection.getConnection();
	        con.setAutoCommit(false);

	        String userQuery = "INSERT INTO users (username, password, role) VALUES (?, ?, 'faculty')";
	        PreparedStatement userPs = con.prepareStatement(userQuery, Statement.RETURN_GENERATED_KEYS);
	        userPs.setString(1, username);
	        userPs.setString(2, password);
	        userPs.executeUpdate();

	        ResultSet keys = userPs.getGeneratedKeys();
	        int userId = -1;
	        if (keys.next()) userId = keys.getInt(1);

	        String facQuery = "INSERT INTO faculty (name, subject, email, user_id) VALUES (?, ?, ?, ?)";
	        PreparedStatement facPs = con.prepareStatement(facQuery);
	        facPs.setString(1, name);
	        facPs.setString(2, subject);
	        facPs.setString(3, email);
	        facPs.setInt(4, userId);
	        facPs.executeUpdate();

	        con.commit();
	        return true;

	    } catch (SQLException e) {
	        try { if (con != null) con.rollback(); } catch (SQLException ex) {}
	        System.out.println("Error adding faculty: " + e.getMessage());
	        return false;
	    } finally {
	        try { if (con != null) { con.setAutoCommit(true); con.close(); } } catch (SQLException e) {}
	    }
	}

	public boolean updateFaculty(int facultyId, String name, String subject, String email) {
	    String query = "UPDATE faculty SET name = ?, subject = ?, email = ? WHERE faculty_id = ?";

	    try (Connection con = util.DBConnection.getConnection();
	         PreparedStatement ps = con.prepareStatement(query)) {

	        ps.setString(1, name);
	        ps.setString(2, subject);
	        ps.setString(3, email);
	        ps.setInt(4, facultyId);
	        return ps.executeUpdate() > 0;

	    } catch (SQLException e) {
	        System.out.println("Error updating faculty: " + e.getMessage());
	        return false;
	    }
	}

	// Delete faculty and linked user
	public boolean deleteFaculty(int facultyId) {
	    Connection con = null;
	    try {
	        con = util.DBConnection.getConnection();
	        con.setAutoCommit(false);

	        String findQuery = "SELECT user_id FROM faculty WHERE faculty_id = ?";
	        PreparedStatement findPs = con.prepareStatement(findQuery);
	        findPs.setInt(1, facultyId);
	        ResultSet rs = findPs.executeQuery();

	        int userId = -1;
	        if (rs.next()) userId = rs.getInt("user_id");
	        else { con.rollback(); return false; }

	        PreparedStatement delFacPs = con.prepareStatement("DELETE FROM faculty WHERE faculty_id = ?");
	        delFacPs.setInt(1, facultyId);
	        delFacPs.executeUpdate();

	        PreparedStatement delUserPs = con.prepareStatement("DELETE FROM users WHERE user_id = ?");
	        delUserPs.setInt(1, userId);
	        delUserPs.executeUpdate();

	        con.commit();
	        return true;

	    } catch (SQLException e) {
	        try { if (con != null) con.rollback(); } catch (SQLException ex) {}
	        System.out.println("Error deleting faculty: " + e.getMessage());
	        return false;
	    } finally {
	        try { if (con != null) { con.setAutoCommit(true); con.close(); } } catch (SQLException e) {}
	    }
	}

	public boolean usernameExists(String username) {
	    String query = "SELECT 1 FROM users WHERE username = ?";
	    try (Connection con = util.DBConnection.getConnection();
	         PreparedStatement ps = con.prepareStatement(query)) {
	        ps.setString(1, username);
	        return ps.executeQuery().next();
	    } catch (SQLException e) {
	        System.out.println("Error: " + e.getMessage());
	    }
	    return false;
	}
}