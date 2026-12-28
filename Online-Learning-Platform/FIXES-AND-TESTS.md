# Fixes and verification report — revision 2

This revision is based on the supplied `CV-Projects-fixed.zip`. The original uploaded ZIP was not modified. Changes were made in a separate working copy.

## ML-Classifiers-From-Scratch

- Updated the final Naive Bayes evaluation cell to call `sklearn_confusion_matrix(y_test, pred_test)` consistently with the aliased scikit-learn import.
- The earlier CNN loop variable fix is retained.
- Verified notebook JSON parsing and Python syntax for the changed evaluation cell. The complete notebook, including full MNIST training, was not run end-to-end in this environment.

## Online-Learning-Platform

- `Lesson.getResources()` now initializes a list when loading older JSON lessons where `resources` is absent or null.
- `Course` and `Student` collection getters now safely initialize missing lists from older Gson-loaded records.
- `User` now owns its loaded lists per instance rather than sharing static lists. Search methods load data when needed.
- Sign-up now reloads the latest user file before adding a new student, instructor, or admin, preventing stale list references from dropping accounts.
- Instructor course creation now writes through the instructor's course store and reloads the created-course list. Course deletion uses `removeIf` rather than modifying a list during iteration and removes the course from students' enrolment snapshots.
- Instructor records loaded by Gson can rebuild their course list on demand.
- A first-run administrator is created only when the admin list is empty. Public sign-up cannot create admin accounts. Starter credentials are documented in the project README: `admin@skillforge.local` / `ChangeMe@123`. Change this password before any real deployment.
- `Student` now includes a certificates field. Certificate lookup handles numeric user IDs and retains the stored certificate ID. Certificate writes use a temporary file and replace the JSON file after the write succeeds.
- Old student enrolment snapshots are refreshed from the current course catalogue, preserving each student's existing quiz scores. This restores lessons/quizzes that were added after the student's original enrolment snapshot was saved.
- Quiz scores are stored in each student's `users.json` enrolment snapshot instead of the shared `courses.json` course definition. Course progress is recalculated from student records for instructor-level summaries.
- Instructor analytics now read per-student quiz scores and progress and safely skip lessons without quizzes.
- Lesson IDs are generated from the highest existing lesson ID in the selected course. Adding a question before creating a quiz now displays a warning instead of throwing a null-pointer exception. The update-quiz list handles lessons without quizzes.

## connect4-AI

- No algorithm files were changed in this revision; the prior fixes are retained.
- Re-ran Python bytecode compilation, immediate-win checks across 150 generated positions at depths 1–4, a probability-distribution check, and an Expectiminimax smoke test.

## Player-Rating-Predictor

- No files were changed in this revision. It remains as supplied in the prior fixed archive.

## Verification performed

- Java: `javac -Xlint:unchecked -cp 'lib/*' -d out *.java` completed successfully for all Java sources.
- Java smoke tests on temporary copies verified: first-run admin creation and login hash, instructor account persistence after reload, instructor course persistence after reload, certificate persistence after another user load/save, legacy enrolment hydration, null-quiz lesson handling, safe course deletion, and per-student quiz score isolation.
- Python: all Connect 4 `.py` files passed `py_compile`.
- Connect 4: the AI selected an immediate winning move in all 150 tested positions for search depths 1 through 4. Probability weights summed to 1 and Expectiminimax returned a move in the smoke test.
- Notebook: JSON parsing and syntax validation of the changed Naive Bayes evaluation cell passed.

## Not claimed as fully verified

The Swing interfaces were not manually clicked through end-to-end in a graphical desktop session. The full ML notebook (especially the full MNIST training run) was not executed end-to-end. The Java compile and focused data/logic tests passed, but these do not replace a final manual GUI acceptance test on the target machine.

## Follow-up fix: course ID generation

- `InstructorDashboardFrame.jButton8ActionPerformed()` now reloads `courses.json` before generating an ID.
- For an empty course list it starts at `1000`; otherwise it uses the highest existing course ID plus one. Deleting a course therefore cannot cause an ID collision merely because the course count decreased.
- The handler now stops on empty title/description and displays a success message only after `Createcourse()` and the reload succeed. If creation fails, it displays the exception instead of continuing as if it worked.
- Validation: inspected the changed handler and checked the ID rule against the empty-list and sparse-ID cases. A full Java compile could not be repeated in this extracted ZIP because its `lib` directory contains no dependency JARs (Gson, org.json, JFreeChart, and iText are referenced by the project).
