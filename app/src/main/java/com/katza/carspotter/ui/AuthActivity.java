package com.katza.carspotter.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;

import com.katza.carspotter.R;
import com.katza.carspotter.viewmodels.AuthViewModel;

public class AuthActivity extends AppCompatActivity {

    private EditText etEmail, etPassword;
    private Button btnLogin, btnRegister;
    private ProgressBar progressBar;
    private AuthViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_auth);

        viewModel = new ViewModelProvider(this).get(AuthViewModel.class);

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        btnRegister = findViewById(R.id.btnRegister);
        progressBar = findViewById(R.id.progressBar);

        setupObservers();
        setupButtons();
    }

    private void setupObservers() {
        viewModel.getIsLoading().observe(this, new Observer<Boolean>() {
            @Override
            public void onChanged(Boolean isLoading) {
                boolean loading = Boolean.TRUE.equals(isLoading);
                if (progressBar != null) {
                    progressBar.setVisibility(loading ? View.VISIBLE : View.GONE);
                }
                btnLogin.setEnabled(!loading);
                btnRegister.setEnabled(!loading);
            }
        });

        viewModel.getErrorMessage().observe(this, new Observer<String>() {
            @Override
            public void onChanged(String error) {
                if (error != null && !error.isEmpty()) {
                    Toast.makeText(AuthActivity.this, error, Toast.LENGTH_LONG).show();
                }
            }
        });

        viewModel.getNavigationEvent().observe(this, new Observer<AuthViewModel.Destination>() {
            @Override
            public void onChanged(AuthViewModel.Destination destination) {
                if (destination == null) return;
                if (destination == AuthViewModel.Destination.MAIN) {
                    startActivity(new Intent(AuthActivity.this, MainActivity.class));
                    finish();
                } else if (destination == AuthViewModel.Destination.COMPLETE_REGISTRATION) {
                    startActivity(new Intent(AuthActivity.this, CompleteRegistrationActivity.class));
                    finish();
                }
            }
        });
    }

    private void setupButtons() {
        btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String email = etEmail.getText().toString().trim();
                String password = etPassword.getText().toString();
                viewModel.login(email, password);
            }
        });

        btnRegister.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String email = etEmail.getText().toString().trim();
                String password = etPassword.getText().toString();
                viewModel.register(email, password);
            }
        });
    }

    @Override
    protected void onStart() {
        super.onStart();
        viewModel.checkCurrentUserProfile();
    }
}