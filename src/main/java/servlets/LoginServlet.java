package servlets;

import java.io.IOException;

import dao.UserDAO;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import model.User;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

	@Override
	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		String username = request.getParameter("username");
		String password = request.getParameter("password");

		UserDAO userDAO = new UserDAO();
		User user = userDAO.login(username, password);

		if (user == null) {
			request.setAttribute("error", "Invalid username or password.");
			request.getRequestDispatcher("index.jsp").forward(request, response);
			return;
		}

		// Create session
		HttpSession session = request.getSession();
		session.setAttribute("userId", user.getUserId());
		session.setAttribute("username", user.getUsername());
		session.setAttribute("role", user.getRole());

		// Redirect based on role
		switch (user.getRole()) {
		case "admin":
			response.sendRedirect("admin/dashboard");
			break;
		case "faculty":
			response.sendRedirect("faculty/dashboard");
			break;
		case "student":
			response.sendRedirect("student/dashboard");
			break;
		default:
			response.sendRedirect("index.jsp");
		}
	}
}