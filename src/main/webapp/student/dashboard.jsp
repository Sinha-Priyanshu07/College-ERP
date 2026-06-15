<%@ page contentType="text/html;charset=UTF-8" %>
<%@ page import="model.Student, java.util.List" %>
<!DOCTYPE html>
<html>
<head>
    <title>Student Dashboard</title>
    <link rel="stylesheet" href="../css/style.css">
</head>
<body>

<% Student student = (Student) request.getAttribute("student"); %>

<div class="navbar">
    <h2>🔧 Student Dashboard</h2>
    <div>
        <a href="../changePassword" class="action-btn" style="margin-right: 10px;">Change Password</a>
        <a href="../logout" class="logout-btn">Logout</a>
    </div>
</div>

<% if (student == null) { %>
    <div class="container">
        <p class="error"><%= request.getAttribute("error") %></p>
    </div>
<% } else { %>

<div class="container">

    <!-- Profile Card -->
    <div class="card">
        <h3>👤 Profile</h3>
        <p><strong>Name:</strong> <%= student.getName() %></p>
        <p><strong>ID:</strong> <%= student.getGeneratedId() %></p>
        <p><strong>Course:</strong> <%= student.getCourse() %></p>
        <p><strong>Branch:</strong> <%= student.getBranch() %></p>
        <p><strong>Semester:</strong> <%= student.getSemester() %></p>
        <p><strong>Session:</strong> <%= student.getSessionStart() %> - <%= student.getSessionEnd() %></p>
    </div>

    <!-- Marks Card -->
    <div class="card">
        <h3>📊 Marks</h3>
        <%
            List<String[]> marks = (List<String[]>) request.getAttribute("marks");
            if (marks == null || marks.isEmpty()) {
        %>
            <p>No marks entered yet.</p>
        <% } else { %>
            <table>
                <tr><th>Subject</th><th>Obtained</th><th>Total</th><th>Grade</th></tr>
                <% for (String[] row : marks) { %>
                    <tr>
                        <td><%= row[0] %></td>
                        <td><%= row[1] %></td>
                        <td><%= row[2] %></td>
                        <td><span class="grade grade-<%= row[3] %>"><%= row[3] %></span></td>
                    </tr>
                <% } %>
            </table>
        <% } %>
    </div>

    <!-- Attendance Card -->
    <div class="card">
        <h3>📋 Attendance</h3>
        <%
            List<String[]> attendance = (List<String[]>) request.getAttribute("attendance");
            if (attendance == null || attendance.isEmpty()) {
        %>
            <p>No attendance recorded yet.</p>
        <% } else { %>
            <table>
                <tr><th>Subject</th><th>Attendance %</th></tr>
                <% for (String[] row : attendance) {
                    double pct = Double.parseDouble(row[1]);
                    String cls = pct >= 75 ? "good" : "low";
                %>
                    <tr>
                        <td><%= row[0] %></td>
                        <td><span class="attendance-badge <%= cls %>"><%= row[1] %>%</span></td>
                    </tr>
                <% } %>
            </table>
        <% } %>
    </div>

</div>
<% } %>

</body>
</html>