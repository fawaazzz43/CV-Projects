package lab7;
/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

import java.io.IOException;
import java.util.ArrayList;

/**
 *
 * @author mahmoud-elzankalony
 */
public class Instructor{
    private int userId ;
    private String role ;
    private String username ;
    private String email ;
    private String passwordHash ;

    ArrayList<Course> createdCourses = new ArrayList<>();
    Courses courses = new Courses("courses.json");
      User user=new User("users.json");

    public String getRole() {
        return role;
    }

    public String getUsername() {
        return username;
    }

    public ArrayList<Course> getCreatedCourses() {
        if (createdCourses == null) createdCourses = new ArrayList<>();
        if (courses == null) courses = new Courses("courses.json");
        try {
            courses.load();
            refreshCreatedCourses();
        } catch (IOException ex) {
            System.err.println("Could not load instructor courses: " + ex.getMessage());
        }
        return createdCourses;
    }

    public Courses getCourses() {
        if (courses == null) courses = new Courses("courses.json");
        return courses;
    }

    public User getUser() {
        if (user == null) user = new User("users.json");
        return user;
    }
    public Instructor(int userId, String role, String username, String email, String passwordHash) throws IOException
    {
        this.userId = userId;
        this.role = role;
        this.username = username;
        this.email = email;
        this.passwordHash = passwordHash;
        courses.load();
        refreshCreatedCourses();
    }

    private void refreshCreatedCourses() {
        if (createdCourses == null) createdCourses = new ArrayList<>();
        if (courses == null) courses = new Courses("courses.json");
        createdCourses.clear();
        for (Course course : courses.getCourses()) {
            if (course.getInstructorId() == this.userId) createdCourses.add(course);
        }
    }

    public void Createcourse(int courseId, String title, String description) throws IOException {
        courses.load();
        for (Course existing : courses.getCourses()) {
            if (existing.getCourseId() == courseId) throw new IOException("Course ID already exists.");
        }
        Course course = new Course(courseId, title, description, this.userId, "PENDING");
        courses.addCourse(course);
        courses.SaveToJsonCourses();
        refreshCreatedCourses();
    }

    public void Editcourse(Course course, int courseId, String title, String description, int instructorId) throws IOException
    {
        Courses courses = new Courses("courses.json");
        Course cu = null;
        User user=new User("users.json");
                user.load();
                courses.load();
                refreshCreatedCourses();
          for(Course c: this.createdCourses)
              if(c.getCourseId()==(course.getCourseId()))
                   cu=c;
        if(!title.equals("")){
            course.setTitle(title);
            cu.setTitle(title);}
        if(!description.equals("")){
            course.setDescription(description);
            cu.setDescription(description);}
        
        courses.SaveToJsonCourses();
        user.save();
        courses.load();
        refreshCreatedCourses();
    }
    public void deleteCourse(int courseId) throws IOException {
        courses.load();
        courses.getCourses().removeIf(course -> course.getCourseId() == courseId
                && course.getInstructorId() == this.userId);
        courses.SaveToJsonCourses();

        User store = new User("users.json");
        store.load();
        for (Student student : store.getStudents()) {
            student.getEnrolledCourses().removeIf(course -> course.getCourseId() == courseId);
        }
        store.save();
        refreshCreatedCourses();
    }

    public void Createlesson(Course course, int lessonId, String title, String content, Quiz quiz) throws IOException {
        courses.load();
        refreshCreatedCourses();
        Course target = null;
        for (Course current : createdCourses) {
            if (current.getCourseId() == course.getCourseId()) {
                target = current;
                break;
            }
        }
        if (target == null) throw new IOException("Course not found for this instructor.");
        for (Lesson current : target.getLessons()) {
            if (current.getLessonId() == lessonId) throw new IOException("Lesson ID already exists.");
        }
        target.getLessons().add(new Lesson(lessonId, title, content, quiz));
        courses.SaveToJsonCourses();
        refreshCreatedCourses();
    }

