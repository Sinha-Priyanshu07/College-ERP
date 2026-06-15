package servlets;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import dao.StudentDAO;
import dao.FacultyDAO;
import java.io.IOException;

@WebServlet("/admin/profile")
public class AdminProfileServlet extends HttpServlet {

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || !"admin".equals(session.getAttribute("role"))) {
            response.sendRedirect("../index.jsp");
            return;
        }

        StudentDAO studentDAO = new StudentDAO();
        FacultyDAO facultyDAO = new FacultyDAO();

        request.setAttribute("username", session.getAttribute("username"));
        request.setAttribute("totalStudents", studentDAO.getTotalStudentCount());
        request.setAttribute("totalFaculty", facultyDAO.getTotalFacultyCount());
        request.setAttribute("totalSubjects", studentDAO.getDistinctCourses().size());

        request.getRequestDispatcher("/admin/profile.jsp").forward(request, response);
    }
}