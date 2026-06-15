<%@ page contentType="text/html;charset=UTF-8" %>
<%@ page import="model.Student" %>
<!DOCTYPE html>
<html>
<head>
    <title>Update Student</title>
    <link rel="stylesheet" href="../css/style.css">
</head>
<body>

<div class="navbar">
    <h2>✏️ Update Student</h2>
    <a href="../logout" class="logout-btn">Logout</a>
</div>

<div class="container">
    <div class="card" style="grid-column: 1 / -1; max-width: 500px;">

        <%
            Student student = (Student) request.getAttribute("student");
            if (student == null) {
        %>
            <p class="error"><%= request.getAttribute("error") %></p>
            <a href="dashboard" class="action-btn">← Back to Dashboard</a>
        <% } else { %>

            <% if (request.getAttribute("error") != null) { %>
                <p class="error"><%= request.getAttribute("error") %></p>
            <% } %>

            <p><strong>Student ID:</strong> <%= student.getGeneratedId() %> (cannot be changed)</p>

            <form action="updateStudent" method="post">
                <input type="hidden" name="generatedId" value="<%= student.getGeneratedId() %>">

                <label>Full Name</label>
                <input type="text" name="name" value="<%= student.getName() %>" required>

                <label>Course</label>
                <input type="text" name="course" value="<%= student.getCourse() %>" required>

                <label>Branch</label>
                <input type="text" name="branch" value="<%= student.getBranch() %>" required>

                <label>Semester (1-8)</label>
                <input type="number" name="semester" value="<%= student.getSemester() %>" min="1" max="8" required>

                <button type="submit">Update Student</button>
            </form>

            <a href="dashboard" class="action-btn" style="margin-top: 15px; display: inline-block;">← Back to Dashboard</a>
        <% } %>
    </div>
</div>

</body>
</html>