package servlets;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import dao.SubjectDAO;
import java.io.IOException;
import java.util.List;

@WebServlet("/admin/subjects")
public class ManageSubjectsServlet extends HttpServlet {

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || !"admin".equals(session.getAttribute("role"))) {
            response.sendRedirect("../index.jsp");
            return;
        }

        SubjectDAO subjectDAO = new SubjectDAO();
        List<Object[]> subjects = subjectDAO.getAllSubjects();
        request.setAttribute("subjects", subjects);

        // If editing
        String editId = request.getParameter("edit");
        if (editId != null) {
            Object[] subject = subjectDAO.getSubjectById(Integer.parseInt(editId));
            request.setAttribute("editSubject", subject);
        }

        request.getRequestDispatcher("/admin/subjects.jsp").forward(request, response);
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || !"admin".equals(session.getAttribute("role"))) {
            response.sendRedirect("../index.jsp");
            return;
        }

        String action = request.getParameter("action");
        SubjectDAO subjectDAO = new SubjectDAO();

        String name = request.getParameter("name").trim();
        String course = request.getParameter("course").trim().toUpperCase();
        int semester = Integer.parseInt(request.getParameter("semester").trim());

        if ("add".equals(action)) {
            subjectDAO.addSubject(name, course, semester);
        } else if ("update".equals(action)) {
            int subjectId = Integer.parseInt(request.getParameter("subjectId"));
            subjectDAO.updateSubject(subjectId, name, course, semester);
        } else if ("delete".equals(action)) {
            int subjectId = Integer.parseInt(request.getParameter("subjectId"));
            boolean success = subjectDAO.deleteSubject(subjectId);
            if (!success) {
                request.setAttribute("error", "Cannot delete: subject has existing attendance/marks records.");
                request.setAttribute("subjects", subjectDAO.getAllSubjects());
                request.getRequestDispatcher("/admin/subjects.jsp").forward(request, response);
                return;
            }
        }

        response.sendRedirect("subjects");
    }
}