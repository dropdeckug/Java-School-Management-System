package com.schoolmanagement.app.activities;

import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.schoolmanagement.app.R;
import com.schoolmanagement.app.models.Teacher;
import com.schoolmanagement.app.repositories.RepositoryCallback;
import com.schoolmanagement.app.repositories.TeacherRepository;
import com.schoolmanagement.app.utils.ValidationUtils;

/**
 * Form screen for registering a new Teacher or editing an existing Teacher.
 */
public class TeacherFormActivity extends AppCompatActivity {

    public static final String EXTRA_TEACHER = "extra_teacher";

    private TextInputLayout tilFirstName;
    private TextInputLayout tilLastName;
    private TextInputLayout tilSubject;
    private TextInputEditText etFirstName;
    private TextInputEditText etLastName;
    private TextInputEditText etSubject;
    private Button btnSave;
    private ProgressBar progressBar;

    private TeacherRepository teacherRepository;
    private Teacher existingTeacher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_teacher_form);

        teacherRepository = new TeacherRepository();
        existingTeacher = (Teacher) getIntent().getSerializableExtra(EXTRA_TEACHER);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setTitle(existingTeacher == null ? R.string.add_teacher : R.string.edit_teacher);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        tilFirstName = findViewById(R.id.tilFirstName);
        tilLastName = findViewById(R.id.tilLastName);
        tilSubject = findViewById(R.id.tilSubject);
        etFirstName = findViewById(R.id.etFirstName);
        etLastName = findViewById(R.id.etLastName);
        etSubject = findViewById(R.id.etSubject);
        btnSave = findViewById(R.id.btnSave);
        progressBar = findViewById(R.id.progressBar);

        if (existingTeacher != null) {
            etFirstName.setText(existingTeacher.getFirstName());
            etLastName.setText(existingTeacher.getLastName());
            etSubject.setText(existingTeacher.getSubject());
        }

        btnSave.setOnClickListener(v -> saveTeacher());
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    private void saveTeacher() {
        String firstName = etFirstName.getText() != null ? etFirstName.getText().toString().trim() : "";
        String lastName = etLastName.getText() != null ? etLastName.getText().toString().trim() : "";
        String subject = etSubject.getText() != null ? etSubject.getText().toString().trim() : "";

        tilFirstName.setError(null);
        tilLastName.setError(null);
        tilSubject.setError(null);

        if (ValidationUtils.isBlank(firstName)) {
            tilFirstName.setError("First name is required");
            return;
        }
        if (ValidationUtils.isBlank(lastName)) {
            tilLastName.setError("Last name is required");
            return;
        }
        if (ValidationUtils.isBlank(subject)) {
            tilSubject.setError("Subject is required");
            return;
        }

        setLoading(true);

        if (existingTeacher == null) {
            Teacher newTeacher = new Teacher(firstName, lastName, subject);
            teacherRepository.createTeacher(newTeacher, new RepositoryCallback<Teacher>() {
                @Override
                public void onSuccess(Teacher result) {
                    setLoading(false);
                    Toast.makeText(TeacherFormActivity.this, "Teacher registered", Toast.LENGTH_SHORT).show();
                    finish();
                }

                @Override
                public void onError(String message) {
                    setLoading(false);
                    Toast.makeText(TeacherFormActivity.this, message, Toast.LENGTH_LONG).show();
                }
            });
        } else {
            existingTeacher.setFirstName(firstName);
            existingTeacher.setLastName(lastName);
            existingTeacher.setSubject(subject);

            teacherRepository.updateTeacher(existingTeacher, new RepositoryCallback<Teacher>() {
                @Override
                public void onSuccess(Teacher result) {
                    setLoading(false);
                    Toast.makeText(TeacherFormActivity.this, "Teacher updated", Toast.LENGTH_SHORT).show();
                    finish();
                }

                @Override
                public void onError(String message) {
                    setLoading(false);
                    Toast.makeText(TeacherFormActivity.this, message, Toast.LENGTH_LONG).show();
                }
            });
        }
    }

    private void setLoading(boolean loading) {
        progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        btnSave.setEnabled(!loading);
    }
}
