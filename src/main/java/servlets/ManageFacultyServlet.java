package servlets;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import dao.FacultyDAO;
import java.io.IOException;
import java.util.List;

@WebServlet("/admin/faculty")
public class ManageFacultyServlet extends HttpServlet {

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || !"admin".equals(session.getAttribute("role"))) {
            response.sendRedirect("../index.jsp");
            return;
        }

        FacultyDAO facultyDAO = new FacultyDAO();
        List<Object[]> faculty = facultyDAO.getAllFaculty();
        request.setAttribute("faculty", faculty);

        String editId = request.getParameter("edit");
        if (editId != null) {
            Object[] f = facultyDAO.getFacultyById(Integer.parseInt(editId));
            request.setAttribute("editFaculty", f);
        }

        request.getRequestDispatcher("/admin/faculty.jsp").forward(request, response);
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || !"admin".equals(session.getAttribute("role"))) {
            response.sendRedirect("../index.jsp");
            return;
        }

        String action = request.getParameter("action");
        FacultyDAO facultyDAO = new FacultyDAO();

        if ("add".equals(action)) {
            String name = request.getParameter("name").trim();
            String subject = request.getParameter("subject").trim();
            String email = request.getParameter("email").trim();
            String username = request.getParameter("username").trim();
            String password = request.getParameter("password").trim();

            if (facultyDAO.usernameExists(username)) {
                request.setAttribute("error", "Username already exists. Choose a different one.");
                request.setAttribute("faculty", facultyDAO.getAllFaculty());
                request.getRequestDispatcher("/admin/faculty.jsp").forward(request, response);
                return;
            }

            facultyDAO.addFaculty(name, subject, email, username, password);

        } else if ("update".equals(action)) {
            int facultyId = Integer.parseInt(request.getParameter("facultyId"));
            String name = request.getParameter("name").trim();
            String subject = request.getParameter("subject").trim();
            String email = request.getParameter("email").trim();
            facultyDAO.updateFaculty(facultyId, name, subject, email);

        } else if ("delete".equals(action)) {
            int facultyId = Integer.parseInt(request.getParameter("facultyId"));
            facultyDAO.deleteFaculty(facultyId);
        }

        response.sendRedirect("faculty");
    }
}