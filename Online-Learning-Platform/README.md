# Online Learning Platform

A Java Swing desktop application for an online learning platform. It includes login and sign-up screens, student and instructor areas, course and quiz features, and certificate-related classes.

## Requirements

- JDK 17 or newer
- The JAR files already included in the `lib` folder

No external build tool is required. The project can be compiled directly with `javac`.

## Compile

Open a terminal in this folder and create an output directory:

```bash
mkdir -p out
javac -cp "lib/*" -d out *.java
```

On Windows Command Prompt, use:

```bat
if not exist out mkdir out
javac -cp "lib/*" -d out *.java
```

## Run

On Linux or macOS:

```bash
java -cp "out:lib/*" lab7.LoginFrame
```

On Windows:

```bat
java -cp "out;lib/*" lab7.LoginFrame
```

The login window is the main entry point. Run the commands while your terminal is in this folder so the application can find `users.json` and `courses.json`.

## Project files

- `LoginFrame.java` and `SignUpFrame.java` provide the login and registration screens.
- `StudentDashboardFrame.java` and `InstructorDashboardFrame.java` provide the main user dashboards.
- `adminFrame.java` contains the admin screen.
- `Course.java`, `Courses.java`, `Lesson.java`, and `Quiz.java` handle course content.
- `Certificate*.java` contains certificate-related code.
- `lib/` contains the libraries used by the application.

The JSON files in this folder are used to store the sample users and course data. Keep them beside the application when running it.

## First administrator account

If `users.json` does not contain an administrator yet, the application creates one on first load:

- Email: `admin@skillforge.local`
- Password: `ChangeMe@123`

Administrator registration is disabled on the public sign-up form. Change the initial password before using this project with real users. The starter account is intended only for local/demo setup.
