<%@ page contentType="text/html;charset=UTF-8" %>
<%@ page import="model.Student, java.util.List" %>
<!DOCTYPE html>
<html>
<head>
    <title>Admin Dashboard</title>
    <link rel="stylesheet" href="../css/style.css">
</head>
<body>

<div class="navbar">
    <h2>🔧 Admin Dashboard</h2>
    <div>
        <a href="profile" class="action-btn" style="margin-right: 10px;">My Profile</a>
        <a href="../changePassword" class="action-btn" style="margin-right: 10px;">Change Password</a>
        <a href="../logout" class="logout-btn">Logout</a>
    </div>
</div>

<!-- Stats Cards -->
<div class="container" style="grid-template-columns: repeat(auto-fit, minmax(150px, 1fr)); margin-bottom: 0;">
    <div class="card" style="text-align: center;">
        <h3 style="border: none;">👥 Total Students</h3>
        <p style="font-size: 28px; font-weight: bold; color: #2c3e50;"><%= request.getAttribute("totalStudents") %></p>
    </div>
    <div class="card" style="text-align: center;">
        <h3 style="border: none;">👩‍🏫 Total Faculty</h3>
        <p style="font-size: 28px; font-weight: bold; color: #2c3e50;"><%= request.getAttribute("totalFaculty") %></p>
    </div>
    <%
        List<Object[]> courseCounts = (List<Object[]>) request.getAttribute("courseCounts");
        for (Object[] cc : courseCounts) {
    %>
        <div class="card" style="text-align: center;">
            <h3 style="border: none;"><%= cc[0] %> Students</h3>
            <p style="font-size: 28px; font-weight: bold; color: #2c3e50;"><%= cc[1] %></p>
        </div>
    <% } %>
</div>

<div class="container">

    <div class="card">
        <h3>➕ Add Student</h3>
        <p>Create a new student record with auto-generated ID.</p>
        <a href="addStudent" class="action-btn">Go to Add Student</a>
    </div>

    <div class="card">
        <h3>📋 Mark Attendance</h3>
        <p>Mark daily attendance for a student per subject.</p>
        <a href="markAttendance" class="action-btn">Go to Attendance</a>
    </div>

    <div class="card">
        <h3>📊 Enter Marks</h3>
        <p>Enter or update marks for a student per subject.</p>
        <a href="enterMarks" class="action-btn">Go to Marks</a>
    </div>
    
    <div class="card">
 	   <h3>📚 Manage Subjects</h3>
  	  <p>Add, edit, or remove subjects per course/semester.</p>
  	  <a href="subjects" class="action-btn">Go to Subjects</a>
	</div>

    <!-- Students Table (full width) -->
    <div class="card" style="grid-column: 1 / -1;">
        <h3>👥 All Students</h3>

        <%
            List<int[]> sessions = (List<int[]>) request.getAttribute("sessions");
            List<String> coursesList = (List<String>) request.getAttribute("courses");
            String selSession = (String) request.getAttribute("selectedSession");
            String selCourse = (String) request.getAttribute("selectedCourse");
        %>

        <form action="dashboard" method="get" style="display: flex; gap: 10px; align-items: flex-end; margin-bottom: 15px;">
            <div style="flex: 1;">
                <label>Session</label>
                <select name="session">
                    <option value="">All Sessions</option>
                    <% for (int[] s : sessions) {
                        String val = s[0] + "-" + s[1];
                        boolean isSelected = val.equals(selSession);
                    %>
                        <option value="<%= val %>" <%= isSelected ? "selected" : "" %>><%= s[0] %>-<%= s[1] %></option>
                    <% } %>
                </select>
            </div>

            <div style="flex: 1;">
                <label>Course</label>
                <select name="course">
                    <option value="">All Courses</option>
                    <% for (String c : coursesList) {
                        boolean isSelected = c.equals(selCourse);
                    %>
                        <option value="<%= c %>" <%= isSelected ? "selected" : "" %>><%= c %></option>
                    <% } %>
                </select>
            </div>

            <button type="submit" style="width: auto; padding: 10px 20px; margin-top: 0;">Filter</button>
            <a href="dashboard" class="action-btn" style="margin-top: 0; padding: 10px 20px;">Clear</a>
            <a href="exportStudents<%= (selSession != null && !selSession.isEmpty()) || (selCourse != null && !selCourse.isEmpty())
                    ? "?session=" + (selSession != null ? selSession : "") + "&course=" + (selCourse != null ? selCourse : "")
                    : "" %>" 
               class="action-btn" style="margin-top: 0; padding: 10px 20px; background: #16a085;">
               ⬇ Export CSV
            </a>
        </form>

        <input type="text" id="studentSearch" placeholder="🔍 Search by ID or Name..."
               style="width: 100%; padding: 10px; margin-bottom: 15px; border: 1px solid #ccc; border-radius: 5px; font-size: 14px;"
               onkeyup="filterStudentTable()">

        <%
            List<Student> students = (List<Student>) request.getAttribute("students");
            if (students == null || students.isEmpty()) {
        %>
            <p>No students found.</p>
        <% } else { %>
            <table id="studentsTable">
                <thead>
                    <tr>
                        <th onclick="sortTable(0)" style="cursor:pointer;">ID ⇕</th>
                        <th onclick="sortTable(1)" style="cursor:pointer;">Name ⇕</th>
                        <th onclick="sortTable(2)" style="cursor:pointer;">Course ⇕</th>
                        <th onclick="sortTable(3)" style="cursor:pointer;">Branch ⇕</th>
                        <th onclick="sortTable(4)" style="cursor:pointer;">Sem ⇕</th>
                        <th onclick="sortTable(5)" style="cursor:pointer;">Session ⇕</th>
                        <th>Actions</th>
                    </tr>
                </thead>
                <tbody>
                    <% for (Student s : students) { %>
                        <tr>
                            <td><%= s.getGeneratedId() %></td>
                            <td><%= s.getName() %></td>
                            <td><%= s.getCourse() %></td>
                            <td><%= s.getBranch() %></td>
                            <td><%= s.getSemester() %></td>
                            <td><%= s.getSessionStart() %>-<%= s.getSessionEnd() %></td>
                            <td>
                                <a href="updateStudent?id=<%= s.getGeneratedId() %>" class="link-btn edit">Edit</a>
                                <a href="deleteStudent?id=<%= s.getGeneratedId() %>" class="link-btn delete"
                                   onclick="return confirm('Delete student <%= s.getGeneratedId() %>?')">Delete</a>
                            </td>
                        </tr>
                    <% } %>
                </tbody>
            </table>
        <% } %>
    </div>

