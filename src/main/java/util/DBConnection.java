package util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {
	private static final String URL = "jdbc:mariadb://localhost:3306/college_erp";
	private static final String USER = "root";
	private static final String PASSWORD = "ps007"; // your MariaDB password

	public static Connection getConnection() {
		Connection con = null;
		try {
			Class.forName("org.mariadb.jdbc.Driver");
			con = DriverManager.getConnection(URL, USER, PASSWORD);
		} catch (ClassNotFoundException e) {
			System.out.println("MariaDB Driver not found: " + e.getMessage());
		} catch (SQLException e) {
			System.out.println("Connection failed: " + e.getMessage());
		}
		return con;
	}
}