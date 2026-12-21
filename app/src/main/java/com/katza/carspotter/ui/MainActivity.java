package com.katza.carspotter.ui;

import android.Manifest;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;

import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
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
import com.katza.carspotter.viewmodels.MainViewModel;

import java.io.File;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private BottomNavigationView bottomNavigationView;
    private FloatingActionButton addCarFab;
    private MainViewModel viewModel;
    private RecyclerView scansRecyclerView;
    private CarScanAdapter scanAdapter;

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

    private Bitmap decodeAndRotateBitmap(Uri uri) {
        try (java.io.InputStream in = getContentResolver().openInputStream(uri)) {
            if (in == null) return null;
            Bitmap decoded = android.graphics.BitmapFactory.decodeStream(in);
            if (decoded == null) return null;

            try (java.io.InputStream exifIn = getContentResolver().openInputStream(uri)) {
                if (exifIn == null) return decoded;
                androidx.exifinterface.media.ExifInterface exif =
                        new androidx.exifinterface.media.ExifInterface(exifIn);
                int orientation = exif.getAttributeInt(
                        androidx.exifinterface.media.ExifInterface.TAG_ORIENTATION,
                        androidx.exifinterface.media.ExifInterface.ORIENTATION_NORMAL
                );
                int degrees = 0;
                if (orientation == androidx.exifinterface.media.ExifInterface.ORIENTATION_ROTATE_90) degrees = 90;
                else if (orientation == androidx.exifinterface.media.ExifInterface.ORIENTATION_ROTATE_180) degrees = 180;
                else if (orientation == androidx.exifinterface.media.ExifInterface.ORIENTATION_ROTATE_270) degrees = 270;

                if (degrees == 0) return decoded;
                android.graphics.Matrix matrix = new android.graphics.Matrix();
                matrix.postRotate(degrees);
                Bitmap rotated = Bitmap.createBitmap(decoded, 0, 0, decoded.getWidth(), decoded.getHeight(), matrix, true);
                if (rotated != decoded) decoded.recycle();
                return rotated;
            }
        } catch (Exception e) {
            return null;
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
                        rawPhoto = decodeAndRotateBitmap(photoUri);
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

                    Bitmap squareCarPhoto = cropToSquare(rawPhoto);
                    Toast.makeText(MainActivity.this, "Car photo captured!", Toast.LENGTH_SHORT).show();
                    viewModel.onCarScanned(squareCarPhoto);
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

        viewModel = new ViewModelProvider(this).get(MainViewModel.class);

        bottomNavigationView = findViewById(R.id.bottomNavigationView);
        addCarFab = findViewById(R.id.addCarFab);

        bottomNavigationView.setSelectedItemId(R.id.nav_collection);

        viewModel.getStatusMessage().observe(this, new Observer<String>() {
            @Override
            public void onChanged(String message) {
                if (message != null) {
                    Toast.makeText(MainActivity.this, message, Toast.LENGTH_SHORT).show();
                }
            }
        });

        bottomNavigationView.setOnItemSelectedListener(new NavigationBarView.OnItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                int id = item.getItemId();

                if (id == R.id.nav_collection) {
                    return true;
                } else if (id == R.id.nav_friends) {
                    Intent intent = new Intent(MainActivity.this, AddFriendsActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                    startActivity(intent);
                    return true;
                } else if (id == R.id.nav_settings) {
                    Intent intent = new Intent(MainActivity.this, SettingsActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                    startActivity(intent);
                    return true;
                }
                return false;
            }
        });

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

        scansRecyclerView = findViewById(R.id.scansRecyclerView);
        scansRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        scanAdapter = new CarScanAdapter();
        scansRecyclerView.setAdapter(scanAdapter);

        viewModel.getScans().observe(this, new Observer<List<CarScan>>() {
            @Override
            public void onChanged(List<CarScan> scans) {
                scanAdapter.setScans(scans);
            }
        });

        viewModel.loadScans();
    }

    private Bitmap cropToSquare(Bitmap bitmap) {
        int width = bitmap.getWidth();
        int height = bitmap.getHeight();
        int newEdge = Math.min(width, height);

        int xOffset = (width - newEdge) / 2;
        int yOffset = (height - newEdge) / 2;

        return Bitmap.createBitmap(bitmap, xOffset, yOffset, newEdge, newEdge);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (bottomNavigationView != null) {
            bottomNavigationView.setSelectedItemId(R.id.nav_collection);
        }
        viewModel.loadScans();
    }
}