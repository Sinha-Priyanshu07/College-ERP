<%@ page contentType="text/html;charset=UTF-8" %>
<!DOCTYPE html>
<html>
<head>
    <title>Admin Profile</title>
    <link rel="stylesheet" href="../css/style.css">
</head>
<body>

<div class="navbar">
    <h2>👤 Admin Profile</h2>
    <div>
        <a href="../changePassword" class="action-btn" style="margin-right: 10px;">Change Password</a>
        <a href="../logout" class="logout-btn">Logout</a>
    </div>
</div>

<div class="container">
    <div class="card" style="grid-column: 1 / -1; max-width: 500px;">
        <h3>👤 Account Details</h3>
        <p><strong>Username:</strong> <%= request.getAttribute("username") %></p>
        <p><strong>Role:</strong> Administrator</p>
    </div>

    <div class="card" style="text-align: center;">
        <h3 style="border: none;">👥 Total Students</h3>
        <p style="font-size: 28px; font-weight: bold; color: #2c3e50;"><%= request.getAttribute("totalStudents") %></p>
    </div>

    <div class="card" style="text-align: center;">
        <h3 style="border: none;">👩‍🏫 Total Faculty</h3>
        <p style="font-size: 28px; font-weight: bold; color: #2c3e50;"><%= request.getAttribute("totalFaculty") %></p>
    </div>

    <div class="card" style="text-align: center;">
        <h3 style="border: none;">📚 Courses Offered</h3>
        <p style="font-size: 28px; font-weight: bold; color: #2c3e50;"><%= request.getAttribute("totalSubjects") %></p>
    </div>

    <div class="card" style="grid-column: 1 / -1;">
        <a href="dashboard" class="action-btn">← Back to Dashboard</a>
    </div>
</div>

</body>
</html>