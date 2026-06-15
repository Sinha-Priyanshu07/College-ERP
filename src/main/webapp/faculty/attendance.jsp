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
    <div class="card" style="grid-column: 1 / -1; max-width: 700px;">

        <% if (request.getAttribute("error") != null) { %>
            <p class="error"><%= request.getAttribute("error") %></p>
            <a href="dashboard" class="action-btn">← Back to Dashboard</a>
        <% } else { %>

            <% if (request.getAttribute("message") != null) { %>
                <p class="success-msg"><%= request.getAttribute("message") %></p>
            <% } %>

            <p><strong>Your Subject:</strong> <%= request.getAttribute("subjectName") %></p>

            <%
                List<int[]> subjectInfo = (List<int[]>) request.getAttribute("subjectInfo");
                List<String> courses = (List<String>) request.getAttribute("courses");
            %>

            <% if (subjectInfo == null || subjectInfo.isEmpty()) { %>
                <p>No matching subject found in the subjects table for "<%= request.getAttribute("subjectName") %>".</p>
            <% } else { %>

                <!-- Step 1: choose course/semester combo -->
                <form action="attendance" method="get">
                    <label>Select Class (Course - Semester)</label>
                    <select name="subjectId" onchange="this.form.submit()">
                        <option value="">-- Select --</option>
                        <%
                            Integer selectedId = (Integer) request.getAttribute("selectedSubjectId");
                            for (int i = 0; i < subjectInfo.size(); i++) {
                                int subId = subjectInfo.get(i)[0];
                                int sem = subjectInfo.get(i)[1];
                                String course = courses.get(i);
                                boolean isSelected = selectedId != null && selectedId == subId;
                        %>
                            <option value="<%= subId %>" <%= isSelected ? "selected" : "" %>>
                                <%= course %> - Semester <%= sem %>
                            </option>
                        <% } %>
                    </select>
                </form>

                <%
                    List<Student> students = (List<Student>) request.getAttribute("students");
                    if (students != null) {
                %>
                    <hr style="margin: 20px 0;">

                    <% if (students.isEmpty()) { %>
                        <p>No students found for this class.</p>
                    <% } else { %>
                        <form action="attendance" method="post">
                            <input type="hidden" name="subjectId" value="<%= selectedId %>">

                            <label>Date</label>
                            <input type="date" name="date" required>

                            <table>
                                <tr><th>ID</th><th>Name</th><th>Present</th><th>Absent</th></tr>
                                <% for (Student s : students) { %>
                                    <tr>
                                        <td><%= s.getGeneratedId() %></td>
                                        <td><%= s.getName() %></td>
                                        <td><input type="radio" name="status_<%= s.getStudentId() %>" value="P" checked></td>
                                        <td><input type="radio" name="status_<%= s.getStudentId() %>" value="A"></td>
                                    </tr>
                                <% } %>
                            </table>

                            <button type="submit">Submit Attendance</button>
                        </form>
                        <p style="font-size: 13px; color: #888; margin-top: 10px;">
                            Note: Attendance can only be marked once per date per subject. Already-marked entries will be skipped.
                        </p>
                    <% } %>
                <% } %>
            <% } %>

            <a href="dashboard" class="action-btn" style="margin-top: 15px; display: inline-block;">← Back to Dashboard</a>
        <% } %>
    </div>
</div>

</body>
</html>