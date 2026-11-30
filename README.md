# Library Management System

Java + JavaFX + MySQL desktop app.
 Admin and students log in and manage books, students and issued books.

## Folder structure

```
src/
  app/    Main.java          starts the program, login page
  model/  Book, Student, IssuedBook      data classes 
  dao/    DBConnection       MySQL url, user and password (change your password here)
          BookDAO            all SQL for books
          StudentDAO         all SQL for students (and student login check)
          IssueDAO           all SQL for issuing, returning and listing issued books
  ui/     Dashboard, Alerts, AllBooks, AddBook, Students,
          IssueBook, ReturnBook, IssuedBooks      every screen the user sees
sql/
  database.sql               creates the librarian database, tables and sample data
lib/
  mysql-connector-j-x.x.x.jar
  javafx-sdk/                JavaFX SDK (lib and bin folders)
.vscode/                     launch.json, settings.json (used by VS Code to run the project)
```

How the layers work together: `ui` (screens) calls `dao` (SQL), and `dao` gives back `model` objects.
Screens never write SQL, and DAO classes never show pop-ups.

## Setup

1. Install MySQL, JDK 17 or newer, and VS Code with the Java extension pack.
2. Import the database (this creates the `librarian` database for you):
   `mysql -u root -p < sql/database.sql`
3. Open `src/dao/DBConnection.java` and put your MySQL password in `PASSWORD`.
4. Check that `lib` contains the MySQL jar and `javafx-sdk` (with `lib` and `bin` inside it).
5. Open the project folder in VS Code, open `src/app/Main.java` and click Run.

## Logins

- Admin: `admin` / `admin123` (change at the top of `Main.java`)
- Student: roll no + password. Only students in the `students` table can log in
  (the admin adds them in the Students tab).

## Fine rule

14 days free, then Rs 5 per day (change in `model/IssuedBook.java`).
A student cannot be deleted while a book is still not returned.



