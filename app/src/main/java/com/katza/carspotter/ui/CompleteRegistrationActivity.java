package com.katza.carspotter.ui;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;

import com.katza.carspotter.R;
import com.katza.carspotter.viewmodels.CompleteRegistrationViewModel;

import java.util.Calendar;
import java.util.Locale;

public class CompleteRegistrationActivity extends AppCompatActivity {

    private EditText etFirstName, etLastName, etBirthDate;
    private Button btnSave;
    private ProgressBar progressBar;
    private CompleteRegistrationViewModel viewModel;
    private String birthDate = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_complete_registration);

        viewModel = new ViewModelProvider(this).get(CompleteRegistrationViewModel.class);

        etFirstName = findViewById(R.id.etFirstName);
        etLastName = findViewById(R.id.etLastName);
        etBirthDate = findViewById(R.id.etBirthDate);
        btnSave = findViewById(R.id.btnSave);
        progressBar = findViewById(R.id.progressBar);

        setupObservers();

        etBirthDate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                selectBirthDate();
            }
        });

        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String firstName = etFirstName.getText().toString().trim();
                String lastName = etLastName.getText().toString().trim();
                viewModel.saveUserProfile(firstName, lastName, birthDate);
            }
        });
    }

    private void setupObservers() {
        viewModel.getIsLoading().observe(this, new Observer<Boolean>() {
            @Override
            public void onChanged(Boolean isLoading) {
                boolean loading = Boolean.TRUE.equals(isLoading);
                if (progressBar != null) {
                    progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
                }
                btnSave.setEnabled(!loading);
            }
        });

        viewModel.getErrorMessage().observe(this, new Observer<String>() {
            @Override
            public void onChanged(String error) {
                if (error != null && !error.isEmpty()) {
                    Toast.makeText(CompleteRegistrationActivity.this, error, Toast.LENGTH_LONG).show();
                }
            }
        });

        viewModel.getIsSaved().observe(this, new Observer<Boolean>() {
            @Override
            public void onChanged(Boolean isSaved) {
                if (Boolean.TRUE.equals(isSaved)) {
                    startActivity(new Intent(CompleteRegistrationActivity.this, MainActivity.class));
                    finish();
                }
            }
        });
    }

    private void selectBirthDate() {
        Calendar calendar = Calendar.getInstance();
        DatePickerDialog dialog = new DatePickerDialog(this,
                new DatePickerDialog.OnDateSetListener() {
                    @Override
                    public void onDateSet(DatePicker view, int year, int month, int day) {
                        birthDate = String.format(Locale.US,
                                "%02d/%02d/%04d", day, month + 1, year);
                        etBirthDate.setText(birthDate);
                    }
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH));
        dialog.getDatePicker().setMaxDate(System.currentTimeMillis());
        dialog.show();
    }

    @Override
    protected void onStart() {
        super.onStart();
        if (!viewModel.isUserLoggedIn()) {
            startActivity(new Intent(CompleteRegistrationActivity.this, AuthActivity.class));
            finish();
        }
    }
}