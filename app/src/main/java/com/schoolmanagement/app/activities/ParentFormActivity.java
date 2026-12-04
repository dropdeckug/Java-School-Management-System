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
import com.schoolmanagement.app.models.Parent;
import com.schoolmanagement.app.repositories.ParentRepository;
import com.schoolmanagement.app.repositories.RepositoryCallback;
import com.schoolmanagement.app.utils.ValidationUtils;

/**
 * Form screen for registering a new Parent or editing an existing Parent.
 */
public class ParentFormActivity extends AppCompatActivity {

    public static final String EXTRA_PARENT = "extra_parent";

    private TextInputLayout tilFirstName;
    private TextInputLayout tilLastName;
    private TextInputLayout tilPhoneNumber;
    private TextInputEditText etFirstName;
    private TextInputEditText etLastName;
    private TextInputEditText etPhoneNumber;
    private TextInputEditText etEmail;
    private TextInputEditText etAddress;
    private Button btnSave;
    private ProgressBar progressBar;

    private ParentRepository parentRepository;
    private Parent existingParent;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_parent_form);

        parentRepository = new ParentRepository();
        existingParent = (Parent) getIntent().getSerializableExtra(EXTRA_PARENT);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setTitle(existingParent == null ? R.string.add_parent : R.string.edit_parent);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        tilFirstName = findViewById(R.id.tilFirstName);
        tilLastName = findViewById(R.id.tilLastName);
        tilPhoneNumber = findViewById(R.id.tilPhoneNumber);
        etFirstName = findViewById(R.id.etFirstName);
        etLastName = findViewById(R.id.etLastName);
        etPhoneNumber = findViewById(R.id.etPhoneNumber);
        etEmail = findViewById(R.id.etEmail);
        etAddress = findViewById(R.id.etAddress);
        btnSave = findViewById(R.id.btnSave);
        progressBar = findViewById(R.id.progressBar);

        if (existingParent != null) {
            etFirstName.setText(existingParent.getFirstName());
            etLastName.setText(existingParent.getLastName());
            etPhoneNumber.setText(existingParent.getPhoneNumber());
            etEmail.setText(existingParent.getEmail());
            etAddress.setText(existingParent.getAddress());
        }

        btnSave.setOnClickListener(v -> saveParent());
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    private void saveParent() {
        String firstName = etFirstName.getText() != null ? etFirstName.getText().toString().trim() : "";
        String lastName = etLastName.getText() != null ? etLastName.getText().toString().trim() : "";
        String phoneNumber = etPhoneNumber.getText() != null ? etPhoneNumber.getText().toString().trim() : "";
        String email = etEmail.getText() != null ? etEmail.getText().toString().trim() : "";
        String address = etAddress.getText() != null ? etAddress.getText().toString().trim() : "";

        tilFirstName.setError(null);
        tilLastName.setError(null);
        tilPhoneNumber.setError(null);

        if (ValidationUtils.isBlank(firstName)) {
            tilFirstName.setError("First name is required");
            return;
        }
        if (ValidationUtils.isBlank(lastName)) {
            tilLastName.setError("Last name is required");
            return;
        }
        if (!ValidationUtils.isValidPhoneNumber(phoneNumber)) {
            tilPhoneNumber.setError("Enter a valid phone number (min 7 characters)");
            return;
        }

        setLoading(true);

        if (existingParent == null) {
            Parent newParent = new Parent(firstName, lastName, phoneNumber, email, address);
            parentRepository.createParent(newParent, new RepositoryCallback<Parent>() {
                @Override
                public void onSuccess(Parent result) {
                    setLoading(false);
                    Toast.makeText(ParentFormActivity.this, "Parent registered", Toast.LENGTH_SHORT).show();
                    finish();
                }

                @Override
                public void onError(String message) {
                    setLoading(false);
                    Toast.makeText(ParentFormActivity.this, message, Toast.LENGTH_LONG).show();
                }
            });
        } else {
            existingParent.setFirstName(firstName);
            existingParent.setLastName(lastName);
            existingParent.setPhoneNumber(phoneNumber);
            existingParent.setEmail(email);
            existingParent.setAddress(address);

            parentRepository.updateParent(existingParent, new RepositoryCallback<Parent>() {
                @Override
                public void onSuccess(Parent result) {
                    setLoading(false);
                    Toast.makeText(ParentFormActivity.this, "Parent updated", Toast.LENGTH_SHORT).show();
                    finish();
                }

                @Override
                public void onError(String message) {
                    setLoading(false);
                    Toast.makeText(ParentFormActivity.this, message, Toast.LENGTH_LONG).show();
                }
            });
        }
    }

    private void setLoading(boolean loading) {
        progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
        btnSave.setEnabled(!loading);
    }
}
