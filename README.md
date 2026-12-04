# School Management System (Android Java + Supabase)

A clean, beginner-friendly native Android application written in **Java** and **XML**, backed by **Supabase PostgreSQL** via the Supabase REST API and **OkHttp**.

This project is designed as a practical demonstration of software engineering fundamentals: Object-Oriented Programming (OOP), separation of concerns, relational database design, Android development, and Git version control.

---

## Features

### Dashboard
- Live totals for **Students**, **Teachers**, **Parents**, and **Classes**.
- Pull-to-refresh and quick navigation to each module.

### Students Module
- Register a new student and assign them to a school class and a parent/guardian.
- View all students with their admission number, assigned class, and parent.
- View student details (including parent name and phone number).
- Edit student information, class assignment, and parent assignment.
- Delete a student with confirmation.

### Teachers Module
- Register a new teacher with their subject.
- View all teachers.
- View teacher details.
- Edit teacher information.
- Delete a teacher with confirmation.

### Parents Module
- Register a parent/guardian with phone number, email, and home address.
- View all parents.
- View parent details and all students linked to that parent.
- Edit or delete a parent.

### Classes Module
- Create a school class and assign a responsible teacher.
- View all classes with their assigned teacher.
- View class details, including the responsible teacher and all students enrolled in that class.
- Assign or change the teacher responsible for a class.

---

## Technology Stack

- **Language:** Java (Java 17)
- **UI:** Native Android XML layouts + Material Design 3
- **Database:** Supabase PostgreSQL
- **Networking:** OkHttp + Supabase REST API (PostgREST)
- **JSON Parsing:** Gson
- **Build System:** Gradle (Android Studio project structure)
- **Version Control:** Git & GitHub

---

## Architecture

The project uses a simple, readable separation of responsibilities:

```text
app/src/main/java/com/schoolmanagement/app/
├── models/          # Java OOP entities (Person, Student, Teacher, SchoolClass)
├── repositories/    # Database operations separated from UI
├── adapters/        # RecyclerView adapters for Students, Teachers, Classes
├── activities/      # Android screens and user interactions
└── utils/           # SupabaseClient (OkHttp) and ValidationUtils
```

### OOP Concepts Demonstrated
- **Abstraction:** `Person.java` is an `abstract` base class that cannot be instantiated directly.
- **Inheritance:** `Student`, `Teacher`, and `Parent` all `extend Person`, inheriting `id`, `firstName`, `lastName`, and `getFullName()`.
- **Encapsulation:** All model fields are `private` with public constructors, getters, and setters.
- **Polymorphism:** `Student`, `Teacher`, and `Parent` each override `Person.getRoleDescription()` to provide role-specific descriptions.

---

## Database Relationships

The PostgreSQL schema in [`supabase/schema.sql`](supabase/schema.sql) defines four tables with UUID primary keys and foreign-key constraints:

```text
teachers (1) ────────< (many) school_classes (1) ────────< (many) students >──────── (1) parents
```

- **One teacher** can manage **multiple classes** (`school_classes.teacher_id -> teachers.id`).
- **One class** can contain **multiple students** (`students.class_id -> school_classes.id`).
- **One parent** can have **multiple students** (`students.parent_id -> parents.id`).
- Deleting a teacher, class, or parent sets the referencing foreign key to `NULL` (`ON DELETE SET NULL`) so student and class records are preserved safely.

---

## Installation & Setup

### 1. Clone the repository
```bash
git clone <your-github-repo-url>
cd "school management"
```

### 2. Configure Supabase
1. Create a free project at [supabase.com](https://supabase.com).
2. Open the **SQL Editor** in your Supabase dashboard.
3. Paste and run the entire [`supabase/schema.sql`](supabase/schema.sql) script. This creates the tables, foreign keys, Row Level Security policies, and sample data (3 teachers, 3 classes, 6 students).
4. In Supabase, go to **Project Settings -> API** and copy:
   - **Project URL**
   - **anon / public key**

> **Security Note:** Never place the Supabase `service_role` key inside an Android app. Only use the public `anon` key. For production apps, enable Supabase Auth and restrict RLS policies to `authenticated` users.

### 3. Add credentials to `local.properties`
Copy `local.properties.example` to `local.properties` (this file is gitignored) and fill in your values:

```properties
sdk.dir=C\:\\Users\\YOUR_USER\\AppData\\Local\\Android\\Sdk
supabase.url=https://YOUR_PROJECT_REF.supabase.co
supabase.anon.key=YOUR_SUPABASE_ANON_KEY
```

### 4. Build and Run
Open the project in **Android Studio** and click **Run**, or build the debug APK from the command line:

```bash
./gradlew assembleDebug
```

The compiled APK is generated at:
`app/build/outputs/apk/debug/app-debug.apk`

---

## Screenshots

Add screenshots of your running application here:
- `docs/screenshots/dashboard.png` — Main Dashboard
- `docs/screenshots/students.png` — Students List & Form
- `docs/screenshots/teachers.png` — Teachers List
- `docs/screenshots/classes.png` — Class Details & Enrolled Students

---

## Recommended Git Commit History

When pushing this project to GitHub, you can organize your work into clean, meaningful commits:
1. `chore: initialize Android Studio Java project structure`
2. `feat(models): add Person, Student, Teacher, and SchoolClass OOP models`
3. `feat(db): add PostgreSQL schema, RLS policies, and sample data`
4. `feat(data): implement SupabaseClient and entity repositories`
5. `feat(ui): build dashboard and CRUD screens for students, teachers, and classes`
6. `test: add unit tests for OOP models and validation utils`
7. `docs: add README with architecture and Supabase setup guide`

---

## Future Improvements

- Add Supabase Auth (email/password login for school administrators and teachers).
- Restrict Row Level Security policies to authenticated staff roles.
- Add search and filtering on Students, Teachers, and Classes lists.
- Add attendance tracking and exam grades modules.
