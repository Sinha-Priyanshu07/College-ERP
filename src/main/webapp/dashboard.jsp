<%@ page contentType="text/html;charset=UTF-8" %>
<%@ page import="model.Student, java.util.List" %>
<!DOCTYPE html>
<html>
<head>
    <title>Admin Dashboard</title>
    <link rel="stylesheet" href="../css/style.css">
</head>
<body>

<div class="navbar">
    <h2>🔧 Admin Dashboard</h2>
    <a href="../logout" class="logout-btn">Logout</a>
</div>

<div class="container">

    <!-- Action Cards -->
    <div class="card">
        <h3>➕ Add Student</h3>
        <p>Create a new student record with auto-generated ID.</p>
        <a href="addStudent" class="action-btn">Go to Add Student</a>
    </div>

    <div class="card">
        <h3>📋 Mark Attendance</h3>
        <p>Mark daily attendance for a student per subject.</p>
        <a href="markAttendance" class="action-btn">Go to Attendance</a>
    </div>

    <div class="card">
        <h3>📊 Enter Marks</h3>
        <p>Enter or update marks for a student per subject.</p>
        <a href="enterMarks" class="action-btn">Go to Marks</a>
    </div>

    <!-- Students Table (full width) -->
    <div class="card" style="grid-column: 1 / -1;">
        <h3>👥 All Students</h3>
        <%
            List<Student> students = (List<Student>) request.getAttribute("students");
            if (students == null || students.isEmpty()) {
        %>
            <p>No students found.</p>
        <% } else { %>
            <table>
                <tr>
                    <th>ID</th><th>Name</th><th>Course</th><th>Branch</th><th>Sem</th><th>Session</th><th>Actions</th>
                </tr>
                <% for (Student s : students) { %>
                    <tr>
                        <td><%= s.getGeneratedId() %></td>
                        <td><%= s.getName() %></td>
                        <td><%= s.getCourse() %></td>
                        <td><%= s.getBranch() %></td>
                        <td><%= s.getSemester() %></td>
                        <td><%= s.getSessionStart() %>-<%= s.getSessionEnd() %></td>
                        <td>
                            <a href="updateStudent?id=<%= s.getGeneratedId() %>" class="link-btn edit">Edit</a>
                            <a href="deleteStudent?id=<%= s.getGeneratedId() %>" class="link-btn delete"
                               onclick="return confirm('Delete student <%= s.getGeneratedId() %>?')">Delete</a>
                        </td>
                    </tr>
                <% } %>
            </table>
        <% } %>
    </div>

</div>

</body>
</html>