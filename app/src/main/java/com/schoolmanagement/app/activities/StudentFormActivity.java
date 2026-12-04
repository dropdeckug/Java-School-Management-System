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
import com.schoolmanagement.app.models.Parent;
import com.schoolmanagement.app.models.SchoolClass;
import com.schoolmanagement.app.models.Student;
import com.schoolmanagement.app.repositories.ClassRepository;
import com.schoolmanagement.app.repositories.ParentRepository;
import com.schoolmanagement.app.repositories.RepositoryCallback;
import com.schoolmanagement.app.repositories.StudentRepository;
import com.schoolmanagement.app.utils.ValidationUtils;

import java.util.ArrayList;
import java.util.List;

/**
 * Form screen for registering a new Student or editing an existing Student,
 * including assigning the student to a SchoolClass and a Parent.
 */
public class StudentFormActivity extends AppCompatActivity {

    public static final String EXTRA_STUDENT = "extra_student";

    private TextInputLayout tilFirstName;
    private TextInputLayout tilLastName;
    private TextInputLayout tilAdmissionNumber;
    private TextInputEditText etFirstName;
    private TextInputEditText etLastName;
    private TextInputEditText etAdmissionNumber;
    private Spinner spinnerClass;
    private Spinner spinnerParent;
    private Button btnSave;
    private ProgressBar progressBar;

    private StudentRepository studentRepository;
    private ClassRepository classRepository;
    private ParentRepository parentRepository;
    private Student existingStudent;

    private final List<SchoolClass> classList = new ArrayList<>();
    private final List<Parent> parentList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_form);

        studentRepository = new StudentRepository();
        classRepository = new ClassRepository();
        parentRepository = new ParentRepository();
        existingStudent = (Student) getIntent().getSerializableExtra(EXTRA_STUDENT);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setTitle(existingStudent == null ? R.string.add_student : R.string.edit_student);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        tilFirstName = findViewById(R.id.tilFirstName);
        tilLastName = findViewById(R.id.tilLastName);
        tilAdmissionNumber = findViewById(R.id.tilAdmissionNumber);
        etFirstName = findViewById(R.id.etFirstName);
        etLastName = findViewById(R.id.etLastName);
        etAdmissionNumber = findViewById(R.id.etAdmissionNumber);
        spinnerClass = findViewById(R.id.spinnerClass);
        spinnerParent = findViewById(R.id.spinnerParent);
        btnSave = findViewById(R.id.btnSave);
        progressBar = findViewById(R.id.progressBar);

        if (existingStudent != null) {
            etFirstName.setText(existingStudent.getFirstName());
            etLastName.setText(existingStudent.getLastName());
            etAdmissionNumber.setText(existingStudent.getAdmissionNumber());
        }

        btnSave.setOnClickListener(v -> saveStudent());
        loadClassesForSpinner();
        loadParentsForSpinner();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    private void loadClassesForSpinner() {
        classRepository.getAllClasses(new RepositoryCallback<List<SchoolClass>>() {
            @Override
            public void onSuccess(List<SchoolClass> classes) {
                classList.clear();
                classList.add(new SchoolClass(null, "-- Unassigned --", null));
                classList.addAll(classes);

                ArrayAdapter<SchoolClass> spinnerAdapter = new ArrayAdapter<>(
                        StudentFormActivity.this,
                        android.R.layout.simple_spinner_item,
                        classList
                );
                spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                spinnerClass.setAdapter(spinnerAdapter);

                if (existingStudent != null && existingStudent.getClassId() != null) {
                    for (int i = 0; i < classList.size(); i++) {
                        if (existingStudent.getClassId().equals(classList.get(i).getId())) {
                            spinnerClass.setSelection(i);
                            break;
                        }
                    }
                }
            }

            @Override
            public void onError(String message) {
                Toast.makeText(StudentFormActivity.this, "Could not load classes: " + message, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void loadParentsForSpinner() {
        parentRepository.getAllParents(new RepositoryCallback<List<Parent>>() {
            @Override
            public void onSuccess(List<Parent> parents) {
                parentList.clear();
                parentList.add(new Parent(null, "-- Unassigned --", "", "", "", ""));
                parentList.addAll(parents);

                ArrayAdapter<Parent> spinnerAdapter = new ArrayAdapter<>(
                        StudentFormActivity.this,
                        android.R.layout.simple_spinner_item,
                        parentList
                );
                spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                spinnerParent.setAdapter(spinnerAdapter);

                if (existingStudent != null && existingStudent.getParentId() != null) {
                    for (int i = 0; i < parentList.size(); i++) {
                        if (existingStudent.getParentId().equals(parentList.get(i).getId())) {
                            spinnerParent.setSelection(i);
                            break;
                        }
                    }
                }
            }

            @Override
            public void onError(String message) {
                Toast.makeText(StudentFormActivity.this, "Could not load parents: " + message, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void saveStudent() {
        String firstName = etFirstName.getText() != null ? etFirstName.getText().toString().trim() : "";
        String lastName = etLastName.getText() != null ? etLastName.getText().toString().trim() : "";
        String admissionNumber = etAdmissionNumber.getText() != null ? etAdmissionNumber.getText().toString().trim() : "";

        tilFirstName.setError(null);
        tilLastName.setError(null);
        tilAdmissionNumber.setError(null);

        if (ValidationUtils.isBlank(firstName)) {
            tilFirstName.setError("First name is required");
            return;
        }
        if (ValidationUtils.isBlank(lastName)) {
            tilLastName.setError("Last name is required");
            return;
        }
        if (!ValidationUtils.isValidAdmissionNumber(admissionNumber)) {
            tilAdmissionNumber.setError("Enter a valid admission number (min 3 characters)");
            return;
        }

        String selectedClassId = null;
        if (spinnerClass.getSelectedItem() instanceof SchoolClass) {
            selectedClassId = ((SchoolClass) spinnerClass.getSelectedItem()).getId();
        }

        String selectedParentId = null;
        if (spinnerParent.getSelectedItem() instanceof Parent) {
            selectedParentId = ((Parent) spinnerParent.getSelectedItem()).getId();
        }

        setLoading(true);

        if (existingStudent == null) {
            Student newStudent = new Student(firstName, lastName, admissionNumber, selectedClassId, selectedParentId);
            studentRepository.createStudent(newStudent, new RepositoryCallback<Student>() {
                @Override
                public void onSuccess(Student result) {
                    setLoading(false);
                    Toast.makeText(StudentFormActivity.this, "Student registered", Toast.LENGTH_SHORT).show();
                    finish();
                }

                @Override
                public void onError(String message) {
                    setLoading(false);
                    Toast.makeText(StudentFormActivity.this, message, Toast.LENGTH_LONG).show();
                }
            });
        } else {
            existingStudent.setFirstName(firstName);
            existingStudent.setLastName(lastName);
            existingStudent.setAdmissionNumber(admissionNumber);
            existingStudent.setClassId(selectedClassId);
            existingStudent.setParentId(selectedParentId);

            studentRepository.updateStudent(existingStudent, new RepositoryCallback<Student>() {
                @Override
                public void onSuccess(Student result) {
                    setLoading(false);
                    Toast.makeText(StudentFormActivity.this, "Student updated", Toast.LENGTH_SHORT).show();
                    finish();
                }

                @Override
                public void onError(String message) {
                    setLoading(false);
                    Toast.makeText(StudentFormActivity.this, message, Toast.LENGTH_LONG).show();
                }
            });
        }
    }

    private void setLoading(boolean loading) {
        progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        btnSave.setEnabled(!loading);
    }
}
