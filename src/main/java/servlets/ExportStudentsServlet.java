package servlets;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import dao.StudentDAO;
import model.Student;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

@WebServlet("/admin/exportStudents")
public class ExportStudentsServlet extends HttpServlet {

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || !"admin".equals(session.getAttribute("role"))) {
            response.sendRedirect("../index.jsp");
            return;
        }

        StudentDAO studentDAO = new StudentDAO();

        // Support same filters as dashboard
        String sessionParam = request.getParameter("session");
        String course = request.getParameter("course");

        Integer sessionStart = null, sessionEnd = null;
        if (sessionParam != null && !sessionParam.isEmpty()) {
            String[] parts = sessionParam.split("-");
            sessionStart = Integer.parseInt(parts[0]);
            sessionEnd = Integer.parseInt(parts[1]);
        }

        List<Student> students;
        if (sessionStart != null || (course != null && !course.isEmpty())) {
            students = studentDAO.getFilteredStudents(sessionStart, sessionEnd, course);
        } else {
            students = studentDAO.getAllStudents();
        }

        response.setContentType("text/csv");
        response.setHeader("Content-Disposition", "attachment; filename=\"students.csv\"");

        PrintWriter writer = response.getWriter();
        writer.println("ID,Name,Course,Branch,Semester,Session Start,Session End,Roll No");

        for (Student s : students) {
            writer.println(
                escapeCsv(s.getGeneratedId()) + "," +
                escapeCsv(s.getName()) + "," +
                escapeCsv(s.getCourse()) + "," +
                escapeCsv(s.getBranch()) + "," +
                s.getSemester() + "," +
                s.getSessionStart() + "," +
                s.getSessionEnd() + "," +
                escapeCsv(s.getRollNo())
            );
        }

        writer.flush();
    }

    // Wrap field in quotes if it contains comma, quote, or newline
    private String escapeCsv(String value) {
        if (value == null) return "";
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
}