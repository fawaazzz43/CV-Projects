package lab7;
import com.google.gson.JsonObject;
import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;

public class Student {
    int userId;
    String role;
    String username;
    String email;
    String passwordHash;
    ArrayList<Course> enrolledCourses;
    ArrayList<Certificate> certificates = new ArrayList<>();

    public Student(int userId, String role, String username, String email, String passwordHash) {
        this.userId = userId;
        this.role = role;
        this.username = username;
        this.email = email;
        this.passwordHash = passwordHash;

        this.enrolledCourses = new ArrayList<>();
    }

    public ArrayList<Course> search(String word) {
        try {
            Courses courseStore = new Courses("courses.json");
            courseStore.load();
            ArrayList<Course> matches = new ArrayList<>();
            String term = word == null ? "" : word.trim().toLowerCase();
            for (Course course : courseStore.getCourses()) {
                if ("APPROVED".equalsIgnoreCase(course.getStatus())
                        && course.getTitle().toLowerCase().contains(term)) {
                    matches.add(course);
                }
            }
            return matches;
        } catch (Exception e) {
            System.err.println("Unable to search courses: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public void enroll(Course course) throws IOException {
        if (course == null) return;
        boolean alreadyEnrolled = getEnrolledCourses().stream()
                .anyMatch(existing -> existing.getCourseId() == course.getCourseId());
        if (!alreadyEnrolled) getEnrolledCourses().add(course);

        Courses courseStore = new Courses("courses.json");
        courseStore.load();
        courseStore.UpdateStudentOfCourse(course, this);
        courseStore.SaveToJsonCourses();
        updateUserInUsersFile();
    }

    private void updateUserInUsersFile() {
        try {
            String content = new String(Files.readAllBytes(Paths.get("users.json")));
            JSONObject root = new JSONObject(content);
            JSONArray students = root.optJSONArray("students");
            if (students == null) return;

            for (int i = 0; i < students.length(); i++) {
                JSONObject studentObj = students.getJSONObject(i);
                if (studentObj.optInt("userId") != this.userId) continue;

                JSONArray enrolled = new JSONArray();
                for (Course course : getEnrolledCourses()) {
                    JSONObject courseObj = new JSONObject();
                    courseObj.put("courseId", course.getCourseId());
                    courseObj.put("title", course.getTitle());
                    courseObj.put("description", course.getDescription());
                    courseObj.put("instructorId", course.getInstructorId());
                    courseObj.put("status", course.getStatus());
                    courseObj.put("numberOflessons", course.getNumberOflessons());
                    courseObj.put("progress", course.getProgress());

                    JSONArray lessons = new JSONArray();
                    for (Lesson lesson : course.getLessons()) {
                        JSONObject lessonObj = new JSONObject();
                        lessonObj.put("lessonId", lesson.getLessonId());
                        lessonObj.put("title", lesson.getTitle());
                        lessonObj.put("content", lesson.getContent());
                        JSONArray resources = new JSONArray();
                        for (String resource : lesson.getResources()) resources.put(resource);
                        lessonObj.put("resources", resources);

                        Quiz quiz = lesson.getQuiz();
                        if (quiz == null) {
                            lessonObj.put("quiz", JSONObject.NULL);
                        } else {
                            JSONObject quizObj = new JSONObject();
                            quizObj.put("title", quiz.getTitle());
                            quizObj.put("numberOfQuestions", quiz.getNumberOfQuestions());
                            quizObj.put("score", quiz.getScore());
                            JSONArray questions = new JSONArray();
                            for (Questions question : quiz.getQuestions()) {
                                JSONObject questionObj = new JSONObject();
                                questionObj.put("QuestionsId", question.getQuestionsId());
                                questionObj.put("questionText", question.getQuestionText());
                                questionObj.put("correctAnswer", question.getCorrectAnswer());
                                questionObj.put("options", new JSONArray(question.getOptions() == null
                                        ? new String[0] : question.getOptions()));
                                questions.put(questionObj);
                            }
                            quizObj.put("questions", questions);
                            lessonObj.put("quiz", quizObj);
                        }
                        lessons.put(lessonObj);
                    }
                    courseObj.put("lessons", lessons);
                    enrolled.put(courseObj);
                }
                studentObj.put("enrolledCourses", enrolled);
                break;
            }

            Files.write(Paths.get("users.json"), root.toString(4).getBytes(),
                    StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
        } catch (Exception e) {
            throw new RuntimeException("Could not update enrolled courses", e);
        }
    }

    public void saveProgress() {
        updateUserInUsersFile();
        try {
            User userStore = new User("users.json");
            userStore.load();
            Courses catalog = new Courses("courses.json");
            catalog.load();

            for (Course catalogCourse : catalog.getCourses()) {
                double totalProgress = 0.0;
                int enrolledCount = 0;
                for (Student savedStudent : userStore.getStudents()) {
                    for (Course enrolled : savedStudent.getEnrolledCourses()) {
                        if (enrolled.getCourseId() == catalogCourse.getCourseId()) {
                            totalProgress += enrolled.getProgress();
                            enrolledCount++;
                            break;
                        }
                    }
                }
                catalogCourse.setProgress(enrolledCount == 0 ? 0.0 : totalProgress / enrolledCount);
            }
            catalog.SaveToJsonCourses();
        } catch (Exception ex) {
            System.err.println("Could not update course progress summary: " + ex.getMessage());
        }
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public ArrayList<Course> getEnrolledCourses() {
        if (enrolledCourses == null) enrolledCourses = new ArrayList<>();
        return enrolledCourses;
    }

    public ArrayList<Certificate> getCertificates() {
        if (certificates == null) certificates = new ArrayList<>();
        return certificates;
    }

    /** Refreshes old enrolment snapshots with the current course content while
     * keeping this student's quiz scores and progress. */
    public void refreshEnrolledCoursesFromCatalog() throws IOException {
        Courses catalog = new Courses("courses.json");
        catalog.load();
        ArrayList<Course> refreshed = new ArrayList<>();
        for (Course oldCourse : getEnrolledCourses()) {
            Course source = null;
            for (Course candidate : catalog.getCourses()) {
                if (candidate.getCourseId() == oldCourse.getCourseId()) {
                    source = candidate;
                    break;
                }
            }
            if (source == null) { refreshed.add(oldCourse); continue; }
            Course copy = new Course(source.getCourseId(), source.getTitle(), source.getDescription(),
                    source.getInstructorId(), source.getStatus());
            copy.setNumberOflessons(source.getNumberOflessons());
            copy.setProgress(oldCourse.getProgress());
            for (Lesson sourceLesson : source.getLessons()) {
                Lesson lessonCopy = new Lesson(sourceLesson.getLessonId(), sourceLesson.getTitle(),
                        sourceLesson.getContent(), copyQuiz(sourceLesson.getQuiz()));
                for (String resource : sourceLesson.getResources()) lessonCopy.addResource(resource);
                for (Lesson oldLesson : oldCourse.getLessons()) {
                    if (oldLesson.getLessonId() == sourceLesson.getLessonId()
                            && oldLesson.getQuiz() != null && lessonCopy.getQuiz() != null) {
                        lessonCopy.getQuiz().setScore(oldLesson.getQuiz().getScore());
                        break;
                    }
                }
                copy.getLessons().add(lessonCopy);
            }
            refreshed.add(copy);
        }
        enrolledCourses = refreshed;
    }

    private Quiz copyQuiz(Quiz source) {
        if (source == null) return null;
        Quiz copy = new Quiz(source.getTitle(), source.getNumberOfQuestions());
        copy.setScore(source.getScore());
        for (Questions q : source.getQuestions()) {
            copy.addQuestion(new Questions(q.getQuestionText(), q.getCorrectAnswer(),
                    q.getOptions() == null ? new String[0] : q.getOptions().clone(), q.getQuestionsId()));
        }
        return copy;
    }


    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }
}