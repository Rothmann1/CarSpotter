package com.katza.carspotter.ui;

import android.Manifest;
import android.content.ActivityNotFoundException;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.MenuItem;
import android.view.View;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.ViewFlipper;

import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.Observer;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.navigation.NavigationBarView;
import com.katza.carspotter.R;
import com.katza.carspotter.models.CarScan;
import com.katza.carspotter.viewmodels.AddFriendsViewModel;
import com.katza.carspotter.viewmodels.MainViewModel;
import com.katza.carspotter.viewmodels.SettingsViewModel;

import java.io.File;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private BottomNavigationView bottomNavigationView;
    private ViewFlipper viewFlipper;

    // Collection View references
    private FloatingActionButton addCarFab;
    private RecyclerView scansRecyclerView;
    private CarScanAdapter scanAdapter;
    private MainViewModel mainViewModel;

    // Friends View references
    private EditText searchEditText;
    private RecyclerView searchResultsRecyclerView;
    private AddFriendsViewModel addFriendsViewModel;

    // Settings View references
    private Switch switchNotifications;
    private Switch switchDarkMode;
    private Button resetButton;
    private Button logoutButton;
    private TextView tvUserName;
    private SettingsViewModel settingsViewModel;

    private Uri pendingPhotoUri;

    private void openCamera() {
        Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        try {
            File cacheDir = new File(getCacheDir(), "camera_scans");
            if (!cacheDir.exists()) {
                cacheDir.mkdirs();
            }
            File photoFile = File.createTempFile("car_", ".jpg", cacheDir);
            pendingPhotoUri = androidx.core.content.FileProvider.getUriForFile(
                    this,
                    getPackageName() + ".fileprovider",
                    photoFile
            );
            takePictureIntent.putExtra(MediaStore.EXTRA_OUTPUT, pendingPhotoUri);
            takePictureIntent.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
            cameraLauncher.launch(takePictureIntent);
        } catch (ActivityNotFoundException | java.io.IOException e) {
            pendingPhotoUri = null;
            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void deleteTempPhoto(Uri uri) {
        if (uri != null) {
            getContentResolver().delete(uri, null, null);
        }
    }

    private final ActivityResultLauncher<Intent> cameraLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            new ActivityResultCallback<ActivityResult>() {
                @Override
                public void onActivityResult(ActivityResult result) {
                    Uri photoUri = pendingPhotoUri;
                    pendingPhotoUri = null;

                    if (result.getResultCode() != RESULT_OK) {
                        deleteTempPhoto(photoUri);
                        return;
                    }

                    Bitmap rawPhoto = null;
                    if (photoUri != null) {
                        rawPhoto = com.katza.carspotter.utils.ImageUtils.decodeAndRotateBitmap(MainActivity.this, photoUri);
                        deleteTempPhoto(photoUri);
                    }

                    if (rawPhoto == null && result.getData() != null) {
                        Bundle extras = result.getData().getExtras();
                        if (extras != null) {
                            rawPhoto = (Bitmap) extras.get("data");
                        }
                    }

                    if (rawPhoto == null) {
                        Toast.makeText(MainActivity.this, "Could not read captured photo", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    Bitmap squareCarPhoto = com.katza.carspotter.utils.ImageUtils.cropToSquare(rawPhoto);
                    Toast.makeText(MainActivity.this, "Car photo captured!", Toast.LENGTH_SHORT).show();
                    mainViewModel.onCarScanned(squareCarPhoto);
                }
            }
    );

    private final ActivityResultLauncher<String> requestPermissionLauncher = registerForActivityResult(
            new ActivityResultContracts.RequestPermission(),
            new ActivityResultCallback<Boolean>() {
                @Override
                public void onActivityResult(Boolean isGranted) {
                    if (isGranted) {
                        openCamera();
                    } else {
                        Toast.makeText(MainActivity.this, "Camera permission is required to spot cars", Toast.LENGTH_SHORT).show();
                    }
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize ViewModels
        mainViewModel = new ViewModelProvider(this).get(MainViewModel.class);
        addFriendsViewModel = new ViewModelProvider(this).get(AddFriendsViewModel.class);
        settingsViewModel = new ViewModelProvider(this).get(SettingsViewModel.class);

        Boolean isDarkMode = settingsViewModel.getDarkModeEnabled().getValue();
        if (isDarkMode != null && isDarkMode) {
            androidx.appcompat.app.AppCompatDelegate.setDefaultNightMode(androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_YES);
        } else {
            androidx.appcompat.app.AppCompatDelegate.setDefaultNightMode(androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_NO);
        }

        bottomNavigationView = findViewById(R.id.bottomNavigationView);
        viewFlipper = findViewById(R.id.viewFlipper);

        // Bind Friends Tab Views
        searchEditText = findViewById(R.id.searchEditText);
        searchResultsRecyclerView = findViewById(R.id.searchResultsRecyclerView);
        searchResultsRecyclerView.setLayoutManager(new LinearLayoutManager(this));

        searchEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                addFriendsViewModel.setSearchQuery(s != null ? s.toString() : "");
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        // Bind Collection / Main Tab Views
        addCarFab = findViewById(R.id.addCarFab);
        scansRecyclerView = findViewById(R.id.scansRecyclerView);
        scansRecyclerView.setLayoutManager(new androidx.recyclerview.widget.GridLayoutManager(this, 2));
        scanAdapter = new CarScanAdapter();
        scanAdapter.setOnItemLongClickListener(new CarScanAdapter.OnItemLongClickListener() {
            @Override
            public boolean onItemLongClick(final CarScan scan, int position) {
                String name = (scan.getMake() != null ? scan.getMake() : "") + " "
                        + (scan.getModel() != null ? scan.getModel() : "");
                String displayName = name.trim().isEmpty() ? "this scan" : name.trim();

                new AlertDialog.Builder(MainActivity.this)
                        .setTitle("Delete Car Scan")
                        .setMessage("Are you sure you want to delete " + displayName + "?")
                        .setPositiveButton("Delete", new DialogInterface.OnClickListener() {
                            @Override
                            public void onClick(DialogInterface dialog, int which) {
                                mainViewModel.deleteScan(scan);
                            }
                        })
                        .setNegativeButton("Cancel", null)
                        .show();
                return true;
            }
        });
        scansRecyclerView.setAdapter(scanAdapter);

        addCarFab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (ContextCompat.checkSelfPermission(MainActivity.this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                    openCamera();
                } else {
                    requestPermissionLauncher.launch(Manifest.permission.CAMERA);
                }
            }
        });

        mainViewModel.getScans().observe(this, new Observer<List<CarScan>>() {
            @Override
            public void onChanged(List<CarScan> scans) {
                scanAdapter.setScans(scans);
            }
        });

        mainViewModel.getStatusMessage().observe(this, new Observer<String>() {
            @Override
            public void onChanged(String message) {
                if (message != null) {
                    Toast.makeText(MainActivity.this, message, Toast.LENGTH_SHORT).show();
                }
            }
        });

        // Bind Settings Tab Views
        switchNotifications = findViewById(R.id.switchNotifications);
        switchDarkMode = findViewById(R.id.switchDarkMode);
        resetButton = findViewById(R.id.resetButton);
        logoutButton = findViewById(R.id.logoutButton);
        tvUserName = findViewById(R.id.tvUserName);

        settingsViewModel.getUserName().observe(this, new Observer<String>() {
            @Override
            public void onChanged(String name) {
                if (name != null && tvUserName != null) {
                    tvUserName.setText(name);
                }
            }
        });

        settingsViewModel.getLoggedOut().observe(this, new Observer<Boolean>() {
            @Override
            public void onChanged(Boolean loggedOut) {
                if (loggedOut != null && loggedOut) {
                    Intent intent = new Intent(MainActivity.this, AuthActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    Toast.makeText(MainActivity.this, "Logged out successfully", Toast.LENGTH_SHORT).show();
                    finish();
                }
            }
        });

        settingsViewModel.getNotificationsEnabled().observe(this, new Observer<Boolean>() {
            @Override
            public void onChanged(Boolean enabled) {
                if (enabled != null && switchNotifications.isChecked() != enabled) {
                    switchNotifications.setChecked(enabled);
                }
            }
        });

        settingsViewModel.getDarkModeEnabled().observe(this, new Observer<Boolean>() {
            @Override
            public void onChanged(Boolean enabled) {
                if (enabled != null && switchDarkMode.isChecked() != enabled) {
                    switchDarkMode.setChecked(enabled);
                }
            }
        });

        settingsViewModel.getToastMessage().observe(this, new Observer<String>() {
            @Override
            public void onChanged(String message) {
                if (message != null) {
                    Toast.makeText(MainActivity.this, message, Toast.LENGTH_SHORT).show();
                }
            }
        });

        switchNotifications.setOnCheckedChangeListener(new android.widget.CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(android.widget.CompoundButton buttonView, boolean isChecked) {
                settingsViewModel.updateNotificationsEnabled(isChecked);
            }
        });

        switchDarkMode.setOnCheckedChangeListener(new android.widget.CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(android.widget.CompoundButton buttonView, boolean isChecked) {
                settingsViewModel.updateDarkModeEnabled(isChecked);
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
                settingsViewModel.logout();
            }
        });

        settingsViewModel.getResetInProgress().observe(this, new Observer<Boolean>() {
            @Override
            public void onChanged(Boolean inProgress) {
                if (inProgress != null) {
                    resetButton.setEnabled(!inProgress);
                }
            }
        });

        // Restore or set default selected tab
        if (savedInstanceState != null) {
            int savedTabId = savedInstanceState.getInt("selected_tab", R.id.nav_collection);
            int savedFlipperChild = savedInstanceState.getInt("flipper_child", 1);
            bottomNavigationView.setSelectedItemId(savedTabId);
            viewFlipper.setDisplayedChild(savedFlipperChild);
        } else {
            bottomNavigationView.setSelectedItemId(R.id.nav_collection);
            viewFlipper.setDisplayedChild(1);
        }

        bottomNavigationView.setOnItemSelectedListener(new NavigationBarView.OnItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                int id = item.getItemId();
                int currentIndex = viewFlipper.getDisplayedChild();
                int targetIndex = currentIndex;

                if (id == R.id.nav_friends) {
                    targetIndex = 0;
                } else if (id == R.id.nav_collection) {
                    targetIndex = 1;
                } else if (id == R.id.nav_settings) {
                    targetIndex = 2;
                }

                if (targetIndex != currentIndex) {
                    if (targetIndex > currentIndex) {
                        viewFlipper.setInAnimation(AnimationUtils.loadAnimation(MainActivity.this, R.anim.slide_in_right));
                        viewFlipper.setOutAnimation(AnimationUtils.loadAnimation(MainActivity.this, R.anim.slide_out_left));
                    } else {
                        viewFlipper.setInAnimation(AnimationUtils.loadAnimation(MainActivity.this, R.anim.slide_in_left));
                        viewFlipper.setOutAnimation(AnimationUtils.loadAnimation(MainActivity.this, R.anim.slide_out_right));
                    }
                    viewFlipper.setDisplayedChild(targetIndex);
                }
                return true;
            }
        });

        mainViewModel.loadScans();
    }

    private void showResetConfirmationDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Reset Progress")
                .setMessage("Are you sure you want to reset your car collection progress? This cannot be undone.")
                .setPositiveButton("Reset", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        settingsViewModel.resetProgress();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt("selected_tab", bottomNavigationView.getSelectedItemId());
        outState.putInt("flipper_child", viewFlipper.getDisplayedChild());
    }

    @Override
    protected void onStart() {
        super.onStart();
        if (com.google.firebase.auth.FirebaseAuth.getInstance().getCurrentUser() == null) {
            startActivity(new Intent(this, AuthActivity.class));
            finish();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        mainViewModel.loadScans();
    }
}
