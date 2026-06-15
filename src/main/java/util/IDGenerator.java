package util;

public class IDGenerator {

	/**
	 * Generates student ID Format:
	 * [CollegeCode][SessionStartYY][SessionEndYY][RollNo] Example: AC + 21 + 24 +
	 * 12 = AC212412
	 */
	public static String generateStudentID(String collegeCode, int sessionStart, int sessionEnd, String rollNo) {

		String startYY = String.valueOf(sessionStart).substring(2); // 2021 → 21
		String endYY = String.valueOf(sessionEnd).substring(2); // 2024 → 24

		return collegeCode.toUpperCase() + startYY + endYY + rollNo;
		// AC + 21 + 24 + 12 = AC212412
	}
}