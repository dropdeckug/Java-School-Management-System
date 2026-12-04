package com.schoolmanagement.app.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.schoolmanagement.app.R;
import com.schoolmanagement.app.adapters.StudentAdapter;
import com.schoolmanagement.app.models.SchoolClass;
import com.schoolmanagement.app.models.Student;
import com.schoolmanagement.app.models.Teacher;
import com.schoolmanagement.app.repositories.ClassRepository;
import com.schoolmanagement.app.repositories.RepositoryCallback;
import com.schoolmanagement.app.repositories.StudentRepository;
import com.schoolmanagement.app.repositories.TeacherRepository;

import java.util.ArrayList;
import java.util.List;

/**
 * Displays a SchoolClass, its responsible Teacher (with option to assign/change),
 * and the list of Students belonging to this class.
 */
public class ClassDetailActivity extends AppCompatActivity {

    public static final String EXTRA_CLASS = "extra_class";

    private SchoolClass schoolClass;
    private ClassRepository classRepository;
    private TeacherRepository teacherRepository;
    private StudentRepository studentRepository;

    private TextView tvResponsibleTeacher;
    private Spinner spinnerTeacher;
    private Button btnAssignTeacher;
    private ProgressBar progressBar;
    private TextView tvEmptyStudents;
    private StudentAdapter studentAdapter;

    private final List<Teacher> teacherList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_class_detail);

        schoolClass = (SchoolClass) getIntent().getSerializableExtra(EXTRA_CLASS);
        if (schoolClass == null) {
            finish();
            return;
        }

        classRepository = new ClassRepository();
        teacherRepository = new TeacherRepository();
        studentRepository = new StudentRepository();

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        TextView tvClassName = findViewById(R.id.tvClassName);
        tvResponsibleTeacher = findViewById(R.id.tvResponsibleTeacher);
        spinnerTeacher = findViewById(R.id.spinnerTeacher);
        btnAssignTeacher = findViewById(R.id.btnAssignTeacher);
        progressBar = findViewById(R.id.progressBar);
        tvEmptyStudents = findViewById(R.id.tvEmptyStudents);
        RecyclerView rvClassStudents = findViewById(R.id.rvClassStudents);

        tvClassName.setText(schoolClass.getClassName());
        updateTeacherHeaderText();

        studentAdapter = new StudentAdapter(student -> {
            Intent intent = new Intent(this, StudentDetailActivity.class);
            intent.putExtra(StudentDetailActivity.EXTRA_STUDENT, student);
            startActivity(intent);
        });
        rvClassStudents.setLayoutManager(new LinearLayoutManager(this));
        rvClassStudents.setAdapter(studentAdapter);

        btnAssignTeacher.setOnClickListener(v -> assignSelectedTeacher());

        loadTeachersForSpinner();
        loadClassStudents();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    private void updateTeacherHeaderText() {
        String name = schoolClass.getTeacherName() != null
                ? schoolClass.getTeacherName()
                : getString(R.string.unassigned);
        tvResponsibleTeacher.setText("Responsible Teacher: " + name);
    }

    private void loadTeachersForSpinner() {
        teacherRepository.getAllTeachers(new RepositoryCallback<List<Teacher>>() {
            @Override
            public void onSuccess(List<Teacher> teachers) {
                teacherList.clear();
                teacherList.add(new Teacher(null, "-- Unassigned --", "", "No Subject"));
                teacherList.addAll(teachers);

                ArrayAdapter<Teacher> adapter = new ArrayAdapter<>(
                        ClassDetailActivity.this,
                        android.R.layout.simple_spinner_item,
                        teacherList
                );
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                spinnerTeacher.setAdapter(adapter);

                if (schoolClass.getTeacherId() != null) {
                    for (int i = 0; i < teacherList.size(); i++) {
                        if (schoolClass.getTeacherId().equals(teacherList.get(i).getId())) {
                            spinnerTeacher.setSelection(i);
                            break;
                        }
                    }
                }
            }

            @Override
            public void onError(String message) {
                Toast.makeText(ClassDetailActivity.this, "Could not load teachers: " + message, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void assignSelectedTeacher() {
        if (!(spinnerTeacher.getSelectedItem() instanceof Teacher)) {
            return;
        }
        Teacher selected = (Teacher) spinnerTeacher.getSelectedItem();
        btnAssignTeacher.setEnabled(false);

        classRepository.assignTeacherToClass(schoolClass.getId(), selected.getId(), new RepositoryCallback<Void>() {
            @Override
            public void onSuccess(Void result) {
                btnAssignTeacher.setEnabled(true);
                schoolClass.setTeacherId(selected.getId());
                schoolClass.setTeacherName(selected.getId() != null ? selected.getFullName() : null);
                updateTeacherHeaderText();
                Toast.makeText(ClassDetailActivity.this, "Class teacher updated", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onError(String message) {
                btnAssignTeacher.setEnabled(true);
                Toast.makeText(ClassDetailActivity.this, message, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void loadClassStudents() {
        progressBar.setVisibility(View.VISIBLE);
        tvEmptyStudents.setVisibility(View.GONE);

        studentRepository.getStudentsByClassId(schoolClass.getId(), new RepositoryCallback<List<Student>>() {
            @Override
            public void onSuccess(List<Student> students) {
                progressBar.setVisibility(View.GONE);
                studentAdapter.setStudents(students);
                tvEmptyStudents.setVisibility(students.isEmpty() ? View.VISIBLE : View.GONE);
            }

            @Override
            public void onError(String message) {
                progressBar.setVisibility(View.GONE);
                tvEmptyStudents.setText(message);
                tvEmptyStudents.setVisibility(View.VISIBLE);
            }
        });
    }
}
