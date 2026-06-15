package servlets;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import dao.UserDAO;
import java.io.IOException;

@WebServlet("/changePassword")
public class ChangePasswordServlet extends HttpServlet {

    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null) {
            response.sendRedirect("index.jsp");
            return;
        }

        request.getRequestDispatcher("/changePassword.jsp").forward(request, response);
    }

    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session == null) {
            response.sendRedirect("index.jsp");
            return;
        }

        int userId = (int) session.getAttribute("userId");
        String currentPassword = request.getParameter("currentPassword");
        String newPassword = request.getParameter("newPassword");
        String confirmPassword = request.getParameter("confirmPassword");

        UserDAO userDAO = new UserDAO();

        if (!userDAO.verifyPassword(userId, currentPassword)) {
            request.setAttribute("error", "Current password is incorrect.");
        } else if (newPassword.length() < 4) {
            request.setAttribute("error", "New password must be at least 4 characters.");
        } else if (!newPassword.equals(confirmPassword)) {
            request.setAttribute("error", "New password and confirmation do not match.");
        } else {
            boolean success = userDAO.changePassword(userId, newPassword);
            if (success) {
                request.setAttribute("message", "✅ Password changed successfully!");
            } else {
                request.setAttribute("error", "Failed to change password.");
            }
        }

        request.getRequestDispatcher("/changePassword.jsp").forward(request, response);
    }
}