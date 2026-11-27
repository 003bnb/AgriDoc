package com.agridoc.ui;

import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.camera.core.CameraSelector;
import androidx.camera.core.ImageCapture;
import androidx.camera.core.ImageCaptureException;
import androidx.camera.core.Preview;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.camera.view.PreviewView;
import androidx.core.content.ContextCompat;

import com.agridoc.R;
import com.agridoc.utils.PermissionManager;
import com.google.common.util.concurrent.ListenableFuture;

import java.io.File;
import java.util.concurrent.ExecutionException;

public class CameraActivity extends AppCompatActivity {

    private static final String TAG = "CameraActivity";

    private PreviewView viewFinder;
    private View btnCapturePhoto;
    private ImageButton btnFlash, btnSettings, btnSwitchCamera;
    private ImageView ivThumbnail;
    private LinearLayout layoutPermissionDenied;
    private Button btnGrantPermission;

    private ImageCapture imageCapture;
    private ProcessCameraProvider cameraProvider;
    private boolean isFrontCamera = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_camera);

        initViews();
        setupClickListeners();
        checkAndRequestPermissions();
    }

    private void initViews() {
        viewFinder = findViewById(R.id.viewFinder);
        btnCapturePhoto = findViewById(R.id.btnCapturePhoto);
        btnFlash = findViewById(R.id.btnFlash);
        btnSettings = findViewById(R.id.btnSettings);
        btnSwitchCamera = findViewById(R.id.btnSwitchCamera);
        ivThumbnail = findViewById(R.id.ivThumbnail);
        layoutPermissionDenied = findViewById(R.id.layoutPermissionDenied);
        btnGrantPermission = findViewById(R.id.btnGrantPermission);
    }

    private void setupClickListeners() {
        if (btnFlash != null) {
            btnFlash.setOnClickListener(v -> finish()); // Tap flash to go back to dashboard
        }
        if (btnSettings != null) {
            btnSettings.setOnClickListener(v -> {
                Intent intent = new Intent(CameraActivity.this, AboutActivity.class);
                startActivity(intent);
            });
        }
        if (btnSwitchCamera != null) {
            btnSwitchCamera.setOnClickListener(v -> {
                isFrontCamera = !isFrontCamera;
                startCamera();
            });
        }
        btnCapturePhoto.setOnClickListener(v -> capturePhoto());

        btnGrantPermission.setOnClickListener(v -> PermissionManager.requestCameraPermission(
                CameraActivity.this,
                PermissionManager.CAMERA_PERMISSION_REQUEST_CODE
        ));
    }

    private void checkAndRequestPermissions() {
        if (PermissionManager.hasCameraPermission(this)) {
            showCameraUi();
            startCamera();
        } else {
            hideCameraUi();
            PermissionManager.requestCameraPermission(this, PermissionManager.CAMERA_PERMISSION_REQUEST_CODE);
        }
    }

    private void showCameraUi() {
        layoutPermissionDenied.setVisibility(View.GONE);
        viewFinder.setVisibility(View.VISIBLE);
        btnCapturePhoto.setVisibility(View.VISIBLE);
    }

    private void hideCameraUi() {
        layoutPermissionDenied.setVisibility(View.VISIBLE);
        viewFinder.setVisibility(View.GONE);
        btnCapturePhoto.setVisibility(View.GONE);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PermissionManager.CAMERA_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                showCameraUi();
                startCamera();
            } else {
                hideCameraUi();
                Toast.makeText(this, R.string.camera_permission_denied_message, Toast.LENGTH_LONG).show();
            }
        }
    }

    private void startCamera() {
        ListenableFuture<ProcessCameraProvider> cameraProviderFuture = ProcessCameraProvider.getInstance(this);

        cameraProviderFuture.addListener(() -> {
            try {
                cameraProvider = cameraProviderFuture.get();
                bindCameraUseCases();
            } catch (ExecutionException | InterruptedException e) {
                Log.e(TAG, "Erreur d'initialisation du ProcessCameraProvider: ", e);
                Toast.makeText(this, R.string.camera_capture_error, Toast.LENGTH_SHORT).show();
            }
        }, ContextCompat.getMainExecutor(this));
    }

    private void bindCameraUseCases() {
        if (cameraProvider == null) return;

        cameraProvider.unbindAll();

        Preview preview = new Preview.Builder().build();
        preview.setSurfaceProvider(viewFinder.getSurfaceProvider());

        imageCapture = new ImageCapture.Builder()
                .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                .build();

        CameraSelector cameraSelector = isFrontCamera ? CameraSelector.DEFAULT_FRONT_CAMERA : CameraSelector.DEFAULT_BACK_CAMERA;

        try {
            cameraProvider.bindToLifecycle(
                    this,
                    cameraSelector,
                    preview,
                    imageCapture
            );
        } catch (Exception e) {
            Log.e(TAG, "Erreur lors de la liaison des cas d'usage CameraX: ", e);
        }
    }

    private void capturePhoto() {
        if (imageCapture == null) {
            Log.e(TAG, "ImageCapture n'est pas initialisé.");
            return;
        }

        File photoFile = new File(getCacheDir(), "agridoc_scan_" + System.currentTimeMillis() + ".jpg");
        ImageCapture.OutputFileOptions outputFileOptions = new ImageCapture.OutputFileOptions.Builder(photoFile).build();

        btnCapturePhoto.setEnabled(false);

        imageCapture.takePicture(
                outputFileOptions,
                ContextCompat.getMainExecutor(this),
                new ImageCapture.OnImageSavedCallback() {
                    @Override
                    public void onImageSaved(@NonNull ImageCapture.OutputFileResults outputFileResults) {
                        btnCapturePhoto.setEnabled(true);
                        Log.d(TAG, "Photo capturée avec succès : " + photoFile.getAbsolutePath());

                        // Afficher la miniature
                        if (ivThumbnail != null) {
                            ivThumbnail.setImageBitmap(android.graphics.BitmapFactory.decodeFile(photoFile.getAbsolutePath()));
                        }

                        Intent intent = new Intent(CameraActivity.this, ResultActivity.class);
                        intent.putExtra("image_path", photoFile.getAbsolutePath());
                        startActivity(intent);
                        finish();
                    }

                    @Override
                    public void onError(@NonNull ImageCaptureException exception) {
                        btnCapturePhoto.setEnabled(true);
                        Log.e(TAG, "Erreur lors de la prise de vue : ", exception);
                        Toast.makeText(CameraActivity.this, R.string.camera_capture_error, Toast.LENGTH_SHORT).show();
                    }
                }
        );
    }
}
