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
import com.schoolmanagement.app.models.Teacher;
import com.schoolmanagement.app.repositories.RepositoryCallback;
import com.schoolmanagement.app.repositories.TeacherRepository;

/**
 * Displays details of a single Teacher and allows editing or deleting the record.
 */
public class TeacherDetailActivity extends AppCompatActivity {

    public static final String EXTRA_TEACHER = "extra_teacher";

    private Teacher teacher;
    private TeacherRepository teacherRepository;
    private ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_teacher_detail);

        teacher = (Teacher) getIntent().getSerializableExtra(EXTRA_TEACHER);
        if (teacher == null) {
            finish();
            return;
        }

        teacherRepository = new TeacherRepository();

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        TextView tvTeacherName = findViewById(R.id.tvTeacherName);
        TextView tvRoleDescription = findViewById(R.id.tvRoleDescription);
        TextView tvSubject = findViewById(R.id.tvSubject);
        progressBar = findViewById(R.id.progressBar);

        tvTeacherName.setText(teacher.getFullName());
        tvRoleDescription.setText(teacher.getRoleDescription());
        tvSubject.setText(teacher.getSubject());

        findViewById(R.id.btnEdit).setOnClickListener(v -> {
            Intent intent = new Intent(this, TeacherFormActivity.class);
            intent.putExtra(TeacherFormActivity.EXTRA_TEACHER, teacher);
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
                .setTitle("Delete Teacher")
                .setMessage("Are you sure you want to delete " + teacher.getFullName() + "?")
                .setPositiveButton("Delete", (dialog, which) -> deleteTeacher())
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private void deleteTeacher() {
        progressBar.setVisibility(View.VISIBLE);
        teacherRepository.deleteTeacher(teacher.getId(), new RepositoryCallback<Void>() {
            @Override
            public void onSuccess(Void result) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(TeacherDetailActivity.this, "Teacher deleted", Toast.LENGTH_SHORT).show();
                finish();
            }

            @Override
            public void onError(String message) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(TeacherDetailActivity.this, message, Toast.LENGTH_LONG).show();
            }
        });
    }
}
