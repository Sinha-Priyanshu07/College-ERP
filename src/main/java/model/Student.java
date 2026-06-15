// src/model/Student.java
package model;

public class Student {
	private int studentId;
	private String name;
	private String generatedId;
	private String course;
	private String branch;
	private int semester;
	private String collegeCode;
	private int sessionStart;
	private int sessionEnd;
	private String rollNo;

	public Student(int studentId, String name, String generatedId, String course, String branch, int semester,
			String collegeCode, int sessionStart, int sessionEnd, String rollNo) {
		this.studentId = studentId;
		this.name = name;
		this.generatedId = generatedId;
		this.course = course;
		this.branch = branch;
		this.semester = semester;
		this.collegeCode = collegeCode;
		this.sessionStart = sessionStart;
		this.sessionEnd = sessionEnd;
		this.rollNo = rollNo;
	}

	public int getStudentId() {
		return studentId;
	}

	public String getName() {
		return name;
	}

	public String getGeneratedId() {
		return generatedId;
	}

	public String getCourse() {
		return course;
	}

	public String getBranch() {
		return branch;
	}

	public int getSemester() {
		return semester;
	}

	public String getCollegeCode() {
		return collegeCode;
	}

	public int getSessionStart() {
		return sessionStart;
	}

	public int getSessionEnd() {
		return sessionEnd;
	}

	public String getRollNo() {
		return rollNo;
	}

	@Override
	public String toString() {
		return "Student[" + generatedId + " | " + name + " | " + course + " | Sem " + semester + " | Session "
				+ sessionStart + "-" + sessionEnd + "]";
	}
}