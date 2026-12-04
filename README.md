# School Management System (Android Java + Supabase)


Object-Oriented Programming (OOP), separation of concerns, relational database design, Android development,

---

## Features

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



## Architecture

```text
app/src/main/java/com/schoolmanagement/app/
├── models/          # Java OOP entities (Person, Student, Teacher, SchoolClass)
├── repositories/    # Database operations separated from UI
├── adapters/        # RecyclerView adapters for Students, Teachers, Classes
├── activities/      # Android screens and user interactions
└── utils/           # SupabaseClient (OkHttp) and ValidationUtils
```

## Database Relationships

The PostgreSQL schema
- **One teacher** can manage **multiple classes** (`school_classes.teacher_id -> teachers.id`).
- **One class** can contain **multiple students** (`students.class_id -> school_classes.id`).
- **One parent** can have **multiple students** (`students.parent_id -> parents.id`).
- Deleting a teacher, class, or parent sets the referencing foreign key to `NULL` (`ON DELETE SET NULL`) so student and class records are preserved safely.

---
