package servlets;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import dao.*;
import model.Student;
import java.io.IOException;
import java.util.List;

@WebServlet("/faculty/dashboard")
public class FacultyServlet extends HttpServlet {

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || !"faculty".equals(session.getAttribute("role"))) {
            response.sendRedirect("../index.jsp");
            return;
        }

        int userId = (int) session.getAttribute("userId");

        FacultyDAO facultyDAO = new FacultyDAO();
        String[] info = facultyDAO.getFacultyByUserId(userId);

        StudentDAO studentDAO = new StudentDAO();
        List<Student> students = studentDAO.getAllStudents();

        request.setAttribute("info", info);
        request.setAttribute("students", students);
        request.getRequestDispatcher("/faculty/dashboard.jsp").forward(request, response);
    }
}