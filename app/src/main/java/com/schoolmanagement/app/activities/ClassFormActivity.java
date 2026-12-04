package com.schoolmanagement.app.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.schoolmanagement.app.R;
import com.schoolmanagement.app.models.SchoolClass;
import com.schoolmanagement.app.models.Teacher;
import com.schoolmanagement.app.repositories.ClassRepository;
import com.schoolmanagement.app.repositories.RepositoryCallback;
import com.schoolmanagement.app.repositories.TeacherRepository;
import com.schoolmanagement.app.utils.ValidationUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * Form screen for creating a new SchoolClass and optionally assigning a Teacher.
 */
public class ClassFormActivity extends AppCompatActivity {

    private TextInputLayout tilClassName;
    private TextInputEditText etClassName;
    private Spinner spinnerTeacher;
    private Button btnSave;
    private ProgressBar progressBar;

    private ClassRepository classRepository;
    private TeacherRepository teacherRepository;
    private final List<Teacher> teacherList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_class_form);

        classRepository = new ClassRepository();
        teacherRepository = new TeacherRepository();

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        tilClassName = findViewById(R.id.tilClassName);
        etClassName = findViewById(R.id.etClassName);
        spinnerTeacher = findViewById(R.id.spinnerTeacher);
        btnSave = findViewById(R.id.btnSave);
        progressBar = findViewById(R.id.progressBar);

        btnSave.setOnClickListener(v -> saveClass());
        loadTeachersForSpinner();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    private void loadTeachersForSpinner() {
        teacherRepository.getAllTeachers(new RepositoryCallback<List<Teacher>>() {
            @Override
            public void onSuccess(List<Teacher> teachers) {
                teacherList.clear();
                teacherList.add(new Teacher(null, "-- Unassigned --", "", "No Subject"));
                teacherList.addAll(teachers);

                ArrayAdapter<Teacher> adapter = new ArrayAdapter<>(
                        ClassFormActivity.this,
                        android.R.layout.simple_spinner_item,
                        teacherList
                );
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                spinnerTeacher.setAdapter(adapter);
            }

            @Override
            public void onError(String message) {
                Toast.makeText(ClassFormActivity.this, "Could not load teachers: " + message, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void saveClass() {
        String className = etClassName.getText() != null ? etClassName.getText().toString().trim() : "";
        tilClassName.setError(null);

        if (ValidationUtils.isBlank(className)) {
            tilClassName.setError("Class name is required");
            return;
        }

        String selectedTeacherId = null;
        if (spinnerTeacher.getSelectedItem() instanceof Teacher) {
            selectedTeacherId = ((Teacher) spinnerTeacher.getSelectedItem()).getId();
        }

        progressBar.setVisibility(View.VISIBLE);
        btnSave.setEnabled(false);

        SchoolClass newClass = new SchoolClass(className, selectedTeacherId);
        classRepository.createClass(newClass, new RepositoryCallback<SchoolClass>() {
            @Override
            public void onSuccess(SchoolClass result) {
                progressBar.setVisibility(View.GONE);
                btnSave.setEnabled(true);
                Toast.makeText(ClassFormActivity.this, "Class created", Toast.LENGTH_SHORT).show();
                finish();
            }

            @Override
            public void onError(String message) {
                progressBar.setVisibility(View.GONE);
                btnSave.setEnabled(true);
                Toast.makeText(ClassFormActivity.this, message, Toast.LENGTH_LONG).show();
            }
        });
    }
}
