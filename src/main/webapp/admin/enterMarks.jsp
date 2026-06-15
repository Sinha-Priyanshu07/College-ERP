<%@ page contentType="text/html;charset=UTF-8" %>
<%@ page import="model.Student, java.util.List" %>
<!DOCTYPE html>
<html>
<head>
    <title>Enter Marks</title>
    <link rel="stylesheet" href="../css/style.css">
</head>
<body>

<div class="navbar">
    <h2>📊 Enter Marks</h2>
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
        <form action="enterMarks" method="get">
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
                <form action="enterMarks" method="post">
                    <input type="hidden" name="studentId" value="<%= student.getStudentId() %>">
                    <input type="hidden" name="generatedId" value="<%= student.getGeneratedId() %>">

                    <label>Subject</label>
                    <select name="subjectId" required>
                        <% for (int i = 0; i < subjectIds.size(); i++) { %>
                            <option value="<%= subjectIds.get(i)[0] %>"><%= subjectNames.get(i) %></option>
                        <% } %>
                    </select>

                    <label>Total Marks</label>
                    <input type="number" name="total" value="100" min="1" required>

                    <label>Marks Obtained</label>
                    <input type="number" name="obtained" min="0" required>

                    <button type="submit">Enter Marks</button>
                </form>
            <% } %>
        <% } %>

        <a href="dashboard" class="action-btn" style="margin-top: 15px; display: inline-block;">← Back to Dashboard</a>
    </div>
</div>

</body>
</html>