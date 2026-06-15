package servlets;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import dao.*;
import model.Student;
import java.io.IOException;
import java.util.List;

@WebServlet("/student/dashboard")
public class StudentServlet extends HttpServlet {

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || !"student".equals(session.getAttribute("role"))) {
            response.sendRedirect("../index.jsp");
            return;
        }

        int userId = (int) session.getAttribute("userId");
        
        /*temporary code
        int userId = (int) session.getAttribute("userId");
        System.out.println("DEBUG userId from session: " + userId);

        UserDAO userDAO = new UserDAO();
        Student student = userDAO.getStudentByUserId(userId);
        System.out.println("DEBUG student: " + student);
        Temporary code*/

        UserDAO userDAO1 = new UserDAO();
        Student student = userDAO1.getStudentByUserId(userId);

        if (student == null) {
            request.setAttribute("error", "Student record not found.");
            request.getRequestDispatcher("/student/dashboard.jsp").forward(request, response);
            return;
        }

        MarksDAO marksDAO = new MarksDAO();
        List<String[]> marks = marksDAO.getMarksForStudent(student.getStudentId());

        AttendanceDAO attendanceDAO = new AttendanceDAO();
        SubjectDAO subjectDAO = new SubjectDAO();
        List<Integer> subIds = attendanceDAO.getSubjectIdsWithAttendance(student.getStudentId());

        List<String[]> attendance = new java.util.ArrayList<>();
        for (int subId : subIds) {
            String name = subjectDAO.getSubjectName(subId);
            double percent = attendanceDAO.getAttendancePercent(student.getStudentId(), subId);
            attendance.add(new String[]{name, String.format("%.2f", percent)});
        }

        request.setAttribute("student", student);
        request.setAttribute("marks", marks);
        request.setAttribute("attendance", attendance);
        request.getRequestDispatcher("/student/dashboard.jsp").forward(request, response);
    }
}