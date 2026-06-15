package servlets;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import dao.*;
import model.Student;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@WebServlet("/faculty/attendance")
public class FacultyAttendanceServlet extends HttpServlet {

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
            request.getRequestDispatcher("/faculty/attendance.jsp").forward(request, response);
            return;
        }

        String subjectName = info[1];
        SubjectDAO subjectDAO = new SubjectDAO();
        List<String> courses = new ArrayList<>();
        List<int[]> subjectInfo = subjectDAO.getSubjectInfoByName(subjectName, courses);
        // subjectInfo: [subject_id, semester], courses: course (parallel list)

        request.setAttribute("subjectName", subjectName);
        request.setAttribute("subjectInfo", subjectInfo);
        request.setAttribute("courses", courses);

        // If a specific subject_id was chosen (step 2), load students for that course/semester
        String selectedSubjectId = request.getParameter("subjectId");
        if (selectedSubjectId != null) {
            int subId = Integer.parseInt(selectedSubjectId);

            // find matching course/semester for this subjectId
            String selectedCourse = null;
            int selectedSemester = -1;
            for (int i = 0; i < subjectInfo.size(); i++) {
                if (subjectInfo.get(i)[0] == subId) {
                    selectedCourse = courses.get(i);
                    selectedSemester = subjectInfo.get(i)[1];
                    break;
                }
            }

            if (selectedCourse != null) {
                StudentDAO studentDAO = new StudentDAO();
                List<Student> students = studentDAO.getStudentsByCourseAndSemester(selectedCourse, selectedSemester);

                request.setAttribute("students", students);
                request.setAttribute("selectedSubjectId", subId);
                request.setAttribute("selectedCourse", selectedCourse);
                request.setAttribute("selectedSemester", selectedSemester);
            }
        }

        request.getRequestDispatcher("/faculty/attendance.jsp").forward(request, response);
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null || !"faculty".equals(session.getAttribute("role"))) {
            response.sendRedirect("../index.jsp");
            return;
        }

        int subjectId = Integer.parseInt(request.getParameter("subjectId"));
        String date = request.getParameter("date");

        // Get all student IDs and statuses from form (status_<studentId> = P or A)
        AttendanceDAO attendanceDAO = new AttendanceDAO();
        java.util.Map<String, String[]> params = request.getParameterMap();

        int marked = 0;
        int skipped = 0;

        for (String key : params.keySet()) {
            if (key.startsWith("status_")) {
                int studentId = Integer.parseInt(key.substring("status_".length()));
                String status = request.getParameter(key);

                if (attendanceDAO.attendanceExists(studentId, subjectId, date)) {
                    skipped++;
                    continue;
                }

                boolean success = attendanceDAO.markAttendanceOnce(studentId, subjectId, date, status.charAt(0));
                if (success) marked++;
            }
        }

        request.setAttribute("message", "✅ Attendance marked for " + marked + " student(s)."
                + (skipped > 0 ? " (" + skipped + " already had attendance for this date and were skipped.)" : ""));

        // Reload form state
        doGet(request, response);
    }
}