    public void Editlesson(Course course, Lesson lesson, int lessonId, String title, String content) throws IOException {
        courses.load();
        refreshCreatedCourses();
        Lesson target = null;
        for (Course current : createdCourses) {
            if (current.getCourseId() != course.getCourseId()) continue;
            for (Lesson savedLesson : current.getLessons()) {
                if (savedLesson.getLessonId() == lessonId) {
                    target = savedLesson;
                    break;
                }
            }
        }
        if (target == null) throw new IOException("Lesson not found.");
        if (title != null && !title.isEmpty()) target.setTitle(title);
        if (content != null && !content.isEmpty()) target.setContent(content);
        courses.SaveToJsonCourses();
        refreshCreatedCourses();
    }

    public void Deletelesson(Course course, int lessonId) throws IOException {
        courses.load();
        refreshCreatedCourses();
        for (Course current : createdCourses) {
            if (current.getCourseId() != course.getCourseId()) continue;
            current.getLessons().removeIf(lesson -> lesson.getLessonId() == lessonId);
            break;
        }
        courses.SaveToJsonCourses();
        refreshCreatedCourses();
    }

    public void EditQuiz(Course course,Lesson lesson,Quiz quiz,int quizID,String title,int numberOfQuestions) throws IOException
    {
        Courses courses = new Courses("courses.json");
    User user=new User("users.json");
    for(Course c : createdCourses)
            if(c.getCourseId()==course.getCourseId()){
               for(Lesson l :c.getLessons())
                   if(l.getLessonId()==lesson.getLessonId()){
                       l.setQuiz(lesson.getQuiz());
                       break;}
               break;}
        if(!title.equals(""))
            quiz.setTitle(title);
        if(numberOfQuestions != 0)
            quiz.setNumberOfQuestions(numberOfQuestions);
        user.save();
        courses.SaveToJsonCourses();
        courses.load();
        refreshCreatedCourses();
    }
    public void EditQuestions(Course course,Lesson lesson,Quiz quiz,Questions questions,String questionText, String correctAnswer, String[] options) throws IOException
    {
        Courses courses = new Courses("courses.json");
    User user=new User("users.json");
    for(Course c : createdCourses)
            if(c.getCourseId()==course.getCourseId()){
               for(Lesson l :c.getLessons())
                   if(l.getLessonId()==lesson.getLessonId()){
                      for(Questions q :l.getQuiz().getQuestions())
                          if(q.getQuestionsId()==questions.getQuestionsId()){
                              q=questions;
                              break;}
                       break;}
               break;}
        if(!questionText.equals(""))
            questions.setQuestionText(questionText);
        if(!correctAnswer.equals(""))
            questions.setCorrectAnswer(correctAnswer);
        if(options != null) {
            String[] updatedOptions = questions.getOptions() == null
                    ? new String[options.length] : questions.getOptions().clone();
            for (int i = 0; i < options.length && i < updatedOptions.length; i++) {
                if (options[i] != null && !options[i].isEmpty()) updatedOptions[i] = options[i];
            }
            questions.setOptions(updatedOptions);
        }
        user.save();
        courses.SaveToJsonCourses();
        courses.load();
        refreshCreatedCourses();
    }
    public void DeleteQuestions(Course course,Lesson lesson,Quiz quiz,Questions questions) throws IOException
    {
    Courses courses = new Courses("courses.json");
    User user=new User("users.json");
    for(Course c : createdCourses)
            if(c.getCourseId()==course.getCourseId()){
               for(Lesson l :c.getLessons())
                   if(l.getLessonId()==lesson.getLessonId()){
                      for(Questions q :l.getQuiz().getQuestions())
                          if(q.getQuestionsId()==questions.getQuestionsId()){
                              l.getQuiz().getQuestions().remove(q);
                              break;}
                       break;}
               break;}
    quiz.getQuestions().remove(questions);
    user.save();
        courses.SaveToJsonCourses();
        courses.load();
        refreshCreatedCourses();
    }
    public int getUserId()
    {
        return userId;
    }

    public String getEmail()
    {
        return email;
    }

    public String getPasswordHash()
    {
        return passwordHash;
    }
}
