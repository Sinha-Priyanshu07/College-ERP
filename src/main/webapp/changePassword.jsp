<%@ page contentType="text/html;charset=UTF-8" %>
<!DOCTYPE html>
<html>
<head>
    <title>Change Password</title>
    <link rel="stylesheet" href="css/style.css">
</head>
<body>

<div class="navbar">
    <h2>🔑 Change Password</h2>
    <a href="logout" class="logout-btn">Logout</a>
</div>

<div class="container">
    <div class="card" style="grid-column: 1 / -1; max-width: 400px;">

        <% if (request.getAttribute("message") != null) { %>
            <p class="success-msg"><%= request.getAttribute("message") %></p>
        <% } %>
        <% if (request.getAttribute("error") != null) { %>
            <p class="error"><%= request.getAttribute("error") %></p>
        <% } %>

        <form action="changePassword" method="post">
            <label>Current Password</label>
            <input type="password" name="currentPassword" required>

            <label>New Password</label>
            <input type="password" name="newPassword" required minlength="4">

            <label>Confirm New Password</label>
            <input type="password" name="confirmPassword" required minlength="4">

            <button type="submit">Change Password</button>
        </form>

        <%
            String role = (String) session.getAttribute("role");
            String backLink = role.equals("admin") ? "admin/dashboard" :
                               role.equals("faculty") ? "faculty/dashboard" : "student/dashboard";
        %>
        <a href="<%= backLink %>" class="action-btn" style="margin-top: 15px; display: inline-block;">← Back to Dashboard</a>
    </div>
</div>

</body>
</html>