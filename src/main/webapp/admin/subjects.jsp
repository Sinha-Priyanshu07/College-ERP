<%@ page contentType="text/html;charset=UTF-8" %>
<%@ page import="java.util.List" %>
<!DOCTYPE html>
<html>
<head>
    <title>Manage Subjects</title>
    <link rel="stylesheet" href="../css/style.css">
</head>
<body>

<div class="navbar">
    <h2>📚 Manage Subjects</h2>
    <a href="../logout" class="logout-btn">Logout</a>
</div>

<div class="container">

    <!-- Add/Edit Form -->
    <div class="card" style="grid-column: 1 / -1; max-width: 500px;">
        <%
            Object[] editSubject = (Object[]) request.getAttribute("editSubject");
            if (request.getAttribute("error") != null) {
        %>
            <p class="error"><%= request.getAttribute("error") %></p>
        <% } %>

        <h3><%= editSubject != null ? "✏️ Edit Subject" : "➕ Add Subject" %></h3>

        <form action="subjects" method="post">
            <input type="hidden" name="action" value="<%= editSubject != null ? "update" : "add" %>">
            <% if (editSubject != null) { %>
                <input type="hidden" name="subjectId" value="<%= editSubject[0] %>">
            <% } %>

            <label>Subject Name</label>
            <input type="text" name="name" value="<%= editSubject != null ? editSubject[1] : "" %>" required>

            <label>Course (e.g. BCA, MCA)</label>
            <input type="text" name="course" value="<%= editSubject != null ? editSubject[2] : "" %>" required>

            <label>Semester (1-8)</label>
            <input type="number" name="semester" min="1" max="8" value="<%= editSubject != null ? editSubject[3] : "" %>" required>

            <button type="submit"><%= editSubject != null ? "Update Subject" : "Add Subject" %></button>
        </form>

        <% if (editSubject != null) { %>
            <a href="subjects" class="action-btn" style="margin-top: 10px; display: inline-block;">Cancel Edit</a>
        <% } %>
    </div>

    <!-- Subjects Table -->
    <div class="card" style="grid-column: 1 / -1;">
        <h3>📋 All Subjects</h3>
        <%
            List<Object[]> subjects = (List<Object[]>) request.getAttribute("subjects");
            if (subjects == null || subjects.isEmpty()) {
        %>
            <p>No subjects found.</p>
        <% } else { %>
            <table>
                <tr><th>ID</th><th>Subject Name</th><th>Course</th><th>Semester</th><th>Actions</th></tr>
                <% for (Object[] sub : subjects) { %>
                    <tr>
                        <td><%= sub[0] %></td>
                        <td><%= sub[1] %></td>
                        <td><%= sub[2] %></td>
                        <td><%= sub[3] %></td>
                        <td>
                            <a href="subjects?edit=<%= sub[0] %>" class="link-btn edit">Edit</a>
                            <form action="subjects" method="post" style="display: inline;"
                                  onsubmit="return confirm('Delete subject <%= sub[1] %>? This will fail if attendance/marks exist for it.')">
                                <input type="hidden" name="action" value="delete">
                                <input type="hidden" name="subjectId" value="<%= sub[0] %>">
                                <button type="submit" class="link-btn delete" style="border: none; cursor: pointer; width: auto; margin-top: 0; padding: 4px 10px; font-size: 12px;">Delete</button>
                            </form>
                        </td>
                    </tr>
                <% } %>
            </table>
        <% } %>
    </div>

</div>

</body>
</html>