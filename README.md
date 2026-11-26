# Student Information Management System (Java Swing + SQLite)

## Run
- Install JDK 8 or higher (check with `javac -version`).
- Windows: double-click `run.bat`. Linux/Mac: `./run.sh`
- Database file `sims.db` is created automatically on first run.

## Logins
| Role    | Username / Password        | Access |
|---------|----------------------------|--------|
| Admin   | admin / admin123           | Everything |
| Teacher | teacher / teacher123       | View students, attendance, marks, reports |
| Student | roll no / roll no          | Own profile, marks, attendance, fees (account auto-created when admin adds student) |

## Modules
Login, Students (add/update/delete/search), Courses, Attendance (date-wise),
Marks, Fees (payments and dues), Reports (CSV export, opens in Excel), My Details (student view).

## Structure
`src/sims/` - Main, Db (JDBC + schema), Ui (helpers), LoginFrame, DashboardFrame,
StudentPanel, CoursesPanel, AttendancePanel, MarksPanel, FeesPanel, ReportsPanel, MyDetailsPanel

## Database tables
users, courses, students, attendance, marks, fees (foreign keys with cascade delete)
