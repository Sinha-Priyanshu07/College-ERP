package servlets;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import dao.StudentDAO;
import java.io.IOException;

@WebServlet("/admin/addStudent")
public class AddStudentServlet extends HttpServlet {

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || !"admin".equals(session.getAttribute("role"))) {
            response.sendRedirect("../index.jsp");
            return;
        }

        request.getRequestDispatcher("/admin/addStudent.jsp").forward(request, response);
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || !"admin".equals(session.getAttribute("role"))) {
            response.sendRedirect("../index.jsp");
            return;
        }

        String name = request.getParameter("name").trim();
        String collegeCode = request.getParameter("collegeCode").trim();
        int sessionStart = Integer.parseInt(request.getParameter("sessionStart").trim());
        int sessionEnd = Integer.parseInt(request.getParameter("sessionEnd").trim());
        String course = request.getParameter("course").trim().toUpperCase();
        String branch = request.getParameter("branch").trim();
        int semester = Integer.parseInt(request.getParameter("semester").trim());

        StudentDAO studentDAO = new StudentDAO();
        boolean success = studentDAO.addStudent(name, collegeCode, sessionStart, sessionEnd, course, branch, semester);

        if (success) {
            request.setAttribute("message", "✅ Student added successfully!");
        } else {
            request.setAttribute("message", "❌ Failed to add student. Check console for details.");
        }

        request.getRequestDispatcher("/admin/addStudent.jsp").forward(request, response);
    }
}