</div>

<script>
function filterStudentTable() {
    const input = document.getElementById("studentSearch");
    const filter = input.value.toLowerCase();
    const table = document.getElementById("studentsTable");
    if (!table) return;
    const tbody = table.querySelector("tbody");
    const rows = tbody.rows;

    for (let i = 0; i < rows.length; i++) {
        const idCell = rows[i].cells[0];
        const nameCell = rows[i].cells[1];
        if (idCell && nameCell) {
            const idText = idCell.textContent.toLowerCase();
            const nameText = nameCell.textContent.toLowerCase();
            rows[i].style.display = (idText.includes(filter) || nameText.includes(filter)) ? "" : "none";
        }
    }
}

let sortDirections = {};

function sortTable(colIndex) {
    const table = document.getElementById("studentsTable");
    if (!table) return;

    const tbody = table.querySelector("tbody");
    const rows = Array.from(tbody.rows);

    const dir = sortDirections[colIndex] === "asc" ? "desc" : "asc";
    sortDirections[colIndex] = dir;

    rows.sort((a, b) => {
        let aText = a.cells[colIndex].textContent.trim();
        let bText = b.cells[colIndex].textContent.trim();

        const aNum = parseFloat(aText);
        const bNum = parseFloat(bText);
        const bothNumeric = !isNaN(aNum) && !isNaN(bNum);

        let result;
        if (bothNumeric) {
            result = aNum - bNum;
        } else {
            result = aText.localeCompare(bText);
        }

        return dir === "asc" ? result : -result;
    });

    rows.forEach(row => tbody.appendChild(row));
}
</script>

<div class="card">
    <h3>👩‍🏫 Manage Faculty</h3>
    <p>Add, edit, or remove faculty accounts.</p>
    <a href="faculty" class="action-btn">Go to Faculty</a>
</div>
</body>
</html>