<%@ page contentType="text/html;charset=UTF-8" %>
<%@ page import="java.util.List" %>
<!DOCTYPE html>
<html>
<head>
    <title>Manage Faculty</title>
    <link rel="stylesheet" href="../css/style.css">
</head>
<body>

<div class="navbar">
    <h2>👩‍🏫 Manage Faculty</h2>
    <a href="../logout" class="logout-btn">Logout</a>
</div>

<div class="container">

    <!-- Add/Edit Form -->
    <div class="card" style="grid-column: 1 / -1; max-width: 500px;">
        <%
            Object[] editFaculty = (Object[]) request.getAttribute("editFaculty");
            if (request.getAttribute("error") != null) {
        %>
            <p class="error"><%= request.getAttribute("error") %></p>
        <% } %>

        <h3><%= editFaculty != null ? "✏️ Edit Faculty" : "➕ Add Faculty" %></h3>

        <form action="faculty" method="post">
            <input type="hidden" name="action" value="<%= editFaculty != null ? "update" : "add" %>">
            <% if (editFaculty != null) { %>
                <input type="hidden" name="facultyId" value="<%= editFaculty[0] %>">
            <% } %>

            <label>Full Name</label>
            <input type="text" name="name" value="<%= editFaculty != null ? editFaculty[1] : "" %>" required>

            <label>Subject (must match a subject_name in Subjects)</label>
            <input type="text" name="subject" value="<%= editFaculty != null ? editFaculty[2] : "" %>" required>

            <label>Email</label>
            <input type="email" name="email" value="<%= editFaculty != null ? editFaculty[3] : "" %>" required>

            <% if (editFaculty == null) { %>
                <label>Login Username</label>
                <input type="text" name="username" required>

                <label>Login Password</label>
                <input type="text" name="password" required>
            <% } else { %>
                <p style="font-size: 13px; color: #888;">Login username: <strong><%= editFaculty[5] %></strong> (cannot be changed here)</p>
            <% } %>

            <button type="submit"><%= editFaculty != null ? "Update Faculty" : "Add Faculty" %></button>
        </form>

        <% if (editFaculty != null) { %>
            <a href="faculty" class="action-btn" style="margin-top: 10px; display: inline-block;">Cancel Edit</a>
        <% } %>
    </div>

    <!-- Faculty Table -->
    <div class="card" style="grid-column: 1 / -1;">
        <h3>📋 All Faculty</h3>
        <%
            List<Object[]> facultyList = (List<Object[]>) request.getAttribute("faculty");
            if (facultyList == null || facultyList.isEmpty()) {
        %>
            <p>No faculty found.</p>
        <% } else { %>
            <table>
                <tr><th>ID</th><th>Name</th><th>Subject</th><th>Email</th><th>Username</th><th>Actions</th></tr>
                <% for (Object[] f : facultyList) { %>
                    <tr>
                        <td><%= f[0] %></td>
                        <td><%= f[1] %></td>
                        <td><%= f[2] %></td>
                        <td><%= f[3] %></td>
                        <td><%= f[5] %></td>
                        <td>
                            <a href="faculty?edit=<%= f[0] %>" class="link-btn edit">Edit</a>
                            <form action="faculty" method="post" style="display: inline;"
                                  onsubmit="return confirm('Delete faculty <%= f[1] %>? This also removes their login.')">
                                <input type="hidden" name="action" value="delete">
                                <input type="hidden" name="facultyId" value="<%= f[0] %>">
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