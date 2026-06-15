package dao;

import util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SubjectDAO {

    public List<int[]> getSubjectIdsAndNames(String course, int semester, List<String> namesOut) {
        List<int[]> ids = new ArrayList<>();
        String query = "SELECT subject_id, subject_name FROM subjects WHERE course = ? AND semester = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {

            ps.setString(1, course);
            ps.setInt(2, semester);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                ids.add(new int[]{rs.getInt("subject_id")});
                namesOut.add(rs.getString("subject_name"));
            }

        } catch (SQLException e) {
            System.out.println("Error fetching subjects: " + e.getMessage());
        }
        return ids;
    }

    public String getSubjectName(int subjectId) {
        String query = "SELECT subject_name FROM subjects WHERE subject_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {

            ps.setInt(1, subjectId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getString("subject_name");

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
        return null;
    }

    // Get subject_id and semester for a given subject name (faculty's subject)
    public List<int[]> getSubjectInfoByName(String subjectName, List<String> coursesOut) {
        List<int[]> result = new ArrayList<>();
        String query = "SELECT subject_id, course, semester FROM subjects WHERE subject_name = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {

            ps.setString(1, subjectName);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                result.add(new int[]{rs.getInt("subject_id"), rs.getInt("semester")});
                coursesOut.add(rs.getString("course"));
            }

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
        return result;
    }
    
    public List<Object[]> getAllSubjects() {
        List<Object[]> list = new ArrayList<>();
        String query = "SELECT subject_id, subject_name, course, semester FROM subjects ORDER BY course, semester, subject_name";

        try (Connection con = util.DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(new Object[]{
                    rs.getInt("subject_id"),
                    rs.getString("subject_name"),
                    rs.getString("course"),
                    rs.getInt("semester")
                });
            }

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
        return list;
    }

    public boolean addSubject(String name, String course, int semester) {
        String query = "INSERT INTO subjects (subject_name, course, semester) VALUES (?, ?, ?)";

        try (Connection con = util.DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {

            ps.setString(1, name);
            ps.setString(2, course);
            ps.setInt(3, semester);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error adding subject: " + e.getMessage());
            return false;
        }
    }

    public boolean updateSubject(int subjectId, String name, String course, int semester) {
        String query = "UPDATE subjects SET subject_name = ?, course = ?, semester = ? WHERE subject_id = ?";

        try (Connection con = util.DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {

            ps.setString(1, name);
            ps.setString(2, course);
            ps.setInt(3, semester);
            ps.setInt(4, subjectId);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error updating subject: " + e.getMessage());
            return false;
        }
    }

    public boolean deleteSubject(int subjectId) {
        String query = "DELETE FROM subjects WHERE subject_id = ?";

        try (Connection con = util.DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {

            ps.setInt(1, subjectId);
            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.out.println("Error deleting subject (may have attendance/marks records): " + e.getMessage());
            return false;
        }
    }

    public Object[] getSubjectById(int subjectId) {
        String query = "SELECT subject_id, subject_name, course, semester FROM subjects WHERE subject_id = ?";

        try (Connection con = util.DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {

            ps.setInt(1, subjectId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new Object[]{rs.getInt("subject_id"), rs.getString("subject_name"), rs.getString("course"), rs.getInt("semester")};
            }

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
        return null;
    }
}