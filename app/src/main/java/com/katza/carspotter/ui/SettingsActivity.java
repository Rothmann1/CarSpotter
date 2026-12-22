package com.katza.carspotter.ui;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.ImageButton;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;

import com.katza.carspotter.R;
import com.katza.carspotter.viewmodels.SettingsViewModel;

public class SettingsActivity extends AppCompatActivity {

    private Switch switchNotifications;
    private Button resetButton;
    private Button logoutButton;
    private ImageButton backButton;
    private TextView tvUserName;
    private SettingsViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        viewModel = new ViewModelProvider(this).get(SettingsViewModel.class);
        backButton = findViewById(R.id.backButton);
        switchNotifications = findViewById(R.id.switchNotifications);
        resetButton = findViewById(R.id.resetButton);
        logoutButton = findViewById(R.id.logoutButton);
        tvUserName = findViewById(R.id.tvUserName);

        viewModel.getUserName().observe(this, new Observer<String>() {
            @Override
            public void onChanged(String name) {
                if (name != null && tvUserName != null) {
                    tvUserName.setText(name);
                }
            }
        });

        viewModel.getLoggedOut().observe(this, new Observer<Boolean>() {
            @Override
            public void onChanged(Boolean loggedOut) {
                if (loggedOut != null && loggedOut) {
                    Intent intent = new Intent(SettingsActivity.this, AuthActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    Toast.makeText(SettingsActivity.this, "Logged out successfully", Toast.LENGTH_SHORT).show();
                    finish();
                }
            }
        });

        viewModel.getNotificationsEnabled().observe(this, new Observer<Boolean>() {
            @Override
            public void onChanged(Boolean enabled) {
                if (enabled != null && switchNotifications.isChecked() != enabled) {
                    switchNotifications.setChecked(enabled);
                }
            }
        });

        viewModel.getToastMessage().observe(this, new Observer<String>() {
            @Override
            public void onChanged(String message) {
                if (message != null) {
                    Toast.makeText(SettingsActivity.this, message, Toast.LENGTH_SHORT).show();
                }
            }
        });

        switchNotifications.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                viewModel.updateNotificationsEnabled(isChecked);
            }
        });

        backButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        resetButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showResetConfirmationDialog();
            }

        });

        logoutButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                viewModel.logout();
            }
        });

        viewModel.getResetInProgress().observe(this, new Observer<Boolean>() {
            @Override
            public void onChanged(Boolean inProgress) {
                if (inProgress != null) {
                    resetButton.setEnabled(!inProgress);
                }
            }
        });
    }

    private void showResetConfirmationDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Reset Progress")
                .setMessage("Are you sure you want to reset your car collection progress? This cannot be undone.")
                .setPositiveButton("Reset", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        viewModel.resetProgress();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}