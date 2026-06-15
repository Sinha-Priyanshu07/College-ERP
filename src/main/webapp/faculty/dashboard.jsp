<%@ page contentType="text/html;charset=UTF-8" %>
<%@ page import="model.Student, java.util.List" %>
<!DOCTYPE html>
<html>
<head>
    <title>Faculty Dashboard</title>
    <link rel="stylesheet" href="../css/style.css">
</head>
<body>

<div class="navbar">
    <h2>🔧 Faculty Dashboard</h2>
    <div>
        <a href="../changePassword" class="action-btn" style="margin-right: 10px;">Change Password</a>
        <a href="../logout" class="logout-btn">Logout</a>
    </div>
</div>

<%
    String[] info = (String[]) request.getAttribute("info");
    List<Student> students = (List<Student>) request.getAttribute("students");
%>

<div class="container">

    <!-- Profile Card -->
    <div class="card">
        <h3>👤 Profile</h3>
        <% if (info != null) { %>
            <p><strong>Name:</strong> <%= info[0] %></p>
            <p><strong>Subject:</strong> <%= info[1] %></p>
            <p><strong>Email:</strong> <%= info[2] %></p>
            <a href="attendance" class="action-btn" style="margin-top: 10px; display: inline-block;">Mark Attendance</a>
            <a href="attendanceHistory" class="action-btn" style="margin-top: 10px; display: inline-block;">View Attendance History</a>
        <% } else { %>
            <p>Profile not found.</p>
        <% } %>
    </div>

    <!-- Students Card (full width) -->
    <div class="card" style="grid-column: 1 / -1;">
        <h3>📋 All Students</h3>
        <% if (students == null || students.isEmpty()) { %>
            <p>No students found.</p>
        <% } else { %>
            <table>
                <tr>
                    <th>ID</th><th>Name</th><th>Course</th><th>Branch</th><th>Sem</th><th>Session</th>
                </tr>
                <% for (Student s : students) { %>
                    <tr>
                        <td><%= s.getGeneratedId() %></td>
                        <td><%= s.getName() %></td>
                        <td><%= s.getCourse() %></td>
                        <td><%= s.getBranch() %></td>
                        <td><%= s.getSemester() %></td>
                        <td><%= s.getSessionStart() %>-<%= s.getSessionEnd() %></td>
                    </tr>
                <% } %>
            </table>
        <% } %>
    </div>

</div>

</body>
</html>