package com.schoolmanagement.app.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.schoolmanagement.app.R;
import com.schoolmanagement.app.adapters.StudentAdapter;
import com.schoolmanagement.app.models.Student;
import com.schoolmanagement.app.repositories.RepositoryCallback;
import com.schoolmanagement.app.repositories.StudentRepository;

import java.util.List;

/**
 * Displays all students fetched from Supabase in a RecyclerView.
 */
public class StudentListActivity extends AppCompatActivity {

    private StudentRepository studentRepository;
    private StudentAdapter adapter;

    private SwipeRefreshLayout swipeRefresh;
    private RecyclerView recyclerView;
    private ProgressBar progressBar;
    private LinearLayout layoutState;
    private TextView tvStateMessage;
    private Button btnRetry;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_list);

        studentRepository = new StudentRepository();

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setTitle(R.string.students_title);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        swipeRefresh = findViewById(R.id.swipeRefresh);
        recyclerView = findViewById(R.id.recyclerView);
        progressBar = findViewById(R.id.progressBar);
        layoutState = findViewById(R.id.layoutState);
        tvStateMessage = findViewById(R.id.tvStateMessage);
        btnRetry = findViewById(R.id.btnRetry);

        adapter = new StudentAdapter(student -> {
            Intent intent = new Intent(this, StudentDetailActivity.class);
            intent.putExtra(StudentDetailActivity.EXTRA_STUDENT, student);
            startActivity(intent);
        });

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        ExtendedFloatingActionButton fabAdd = findViewById(R.id.fabAdd);
        fabAdd.setText(R.string.add_student);
        fabAdd.setOnClickListener(v ->
                startActivity(new Intent(this, StudentFormActivity.class)));

        swipeRefresh.setOnRefreshListener(this::loadStudents);
        btnRetry.setOnClickListener(v -> loadStudents());
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadStudents();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    private void loadStudents() {
        progressBar.setVisibility(View.VISIBLE);
        layoutState.setVisibility(View.GONE);

        studentRepository.getAllStudents(new RepositoryCallback<List<Student>>() {
            @Override
            public void onSuccess(List<Student> students) {
                progressBar.setVisibility(View.GONE);
                swipeRefresh.setRefreshing(false);
                adapter.setStudents(students);

                if (students.isEmpty()) {
                    showState("No students registered yet.\nTap 'Register Student' to add one.", false);
                } else {
                    layoutState.setVisibility(View.GONE);
                }
            }

            @Override
            public void onError(String message) {
                progressBar.setVisibility(View.GONE);
                swipeRefresh.setRefreshing(false);
                showState(message, true);
            }
        });
    }

    private void showState(String message, boolean showRetry) {
        tvStateMessage.setText(message);
        btnRetry.setVisibility(showRetry ? View.VISIBLE : View.GONE);
        layoutState.setVisibility(View.VISIBLE);
    }
}
