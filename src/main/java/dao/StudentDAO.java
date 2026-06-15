package dao;

import model.Student;
import util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class StudentDAO {

    public boolean addStudent(String name, String collegeCode, int sessionStart, int sessionEnd,
                               String course, String branch, int semester) {

        Connection con = null;
        try {
            con = DBConnection.getConnection();
            con.setAutoCommit(false);

            String rollNo = getNextRollNo(con, collegeCode, sessionStart, sessionEnd);

            String startYY = String.valueOf(sessionStart).substring(2);
            String endYY   = String.valueOf(sessionEnd).substring(2);
            String generatedId = collegeCode.toUpperCase() + startYY + endYY + rollNo;

            String checkQuery = "SELECT 1 FROM students WHERE generated_id = ?";
            PreparedStatement checkPs = con.prepareStatement(checkQuery);
            checkPs.setString(1, generatedId);
            if (checkPs.executeQuery().next()) {
                System.out.println("❌ Generated ID " + generatedId + " already exists. Try again.");
                con.rollback();
                return false;
            }

            String userQuery = "INSERT INTO users (username, password, role) VALUES (?, ?, 'student')";
            PreparedStatement userPs = con.prepareStatement(userQuery, Statement.RETURN_GENERATED_KEYS);
            userPs.setString(1, generatedId);
            userPs.setString(2, rollNo);
            userPs.executeUpdate();

            ResultSet keys = userPs.getGeneratedKeys();
            int userId = -1;
            if (keys.next()) userId = keys.getInt(1);

            String studentQuery = "INSERT INTO students (name, college_code, session_start, session_end, " +
                                   "roll_no, generated_id, course, branch, semester, user_id) " +
                                   "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
            PreparedStatement stuPs = con.prepareStatement(studentQuery);
            stuPs.setString(1, name);
            stuPs.setString(2, collegeCode.toUpperCase());
            stuPs.setInt(3, sessionStart);
            stuPs.setInt(4, sessionEnd);
            stuPs.setString(5, rollNo);
            stuPs.setString(6, generatedId);
            stuPs.setString(7, course);
            stuPs.setString(8, branch);
            stuPs.setInt(9, semester);
            stuPs.setInt(10, userId);
            stuPs.executeUpdate();

            con.commit();
            System.out.println("✅ Student added! Generated ID: " + generatedId + " | Password: " + rollNo);
            return true;

        } catch (SQLException e) {
            try { if (con != null) con.rollback(); } catch (SQLException ex) {}
            System.out.println("Error adding student: " + e.getMessage());
            return false;
        } finally {
            try { if (con != null) { con.setAutoCommit(true); con.close(); } } catch (SQLException e) {}
        }
    }

    private String getNextRollNo(Connection con, String collegeCode, int sessionStart, int sessionEnd)
            throws SQLException {

        String query = "SELECT MAX(CAST(roll_no AS UNSIGNED)) AS max_roll FROM students " +
                        "WHERE college_code = ? AND session_start = ? AND session_end = ?";
        PreparedStatement ps = con.prepareStatement(query);
        ps.setString(1, collegeCode.toUpperCase());
        ps.setInt(2, sessionStart);
        ps.setInt(3, sessionEnd);

        ResultSet rs = ps.executeQuery();
        int nextRoll = 1;
        if (rs.next()) {
            int maxRoll = rs.getInt("max_roll");
            nextRoll = maxRoll + 1;
        }

        return String.format("%02d", nextRoll);
    }

    public List<Student> getAllStudents() {
        List<Student> list = new ArrayList<>();
        String query = "SELECT * FROM students ORDER BY session_start, course, CAST(roll_no AS UNSIGNED)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(mapRow(rs));
            }

        } catch (SQLException e) {
            System.out.println("Error fetching students: " + e.getMessage());
        }
        return list;
    }

    public List<Student> getStudentsBySession(int sessionStart, int sessionEnd) {
        List<Student> list = new ArrayList<>();
        String query = "SELECT * FROM students WHERE session_start = ? AND session_end = ? " +
                        "ORDER BY course, CAST(roll_no AS UNSIGNED)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {

            ps.setInt(1, sessionStart);
            ps.setInt(2, sessionEnd);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                list.add(mapRow(rs));
            }

        } catch (SQLException e) {
            System.out.println("Error fetching students: " + e.getMessage());
        }
        return list;
    }

    public Student getStudentByGeneratedId(String generatedId) {
        String query = "SELECT * FROM students WHERE generated_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {

            ps.setString(1, generatedId);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) return mapRow(rs);

        } catch (SQLException e) {
            System.out.println("Error fetching student: " + e.getMessage());
        }
        return null;
    }

    public boolean updateStudent(String generatedId, String name, String course,
                                  String branch, int semester) {

        String query = "UPDATE students SET name = ?, course = ?, branch = ?, semester = ? " +
                        "WHERE generated_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {

            ps.setString(1, name);
            ps.setString(2, course);
            ps.setString(3, branch);
            ps.setInt(4, semester);
            ps.setString(5, generatedId);

            int rows = ps.executeUpdate();
            return rows > 0;

        } catch (SQLException e) {
            System.out.println("Error updating student: " + e.getMessage());
            return false;
        }
    }

    public boolean deleteStudent(String generatedId) {
        Connection con = null;
        try {
            con = DBConnection.getConnection();
            con.setAutoCommit(false);

            String findQuery = "SELECT user_id FROM students WHERE generated_id = ?";
            PreparedStatement findPs = con.prepareStatement(findQuery);
            findPs.setString(1, generatedId);
            ResultSet rs = findPs.executeQuery();

            int userId = -1;
            if (rs.next()) userId = rs.getInt("user_id");
            else { con.rollback(); return false; }

            String delStudent = "DELETE FROM students WHERE generated_id = ?";
            PreparedStatement delStuPs = con.prepareStatement(delStudent);
            delStuPs.setString(1, generatedId);
            delStuPs.executeUpdate();

            String delUser = "DELETE FROM users WHERE user_id = ?";
            PreparedStatement delUserPs = con.prepareStatement(delUser);
            delUserPs.setInt(1, userId);
            delUserPs.executeUpdate();

            con.commit();
            return true;

        } catch (SQLException e) {
            try { if (con != null) con.rollback(); } catch (SQLException ex) {}
            System.out.println("Error deleting student: " + e.getMessage());
            return false;
        } finally {
            try { if (con != null) { con.setAutoCommit(true); con.close(); } } catch (SQLException e) {}
        }
    }

    public List<Student> getStudentsByCourseAndSemester(String course, int semester) {
        List<Student> list = new ArrayList<>();
        String query = "SELECT * FROM students WHERE course = ? AND semester = ? ORDER BY session_start, CAST(roll_no AS UNSIGNED)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {

            ps.setString(1, course);
            ps.setInt(2, semester);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                list.add(mapRow(rs));
            }

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
        return list;
    }

    public List<Student> getFilteredStudents(Integer sessionStart, Integer sessionEnd, String course) {
        List<Student> list = new ArrayList<>();
        StringBuilder query = new StringBuilder("SELECT * FROM students WHERE 1=1");

        if (sessionStart != null) query.append(" AND session_start = ?");
        if (sessionEnd != null) query.append(" AND session_end = ?");
        if (course != null && !course.isEmpty()) query.append(" AND course = ?");

        query.append(" ORDER BY session_start, course, CAST(roll_no AS UNSIGNED)");

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query.toString())) {

            int idx = 1;
            if (sessionStart != null) ps.setInt(idx++, sessionStart);
            if (sessionEnd != null) ps.setInt(idx++, sessionEnd);
            if (course != null && !course.isEmpty()) ps.setString(idx++, course);

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapRow(rs));
            }

        } catch (SQLException e) {
            System.out.println("Error fetching filtered students: " + e.getMessage());
        }
        return list;
    }

    public List<int[]> getDistinctSessions() {
        List<int[]> sessions = new ArrayList<>();
        String query = "SELECT DISTINCT session_start, session_end FROM students ORDER BY session_start";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                sessions.add(new int[]{rs.getInt("session_start"), rs.getInt("session_end")});
            }

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
        return sessions;
    }

    public List<String> getDistinctCourses() {
        List<String> courses = new ArrayList<>();
        String query = "SELECT DISTINCT course FROM students ORDER BY course";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query)) {

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                courses.add(rs.getString("course"));
            }

        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
        return courses;
    }

    private Student mapRow(ResultSet rs) throws SQLException {
        return new Student(
            rs.getInt("student_id"),
            rs.getString("name"),
            rs.getString("generated_id"),
            rs.getString("course"),
            rs.getString("branch"),
            rs.getInt("semester"),
            rs.getString("college_code"),
            rs.getInt("session_start"),
            rs.getInt("session_end"),
            rs.getString("roll_no")
        );
    }
    
    public int getTotalStudentCount() {
        String query = "SELECT COUNT(*) AS total FROM students";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) return rs.getInt("total");
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
        return 0;
    }

    // Returns list of [course, count]
    public List<Object[]> getStudentCountByCourse() {
        List<Object[]> result = new ArrayList<>();
        String query = "SELECT course, COUNT(*) AS cnt FROM students GROUP BY course ORDER BY course";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.add(new Object[]{rs.getString("course"), rs.getInt("cnt")});
            }
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
        return result;
    }
}