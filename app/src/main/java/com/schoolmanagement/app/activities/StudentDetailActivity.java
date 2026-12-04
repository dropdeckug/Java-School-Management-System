package com.schoolmanagement.app.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.schoolmanagement.app.R;
import com.schoolmanagement.app.models.Student;
import com.schoolmanagement.app.repositories.RepositoryCallback;
import com.schoolmanagement.app.repositories.StudentRepository;

/**
 * Displays details of a single Student and allows editing or deleting the record.
 */
public class StudentDetailActivity extends AppCompatActivity {

    public static final String EXTRA_STUDENT = "extra_student";

    private Student student;
    private StudentRepository studentRepository;
    private ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_detail);

        student = (Student) getIntent().getSerializableExtra(EXTRA_STUDENT);
        if (student == null) {
            finish();
            return;
        }

        studentRepository = new StudentRepository();

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        TextView tvStudentName = findViewById(R.id.tvStudentName);
        TextView tvRoleDescription = findViewById(R.id.tvRoleDescription);
        TextView tvAdmissionNumber = findViewById(R.id.tvAdmissionNumber);
        TextView tvAssignedClass = findViewById(R.id.tvAssignedClass);
        TextView tvAssignedParent = findViewById(R.id.tvAssignedParent);
        progressBar = findViewById(R.id.progressBar);

        tvStudentName.setText(student.getFullName());
        tvRoleDescription.setText(student.getRoleDescription());
        tvAdmissionNumber.setText(student.getAdmissionNumber());
        tvAssignedClass.setText(student.getClassName() != null ? student.getClassName() : getString(R.string.unassigned));

        if (student.getParentName() != null) {
            String phonePart = student.getParentPhone() != null ? " (" + student.getParentPhone() + ")" : "";
            tvAssignedParent.setText(student.getParentName() + phonePart);
        } else {
            tvAssignedParent.setText(R.string.unassigned);
        }

        findViewById(R.id.btnEdit).setOnClickListener(v -> {
            Intent intent = new Intent(this, StudentFormActivity.class);
            intent.putExtra(StudentFormActivity.EXTRA_STUDENT, student);
            startActivity(intent);
            finish();
        });

        findViewById(R.id.btnDelete).setOnClickListener(v -> confirmDelete());
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle("Delete Student")
                .setMessage("Are you sure you want to delete " + student.getFullName() + "?")
                .setPositiveButton("Delete", (dialog, which) -> deleteStudent())
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private void deleteStudent() {
        progressBar.setVisibility(View.VISIBLE);
        studentRepository.deleteStudent(student.getId(), new RepositoryCallback<Void>() {
            @Override
            public void onSuccess(Void result) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(StudentDetailActivity.this, "Student deleted", Toast.LENGTH_SHORT).show();
                finish();
            }

            @Override
            public void onError(String message) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(StudentDetailActivity.this, message, Toast.LENGTH_LONG).show();
            }
        });
    }
}
