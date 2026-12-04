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
import com.schoolmanagement.app.adapters.ClassAdapter;
import com.schoolmanagement.app.models.SchoolClass;
import com.schoolmanagement.app.repositories.ClassRepository;
import com.schoolmanagement.app.repositories.RepositoryCallback;

import java.util.List;

/**
 * Displays all school classes fetched from Supabase in a RecyclerView.
 */
public class ClassListActivity extends AppCompatActivity {

    private ClassRepository classRepository;
    private ClassAdapter adapter;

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

        classRepository = new ClassRepository();

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setTitle(R.string.classes_title);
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

        adapter = new ClassAdapter(schoolClass -> {
            Intent intent = new Intent(this, ClassDetailActivity.class);
            intent.putExtra(ClassDetailActivity.EXTRA_CLASS, schoolClass);
            startActivity(intent);
        });

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        ExtendedFloatingActionButton fabAdd = findViewById(R.id.fabAdd);
        fabAdd.setText(R.string.add_class);
        fabAdd.setOnClickListener(v ->
                startActivity(new Intent(this, ClassFormActivity.class)));

        swipeRefresh.setOnRefreshListener(this::loadClasses);
        btnRetry.setOnClickListener(v -> loadClasses());
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadClasses();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    private void loadClasses() {
        progressBar.setVisibility(View.VISIBLE);
        layoutState.setVisibility(View.GONE);

        classRepository.getAllClasses(new RepositoryCallback<List<SchoolClass>>() {
            @Override
            public void onSuccess(List<SchoolClass> classes) {
                progressBar.setVisibility(View.GONE);
                swipeRefresh.setRefreshing(false);
                adapter.setClasses(classes);

                if (classes.isEmpty()) {
                    showState("No classes created yet.\nTap 'Create Class' to add one.", false);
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
