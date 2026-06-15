package servlets;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import dao.*;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@WebServlet("/faculty/attendanceHistory")
public class FacultyAttendanceHistoryServlet extends HttpServlet {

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

        if (info == null) {
            request.setAttribute("error", "Faculty profile not found.");
            request.getRequestDispatcher("/faculty/attendanceHistory.jsp").forward(request, response);
            return;
        }

        String subjectName = info[1];
        SubjectDAO subjectDAO = new SubjectDAO();
        List<String> courses = new ArrayList<>();
        List<int[]> subjectInfo = subjectDAO.getSubjectInfoByName(subjectName, courses);

        request.setAttribute("subjectName", subjectName);
        request.setAttribute("subjectInfo", subjectInfo);
        request.setAttribute("courses", courses);

        String selectedSubjectId = request.getParameter("subjectId");
        String filterDate = request.getParameter("filterDate");
        String filterMonth = request.getParameter("filterMonth");

        if (selectedSubjectId != null && !selectedSubjectId.isEmpty()) {
            int subId = Integer.parseInt(selectedSubjectId);
            AttendanceDAO attendanceDAO = new AttendanceDAO();
            List<String[]> history = attendanceDAO.getAttendanceHistoryBySubject(subId, filterDate, filterMonth);

            request.setAttribute("history", history);
            request.setAttribute("selectedSubjectId", subId);
            request.setAttribute("filterDate", filterDate);
            request.setAttribute("filterMonth", filterMonth);
        }

        request.getRequestDispatcher("/faculty/attendanceHistory.jsp").forward(request, response);
    }
}