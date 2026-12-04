package com.schoolmanagement.app.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.schoolmanagement.app.R;
import com.schoolmanagement.app.models.Parent;
import com.schoolmanagement.app.models.SchoolClass;
import com.schoolmanagement.app.models.Student;
import com.schoolmanagement.app.models.Teacher;
import com.schoolmanagement.app.repositories.ClassRepository;
import com.schoolmanagement.app.repositories.ParentRepository;
import com.schoolmanagement.app.repositories.RepositoryCallback;
import com.schoolmanagement.app.repositories.StudentRepository;
import com.schoolmanagement.app.repositories.TeacherRepository;

import java.util.List;

/**
 * Main Dashboard screen.
 * Displays live totals for Students, Teachers, Parents, and Classes and provides
 * quick navigation to each module.
 */
public class MainActivity extends AppCompatActivity {

    private TextView tvTotalStudents;
    private TextView tvTotalTeachers;
    private TextView tvTotalParents;
    private TextView tvTotalClasses;
    private TextView tvErrorBanner;
    private SwipeRefreshLayout swipeRefresh;

    private StudentRepository studentRepository;
    private TeacherRepository teacherRepository;
    private ParentRepository parentRepository;
    private ClassRepository classRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        studentRepository = new StudentRepository();
        teacherRepository = new TeacherRepository();
        parentRepository = new ParentRepository();
        classRepository = new ClassRepository();

        tvTotalStudents = findViewById(R.id.tvTotalStudents);
        tvTotalTeachers = findViewById(R.id.tvTotalTeachers);
        tvTotalParents = findViewById(R.id.tvTotalParents);
        tvTotalClasses = findViewById(R.id.tvTotalClasses);
        tvErrorBanner = findViewById(R.id.tvErrorBanner);
        swipeRefresh = findViewById(R.id.swipeRefresh);

        findViewById(R.id.cardStudents).setOnClickListener(v ->
                startActivity(new Intent(this, StudentListActivity.class)));

        findViewById(R.id.cardTeachers).setOnClickListener(v ->
                startActivity(new Intent(this, TeacherListActivity.class)));

        findViewById(R.id.cardParents).setOnClickListener(v ->
                startActivity(new Intent(this, ParentListActivity.class)));

        findViewById(R.id.cardClasses).setOnClickListener(v ->
                startActivity(new Intent(this, ClassListActivity.class)));

        swipeRefresh.setOnRefreshListener(this::loadDashboardCounts);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadDashboardCounts();
    }

    private void loadDashboardCounts() {
        swipeRefresh.setRefreshing(true);
        tvErrorBanner.setVisibility(View.GONE);

        studentRepository.getAllStudents(new RepositoryCallback<List<Student>>() {
            @Override
            public void onSuccess(List<Student> result) {
                tvTotalStudents.setText(String.valueOf(result.size()));
                swipeRefresh.setRefreshing(false);
            }

            @Override
            public void onError(String message) {
                tvTotalStudents.setText("-");
                showError(message);
                swipeRefresh.setRefreshing(false);
            }
        });

        teacherRepository.getAllTeachers(new RepositoryCallback<List<Teacher>>() {
            @Override
            public void onSuccess(List<Teacher> result) {
                tvTotalTeachers.setText(String.valueOf(result.size()));
            }

            @Override
            public void onError(String message) {
                tvTotalTeachers.setText("-");
                showError(message);
            }
        });

        parentRepository.getAllParents(new RepositoryCallback<List<Parent>>() {
            @Override
            public void onSuccess(List<Parent> result) {
                tvTotalParents.setText(String.valueOf(result.size()));
            }

            @Override
            public void onError(String message) {
                tvTotalParents.setText("-");
                showError(message);
            }
        });

        classRepository.getAllClasses(new RepositoryCallback<List<SchoolClass>>() {
            @Override
            public void onSuccess(List<SchoolClass> result) {
                tvTotalClasses.setText(String.valueOf(result.size()));
            }

            @Override
            public void onError(String message) {
                tvTotalClasses.setText("-");
                showError(message);
            }
        });
    }

    private void showError(String message) {
        tvErrorBanner.setText(message);
        tvErrorBanner.setVisibility(View.VISIBLE);
    }
}
