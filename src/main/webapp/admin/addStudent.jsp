<%@ page contentType="text/html;charset=UTF-8" %>
<!DOCTYPE html>
<html>
<head>
    <title>Add Student</title>
    <link rel="stylesheet" href="../css/style.css">
</head>
<body>

<div class="navbar">
    <h2>➕ Add Student</h2>
    <a href="../logout" class="logout-btn">Logout</a>
</div>

<div class="container">
    <div class="card" style="grid-column: 1 / -1; max-width: 500px;">

        <% if (request.getAttribute("message") != null) { %>
            <p class="success-msg"><%= request.getAttribute("message") %></p>
        <% } %>

        <form action="addStudent" method="post">
            <label>Full Name</label>
            <input type="text" name="name" required>

            <label>College Code (e.g. AC)</label>
            <input type="text" name="collegeCode" value="AC" required>

            <label>Session Start Year</label>
            <input type="number" name="sessionStart" value="2024" required>

            <label>Session End Year</label>
            <input type="number" name="sessionEnd" value="2027" required>

            <label>Course (e.g. BCA, MCA)</label>
            <input type="text" name="course" required>

            <label>Branch (e.g. Computer Science)</label>
            <input type="text" name="branch" required>

            <label>Semester (1-8)</label>
            <input type="number" name="semester" min="1" max="8" required>

            <button type="submit">Add Student</button>
        </form>

        <a href="dashboard" class="action-btn" style="margin-top: 15px; display: inline-block;">← Back to Dashboard</a>
    </div>
</div>

</body>
</html>