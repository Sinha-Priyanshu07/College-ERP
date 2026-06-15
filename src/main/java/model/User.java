package model;

public class User {
	private int userId;
	private String username;
	private String password;
	private String role;

	// Constructor
	public User(int userId, String username, String password, String role) {
		this.userId = userId;
		this.username = username;
		this.password = password;
		this.role = role;
	}

	// Getters
	public int getUserId() {
		return userId;
	}

	public String getUsername() {
		return username;
	}

	public String getPassword() {
		return password;
	}

	public String getRole() {
		return role;
	}

	@Override
	public String toString() {
		return "User[" + username + " | Role: " + role + "]";
	}
}