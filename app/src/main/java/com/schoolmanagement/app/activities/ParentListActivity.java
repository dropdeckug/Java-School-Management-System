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
import com.schoolmanagement.app.adapters.ParentAdapter;
import com.schoolmanagement.app.models.Parent;
import com.schoolmanagement.app.repositories.ParentRepository;
import com.schoolmanagement.app.repositories.RepositoryCallback;

import java.util.List;

/**
 * Displays all parents/guardians fetched from Supabase in a RecyclerView.
 */
public class ParentListActivity extends AppCompatActivity {

    private ParentRepository parentRepository;
    private ParentAdapter adapter;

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

        parentRepository = new ParentRepository();

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setTitle(R.string.parents_title);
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

        adapter = new ParentAdapter(parent -> {
            Intent intent = new Intent(this, ParentDetailActivity.class);
            intent.putExtra(ParentDetailActivity.EXTRA_PARENT, parent);
            startActivity(intent);
        });

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        ExtendedFloatingActionButton fabAdd = findViewById(R.id.fabAdd);
        fabAdd.setText(R.string.add_parent);
        fabAdd.setOnClickListener(v ->
                startActivity(new Intent(this, ParentFormActivity.class)));

        swipeRefresh.setOnRefreshListener(this::loadParents);
        btnRetry.setOnClickListener(v -> loadParents());
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadParents();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    private void loadParents() {
        progressBar.setVisibility(View.VISIBLE);
        layoutState.setVisibility(View.GONE);

        parentRepository.getAllParents(new RepositoryCallback<List<Parent>>() {
            @Override
            public void onSuccess(List<Parent> parents) {
                progressBar.setVisibility(View.GONE);
                swipeRefresh.setRefreshing(false);
                adapter.setParents(parents);

                if (parents.isEmpty()) {
                    showState("No parents registered yet.\nTap 'Register Parent' to add one.", false);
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
