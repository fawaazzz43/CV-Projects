package lab7;

import org.json.JSONArray;
import org.json.JSONObject;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.nio.file.Path;
import java.util.ArrayList;

public class CertificateManager {
    private static final String USERS_FILE = "users.json";

    public static ArrayList<Certificate> getCertificates(String studentID) throws Exception {
        ArrayList<Certificate> result = new ArrayList<>();
        JSONObject root = readUsers();
        JSONArray students = root.optJSONArray("students");
        if (students == null) return result;
        for (int i = 0; i < students.length(); i++) {
            JSONObject student = students.optJSONObject(i);
            if (student == null || !studentID.equals(String.valueOf(student.opt("userId")))) continue;
            JSONArray certs = student.optJSONArray("certificates");
            if (certs == null) return result;
            for (int j = 0; j < certs.length(); j++) {
                JSONObject cert = certs.optJSONObject(j);
                if (cert == null) continue;
                Certificate item = new Certificate(cert.optString("certificateID"),
                        cert.optString("studentID", studentID), cert.optString("courseID"),
                        cert.optString("courseTitle"), cert.optString("issueDate"));
                result.add(item);
            }
            break;
        }
        return result;
    }

    public static void addCertificate(String studentID, Certificate certificate) throws Exception {
        JSONObject root = readUsers();
        JSONArray students = root.optJSONArray("students");
        if (students == null) throw new IllegalStateException("No students array in users.json");
        boolean found = false;
        for (int i = 0; i < students.length(); i++) {
            JSONObject student = students.optJSONObject(i);
            if (student == null || !studentID.equals(String.valueOf(student.opt("userId")))) continue;
            found = true;
            JSONArray certs = student.optJSONArray("certificates");
            if (certs == null) certs = new JSONArray();
            for (int j = 0; j < certs.length(); j++) {
                JSONObject old = certs.optJSONObject(j);
                if (old != null && certificate.getCourseID().equals(old.optString("courseID"))) return;
            }
            JSONObject item = new JSONObject();
            item.put("certificateID", certificate.getCertificateID());
            item.put("studentID", certificate.getStudentID());
            item.put("courseID", certificate.getCourseID());
            item.put("courseTitle", certificate.getCourseTitle());
            item.put("issueDate", certificate.getIssueDate());
            certs.put(item);
            student.put("certificates", certs);
            break;
        }
        if (!found) throw new IllegalArgumentException("Student not found: " + studentID);
        writeUsers(root);
    }

    private static JSONObject readUsers() throws Exception {
        Path path = Paths.get(USERS_FILE);
        if (!Files.exists(path)) throw new IllegalStateException("users.json was not found");
        return new JSONObject(new String(Files.readAllBytes(path), StandardCharsets.UTF_8));
    }

    private static void writeUsers(JSONObject root) throws Exception {
        Path target = Paths.get(USERS_FILE);
        Path temporary = Paths.get(USERS_FILE + ".tmp");
        Files.write(temporary, root.toString(4).getBytes(StandardCharsets.UTF_8));
        try {
            Files.move(temporary, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (java.nio.file.AtomicMoveNotSupportedException ex) {
            Files.move(temporary, target, StandardCopyOption.REPLACE_EXISTING);
        }
    }
}
