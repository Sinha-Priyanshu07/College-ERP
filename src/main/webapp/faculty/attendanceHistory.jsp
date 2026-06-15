<%@ page contentType="text/html;charset=UTF-8" %>
<%@ page import="java.util.List" %>
<!DOCTYPE html>
<html>
<head>
    <title>Attendance History</title>
    <link rel="stylesheet" href="../css/style.css">
</head>
<body>

<div class="navbar">
    <h2>📜 Attendance History</h2>
    <a href="../logout" class="logout-btn">Logout</a>
</div>

<div class="container">
    <div class="card" style="grid-column: 1 / -1; max-width: 700px;">

        <% if (request.getAttribute("error") != null) { %>
            <p class="error"><%= request.getAttribute("error") %></p>
            <a href="dashboard" class="action-btn">← Back to Dashboard</a>
        <% } else { %>

            <p><strong>Your Subject:</strong> <%= request.getAttribute("subjectName") %></p>

            <%
                List<int[]> subjectInfo = (List<int[]>) request.getAttribute("subjectInfo");
                List<String> courses = (List<String>) request.getAttribute("courses");
            %>

            <% if (subjectInfo == null || subjectInfo.isEmpty()) { %>
                <p>No matching subject found in the subjects table for "<%= request.getAttribute("subjectName") %>".</p>
            <% } else { %>

                <%
                    Integer selectedId = (Integer) request.getAttribute("selectedSubjectId");
                    String fDate = (String) request.getAttribute("filterDate");
                    String fMonth = (String) request.getAttribute("filterMonth");
                %>

                <form action="attendanceHistory" method="get">
                    <label>Select Class (Course - Semester)</label>
                    <select name="subjectId" required>
                        <option value="">-- Select --</option>
                        <%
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

                    <label>Filter by Exact Date (optional)</label>
                    <input type="date" name="filterDate" value="<%= fDate != null ? fDate : "" %>">

                    <label>OR Filter by Month (optional)</label>
                    <input type="month" name="filterMonth" value="<%= fMonth != null ? fMonth : "" %>">

                    <button type="submit">View History</button>
                </form>

                <p style="font-size: 13px; color: #888; margin-top: 5px;">
                    Leave both blank to see all records. If both filled, exact date is used.
                </p>

                <%
                    List<String[]> history = (List<String[]>) request.getAttribute("history");
                    if (history != null) {
                %>
                    <hr style="margin: 20px 0;">

                    <% if (history.isEmpty()) { %>
                        <p>No attendance records found for this selection.</p>
                    <% } else { %>
                        <table>
                            <tr><th>Date</th><th>Student ID</th><th>Name</th><th>Status</th></tr>
                            <% for (String[] row : history) {
                                String statusLabel = row[3].equals("P") ? "Present" : "Absent";
                                String badgeClass = row[3].equals("P") ? "good" : "low";
                            %>
                                <tr>
                                    <td><%= row[2] %></td>
                                    <td><%= row[0] %></td>
                                    <td><%= row[1] %></td>
                                    <td><span class="attendance-badge <%= badgeClass %>"><%= statusLabel %></span></td>
                                </tr>
                            <% } %>
                        </table>
                    <% } %>
                <% } %>
            <% } %>

            <a href="dashboard" class="action-btn" style="margin-top: 15px; display: inline-block;">← Back to Dashboard</a>
        <% } %>
    </div>
</div>

</body>
</html>