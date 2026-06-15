package servlets;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import dao.StudentDAO;
import model.Student;
import java.io.IOException;

@WebServlet("/admin/updateStudent")
public class UpdateStudentServlet extends HttpServlet {

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || !"admin".equals(session.getAttribute("role"))) {
            response.sendRedirect("../index.jsp");
            return;
        }

        String generatedId = request.getParameter("id");
        StudentDAO studentDAO = new StudentDAO();
        Student student = studentDAO.getStudentByGeneratedId(generatedId);

        if (student == null) {
            request.setAttribute("error", "Student not found.");
        } else {
            request.setAttribute("student", student);
        }

        request.getRequestDispatcher("/admin/updateStudent.jsp").forward(request, response);
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || !"admin".equals(session.getAttribute("role"))) {
            response.sendRedirect("../index.jsp");
            return;
        }

        String generatedId = request.getParameter("generatedId");
        String name = request.getParameter("name").trim();
        String course = request.getParameter("course").trim().toUpperCase();
        String branch = request.getParameter("branch").trim();
        int semester = Integer.parseInt(request.getParameter("semester").trim());

        StudentDAO studentDAO = new StudentDAO();
        boolean success = studentDAO.updateStudent(generatedId, name, course, branch, semester);

        if (success) {
            response.sendRedirect("dashboard");
        } else {
            request.setAttribute("error", "Failed to update student.");
            Student student = studentDAO.getStudentByGeneratedId(generatedId);
            request.setAttribute("student", student);
            request.getRequestDispatcher("/admin/updateStudent.jsp").forward(request, response);
        }
    }
}

