package com.schoolmanagement.app.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.schoolmanagement.app.R;
import com.schoolmanagement.app.adapters.StudentAdapter;
import com.schoolmanagement.app.models.Parent;
import com.schoolmanagement.app.models.Student;
import com.schoolmanagement.app.repositories.ParentRepository;
import com.schoolmanagement.app.repositories.RepositoryCallback;
import com.schoolmanagement.app.repositories.StudentRepository;

import java.util.List;

/**
 * Displays a Parent's contact details, allows editing or deleting,
 * and shows all Students linked to this Parent.
 */
public class ParentDetailActivity extends AppCompatActivity {

    public static final String EXTRA_PARENT = "extra_parent";

    private Parent parent;
    private ParentRepository parentRepository;
    private StudentRepository studentRepository;

    private ProgressBar progressBar;
    private TextView tvEmptyStudents;
    private StudentAdapter studentAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_parent_detail);

        parent = (Parent) getIntent().getSerializableExtra(EXTRA_PARENT);
        if (parent == null) {
            finish();
            return;
        }

        parentRepository = new ParentRepository();
        studentRepository = new StudentRepository();

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        TextView tvParentName = findViewById(R.id.tvParentName);
        TextView tvRoleDescription = findViewById(R.id.tvRoleDescription);
        TextView tvPhoneNumber = findViewById(R.id.tvPhoneNumber);
        TextView tvEmail = findViewById(R.id.tvEmail);
        TextView tvAddress = findViewById(R.id.tvAddress);
        progressBar = findViewById(R.id.progressBar);
        tvEmptyStudents = findViewById(R.id.tvEmptyStudents);
        RecyclerView rvParentStudents = findViewById(R.id.rvParentStudents);

        tvParentName.setText(parent.getFullName());
        tvRoleDescription.setText(parent.getRoleDescription());
        tvPhoneNumber.setText(parent.getPhoneNumber() != null ? parent.getPhoneNumber() : "Not provided");
        tvEmail.setText(parent.getEmail() != null && !parent.getEmail().isEmpty() ? parent.getEmail() : "Not provided");
        tvAddress.setText(parent.getAddress() != null && !parent.getAddress().isEmpty() ? parent.getAddress() : "Not provided");

        studentAdapter = new StudentAdapter(student -> {
            Intent intent = new Intent(this, StudentDetailActivity.class);
            intent.putExtra(StudentDetailActivity.EXTRA_STUDENT, student);
            startActivity(intent);
        });
        rvParentStudents.setLayoutManager(new LinearLayoutManager(this));
        rvParentStudents.setAdapter(studentAdapter);

        findViewById(R.id.btnEdit).setOnClickListener(v -> {
            Intent intent = new Intent(this, ParentFormActivity.class);
            intent.putExtra(ParentFormActivity.EXTRA_PARENT, parent);
            startActivity(intent);
            finish();
        });

        findViewById(R.id.btnDelete).setOnClickListener(v -> confirmDelete());

        loadLinkedStudents();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    private void loadLinkedStudents() {
        progressBar.setVisibility(View.VISIBLE);
        tvEmptyStudents.setVisibility(View.GONE);

        studentRepository.getStudentsByParentId(parent.getId(), new RepositoryCallback<List<Student>>() {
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

    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle("Delete Parent")
                .setMessage("Are you sure you want to delete " + parent.getFullName() + "?")
                .setPositiveButton("Delete", (dialog, which) -> deleteParent())
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private void deleteParent() {
        progressBar.setVisibility(View.VISIBLE);
        parentRepository.deleteParent(parent.getId(), new RepositoryCallback<Void>() {
            @Override
            public void onSuccess(Void result) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(ParentDetailActivity.this, "Parent deleted", Toast.LENGTH_SHORT).show();
                finish();
            }

            @Override
            public void onError(String message) {
                progressBar.setVisibility(View.GONE);
                Toast.makeText(ParentDetailActivity.this, message, Toast.LENGTH_LONG).show();
            }
        });
    }
}
