<%@ page contentType="text/html;charset=UTF-8" %>
<%@ page import="model.Student, java.util.List" %>
<!DOCTYPE html>
<html>
<head>
    <title>Mark Attendance</title>
    <link rel="stylesheet" href="../css/style.css">
</head>
<body>

<div class="navbar">
    <h2>📋 Mark Attendance</h2>
    <a href="../logout" class="logout-btn">Logout</a>
</div>

<div class="container">
    <div class="card" style="grid-column: 1 / -1; max-width: 500px;">

        <% if (request.getAttribute("message") != null) { %>
            <p class="success-msg"><%= request.getAttribute("message") %></p>
        <% } %>
        <% if (request.getAttribute("error") != null) { %>
            <p class="error"><%= request.getAttribute("error") %></p>
        <% } %>

        <!-- Step 1: Find student -->
        <form action="markAttendance" method="get">
            <label>Student ID (e.g. AC212401)</label>
            <input type="text" name="id" value="<%= request.getParameter("id") != null ? request.getParameter("id") : "" %>" required>
            <button type="submit">Find Student</button>
        </form>

        <%
            Student student = (Student) request.getAttribute("student");
            if (student != null) {
                List<int[]> subjectIds = (List<int[]>) request.getAttribute("subjectIds");
                List<String> subjectNames = (List<String>) request.getAttribute("subjectNames");
        %>
            <hr style="margin: 20px 0;">
            <p><strong>Student:</strong> <%= student.getName() %> (<%= student.getGeneratedId() %>)</p>
            <p><strong>Course:</strong> <%= student.getCourse() %> | <strong>Semester:</strong> <%= student.getSemester() %></p>

            <% if (subjectIds == null || subjectIds.isEmpty()) { %>
                <p>No subjects found for this course/semester.</p>
            <% } else { %>
                <form action="markAttendance" method="post">
                    <input type="hidden" name="studentId" value="<%= student.getStudentId() %>">
                    <input type="hidden" name="generatedId" value="<%= student.getGeneratedId() %>">

                    <label>Subject</label>
                    <select name="subjectId" required>
                        <% for (int i = 0; i < subjectIds.size(); i++) { %>
                            <option value="<%= subjectIds.get(i)[0] %>"><%= subjectNames.get(i) %></option>
                        <% } %>
                    </select>

                    <label>Date</label>
                    <input type="date" name="date" required>

                    <label>Status</label>
                    <select name="status" required>
                        <option value="P">Present</option>
                        <option value="A">Absent</option>
                    </select>

                    <button type="submit">Mark Attendance</button>
                </form>
            <% } %>
        <% } %>

        <a href="dashboard" class="action-btn" style="margin-top: 15px; display: inline-block;">← Back to Dashboard</a>
    </div>
</div>

</body>
</html>