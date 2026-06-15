package servlets;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import dao.*;
import model.Student;
import java.io.IOException;
import java.util.List;

@WebServlet("/admin/dashboard")
public class AdminServlet extends HttpServlet {

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || !"admin".equals(session.getAttribute("role"))) {
            response.sendRedirect("../index.jsp");
            return;
        }

        StudentDAO studentDAO = new StudentDAO();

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

        request.setAttribute("students", students);
        request.setAttribute("sessions", studentDAO.getDistinctSessions());
        request.setAttribute("courses", studentDAO.getDistinctCourses());
        request.setAttribute("selectedSession", sessionParam);
        request.setAttribute("selectedCourse", course);
        
        request.setAttribute("totalStudents", studentDAO.getTotalStudentCount());
        request.setAttribute("courseCounts", studentDAO.getStudentCountByCourse());

        FacultyDAO facultyDAO = new FacultyDAO();
        request.setAttribute("totalFaculty", facultyDAO.getTotalFacultyCount());
        
        request.getRequestDispatcher("/admin/dashboard.jsp").forward(request, response);
    }
}