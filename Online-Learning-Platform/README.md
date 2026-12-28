# Online Learning & Certification Platform

A desktop learning platform in Java. Students sign up, enrol in courses, take quizzes, and get a PDF
certificate when they finish. Instructors create courses and lessons and follow their students'
results. Admins manage the accounts. The interface is built with Swing and everything is persisted to
JSON files.

This is the Programming 2 project from the Faculty of Engineering, Alexandria University. It was
delivered across two assignments (Lab 7 and Lab 8) and is kept here as the single project it became:
25 Java files, about 6,200 lines.

## Features

**Accounts**
Sign up and log in as a student, an instructor or an admin. Passwords are hashed with SHA-256 before
they are written to disk, and `Login` resolves the account type so the right dashboard opens.

**Courses and lessons**
Instructors create courses, add lessons to them, and publish them so students can enrol. Each course
keeps its own lesson list and enrolled students.

**Quizzes**
Each course has a question bank. A student's attempt is scored automatically and the result is stored
against their account.

**Certificates**
When a student completes a course, the platform generates a PDF certificate with iText, with the
student's name, the course, and the date.

**Dashboards**
Three separate homes: `StudentDashboardFrame`, `InstructorDashboardFrame` and `adminFrame`. The
results view draws a bar chart with JFreeChart.

**Storage**
Two JSON files, `users.json` and `courses.json`, read at start-up and rewritten on every change, with
Gson and org.json doing the serialisation.

## Structure

| File | Role |
|---|---|
| `LoginFrame.java` | **Entry point**, the login window |
| `SignUpFrame.java`, `SignUp.java` | Registration and the SHA-256 hashing |
| `Login.java` | Credential check against the loaded users |
| `User.java`, `Student.java`, `Instructor.java`, `admin.java` | Account model |
| `StudentDashboardFrame.java` | Student home |
| `InstructorDashboardFrame.java` | Instructor home (the largest class in the project) |
| `adminFrame.java` | Admin home |
| `Course.java`, `Courses.java`, `Lesson.java` | Course model and course list |
| `CourseWindow.java`, `CourseWindowMine.java` | Course view |
| `Quiz.java`, `Quizes.java`, `Questions.java`, `QuizFram.java` | Quiz engine |
| `Certificate.java`, `CertificateGUI.java`, `CertificateGenerator.java`, `CertificateManager.java` | PDF certificates |
| `ChartFrame.java` | Results chart |
| `users.json`, `courses.json` | Persisted data |

## How to run

You only need a **JDK 17 or newer**, the project uses switch arrows, which need Java 14+. The five
libraries it uses are already in `lib/`:

- **Gson** 2.11.0: `lib/gson-2.11.0.jar`
- **org.json** 20240303: `lib/json-20240303.jar`
- **JFreeChart** 1.5.4: `lib/jfreechart-1.5.4.jar`
- **iText 5** 5.5.13.3: `lib/itextpdf-5.5.13.3.jar`
- **AbsoluteLayout** (NetBeans): `lib/AbsoluteLayout-RELEASE130.jar`, used only by
  `InstructorDashboardFrame` for its generated layout

From this folder:

```bash
# Windows
javac -cp "lib/*" -d out *.java
java  -cp "out;lib/*" lab7.LoginFrame

# macOS / Linux
javac -cp "lib/*" -d out *.java
java  -cp "out:lib/*" lab7.LoginFrame
```

In IntelliJ IDEA, open the folder as a project, then **File → Project Structure → Libraries → +**
and add the five jars from `lib/`. The run configuration's main class is `lab7.LoginFrame`.

Two things that will trip you up if you skip them:

- Every class is in package `lab7`, a name left over from the first half of the project, so the entry
  point is `lab7.LoginFrame` and not `LoginFrame`.
- `users.json` and `courses.json` are resolved relative to the working directory, so start the program
  from the folder that contains them.

## How the project was put together

The work was set over two assignments, and this repository is the two halves joined into one:

- **Lab 7** built the base: the account model, sign-up, courses, lessons and the student dashboard.
- **Lab 8** extended it into the full platform: the login screen, the admin and instructor dashboards,
  quizzes with automatic scoring, PDF certificates and the results chart.

The second half reworked the classes it inherited, so where a file exists in both halves this
repository keeps the later version and the two are never mixed. I checked that every project class
referenced from any file exists in this folder and that every static call resolves to a method defined
here, so the set is complete as it stands.

## Known issues and what I would do next

- **No build file.** The jars are committed in `lib/` instead. Moving this to Maven or Gradle would
  make it build with one command and stop the jars living in the repository.
- **Leftover files.** `CourseWindowMine.java` and `QuizFram.java` (note the typo) look like earlier
  attempts kept alongside the versions in use, and there are extra `main` methods besides the login
  window. They should be deleted once the build is confirmed.
- **Hardcoded paths.** Two absolute Windows paths (`D:\programming\java\...`) survive as comments
  and should be deleted outright.
- **Package name.** `lab7` no longer describes the project.
- **JSON instead of a database.** There is no concurrent access and no transactions; a small SQLite
  layer would fix both.
- **No tests.** The certificate and quiz-scoring logic in particular would benefit from unit tests.
