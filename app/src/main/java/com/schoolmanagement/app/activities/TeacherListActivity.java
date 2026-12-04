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
import com.schoolmanagement.app.adapters.TeacherAdapter;
import com.schoolmanagement.app.models.Teacher;
import com.schoolmanagement.app.repositories.RepositoryCallback;
import com.schoolmanagement.app.repositories.TeacherRepository;

import java.util.List;

/**
 * Displays all teachers fetched from Supabase in a RecyclerView.
 */
public class TeacherListActivity extends AppCompatActivity {

    private TeacherRepository teacherRepository;
    private TeacherAdapter adapter;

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

        teacherRepository = new TeacherRepository();

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setTitle(R.string.teachers_title);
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

        adapter = new TeacherAdapter(teacher -> {
            Intent intent = new Intent(this, TeacherDetailActivity.class);
            intent.putExtra(TeacherDetailActivity.EXTRA_TEACHER, teacher);
            startActivity(intent);
        });

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        ExtendedFloatingActionButton fabAdd = findViewById(R.id.fabAdd);
        fabAdd.setText(R.string.add_teacher);
        fabAdd.setOnClickListener(v ->
                startActivity(new Intent(this, TeacherFormActivity.class)));

        swipeRefresh.setOnRefreshListener(this::loadTeachers);
        btnRetry.setOnClickListener(v -> loadTeachers());
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadTeachers();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    private void loadTeachers() {
        progressBar.setVisibility(View.VISIBLE);
        layoutState.setVisibility(View.GONE);

        teacherRepository.getAllTeachers(new RepositoryCallback<List<Teacher>>() {
            @Override
            public void onSuccess(List<Teacher> teachers) {
                progressBar.setVisibility(View.GONE);
                swipeRefresh.setRefreshing(false);
                adapter.setTeachers(teachers);

                if (teachers.isEmpty()) {
                    showState("No teachers registered yet.\nTap 'Register Teacher' to add one.", false);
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
