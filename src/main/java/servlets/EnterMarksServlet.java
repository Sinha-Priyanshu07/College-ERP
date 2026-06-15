package servlets;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import dao.*;
import model.Student;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@WebServlet("/admin/enterMarks")
public class EnterMarksServlet extends HttpServlet {

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || !"admin".equals(session.getAttribute("role"))) {
            response.sendRedirect("../index.jsp");
            return;
        }

        String generatedId = request.getParameter("id");

        if (generatedId != null && !generatedId.trim().isEmpty()) {
            StudentDAO studentDAO = new StudentDAO();
            Student student = studentDAO.getStudentByGeneratedId(generatedId.trim().toUpperCase());

            if (student != null) {
                SubjectDAO subjectDAO = new SubjectDAO();
                List<String> names = new ArrayList<>();
                List<int[]> ids = subjectDAO.getSubjectIdsAndNames(student.getCourse(), student.getSemester(), names);

                request.setAttribute("student", student);
                request.setAttribute("subjectIds", ids);
                request.setAttribute("subjectNames", names);
            } else {
                request.setAttribute("error", "Student not found.");
            }
        }

        request.getRequestDispatcher("/admin/enterMarks.jsp").forward(request, response);
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || !"admin".equals(session.getAttribute("role"))) {
            response.sendRedirect("../index.jsp");
            return;
        }

        int studentId = Integer.parseInt(request.getParameter("studentId"));
        int subjectId = Integer.parseInt(request.getParameter("subjectId"));
        int total = Integer.parseInt(request.getParameter("total"));
        int obtained = Integer.parseInt(request.getParameter("obtained"));
        String generatedId = request.getParameter("generatedId");

        StudentDAO studentDAO = new StudentDAO();
        Student student = studentDAO.getStudentByGeneratedId(generatedId);
        SubjectDAO subjectDAO = new SubjectDAO();
        List<String> names = new ArrayList<>();
        List<int[]> ids = subjectDAO.getSubjectIdsAndNames(student.getCourse(), student.getSemester(), names);

        if (obtained > total) {
            request.setAttribute("error", "Marks obtained cannot exceed total.");
        } else {
            MarksDAO marksDAO = new MarksDAO();
            boolean success = marksDAO.enterMarks(studentId, subjectId, obtained, total);
            request.setAttribute("message", success ? "✅ Marks entered successfully!" : "❌ Failed to enter marks.");
        }

        request.setAttribute("student", student);
        request.setAttribute("subjectIds", ids);
        request.setAttribute("subjectNames", names);

        request.getRequestDispatcher("/admin/enterMarks.jsp").forward(request, response);
    }
}