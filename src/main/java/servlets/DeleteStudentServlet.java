package servlets;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import dao.StudentDAO;
import java.io.IOException;

@WebServlet("/admin/deleteStudent")
public class DeleteStudentServlet extends HttpServlet {

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || !"admin".equals(session.getAttribute("role"))) {
            response.sendRedirect("../index.jsp");
            return;
        }

        String generatedId = request.getParameter("id");
        StudentDAO studentDAO = new StudentDAO();
        studentDAO.deleteStudent(generatedId);

        response.sendRedirect("dashboard");
    }
}

