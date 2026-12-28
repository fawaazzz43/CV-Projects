package lab7;

import org.json.JSONArray;
import org.json.JSONObject;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;

public class Courses {
    private static ArrayList<Course> courses = new ArrayList<>();
    private final String fileName;

    public Courses(String fileName) {
        this.fileName = fileName;
    }

    public ArrayList<Course> getCourses() {
        return courses;
    }

    public void load() throws IOException {
        ArrayList<Course> loaded = new ArrayList<>();
        String json = new String(Files.readAllBytes(Paths.get(fileName)), StandardCharsets.UTF_8);
        if (json.trim().isEmpty() || json.trim().equals("[]")) {
            courses = loaded;
            return;
        }

        JSONArray array = new JSONArray(json);
        for (int i = 0; i < array.length(); i++) {
            JSONObject obj = array.getJSONObject(i);
            Course course = new Course(obj.optInt("courseId"),
                    obj.optString("title"), obj.optString("description"),
                    obj.optInt("instructorId"), obj.optString("status", "PENDING"));
            course.setNumberOflessons(obj.optInt("numberOflessons", 0));
            course.setProgress(obj.optDouble("progress", 0.0));

            JSONArray lessons = obj.optJSONArray("lessons");
            if (lessons != null) {
                for (int j = 0; j < lessons.length(); j++) {
                    JSONObject lessonObj = lessons.optJSONObject(j);
                    if (lessonObj == null) continue;

                    Quiz quiz = null;
                    JSONObject quizObj = lessonObj.optJSONObject("quiz");
                    if (quizObj != null) {
                        quiz = new Quiz(quizObj.optString("title"),
                                quizObj.optInt("numberOfQuestions"));
                        quiz.setScore(quizObj.optInt("score", 0));
                        JSONArray questions = quizObj.optJSONArray("questions");
                        if (questions != null) {
                            for (int q = 0; q < questions.length(); q++) {
                                JSONObject questionObj = questions.optJSONObject(q);
                                if (questionObj == null) continue;
                                JSONArray optionArray = questionObj.optJSONArray("options");
                                String[] options = new String[optionArray == null ? 0 : optionArray.length()];
                                for (int k = 0; k < options.length; k++) options[k] = optionArray.optString(k);
                                quiz.addQuestion(new Questions(questionObj.optString("questionText"),
                                        questionObj.optString("correctAnswer"), options,
                                        questionObj.optInt("QuestionsId", questionObj.optInt("questionsId"))));
                            }
                        }
                    }

                    Lesson lesson = new Lesson(lessonObj.optInt("lessonId"),
                            lessonObj.optString("title"), lessonObj.optString("content"), quiz);
                    JSONArray resources = lessonObj.optJSONArray("resources");
                    if (resources != null) {
                        for (int r = 0; r < resources.length(); r++) lesson.addResource(resources.optString(r));
                    }
                    course.getLessons().add(lesson);
                }
            }

            JSONArray enrolled = obj.optJSONArray("studentsIncourse");
            if (enrolled != null) {
                for (int j = 0; j < enrolled.length(); j++) {
                    JSONObject studentObj = enrolled.optJSONObject(j);
                    if (studentObj == null) continue;
                    course.AddStudent(new Student(studentObj.optInt("userId"),
                            studentObj.optString("role", "student"),
                            studentObj.optString("username"), studentObj.optString("email"),
                            studentObj.optString("passwordHash")));
                }
            }
            loaded.add(course);
        }
        courses = loaded;
    }

    public void addCourse(Course course) {
        courses.add(course);
    }

    public void deleteCourse(Course course) {
        courses.remove(course);
    }

    public void SaveToJsonCourses() throws IOException {
        JSONArray array = new JSONArray();
        for (Course course : courses) {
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

            JSONArray students = new JSONArray();
            for (Student student : course.getStudentsIncourse()) {
                JSONObject studentObj = new JSONObject();
                studentObj.put("userId", student.getUserId());
                studentObj.put("username", student.getUsername());
                studentObj.put("email", student.getEmail());
                studentObj.put("passwordHash", student.getPasswordHash());
                studentObj.put("role", student.getRole());
                students.put(studentObj);
            }
            courseObj.put("studentsIncourse", students);
            array.put(courseObj);
        }
        Files.write(Paths.get(fileName), array.toString(4).getBytes(StandardCharsets.UTF_8),
                StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
    }

    public void UpdateStudentOfCourse(Course course, Student student) {
        for (Course current : courses) {
            if (current.getCourseId() == course.getCourseId()) {
                boolean exists = current.getStudentsIncourse().stream()
                        .anyMatch(s -> s.getUserId() == student.getUserId());
                if (!exists) current.AddStudent(student);
                break;
            }
        }
    }
}
