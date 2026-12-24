package com.agridoc.ui;

import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Log;
import android.view.MotionEvent;
import android.view.View;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.camera.core.CameraSelector;
import androidx.camera.core.ExperimentalGetImage;
import androidx.camera.core.ImageAnalysis;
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
import java.io.FileOutputStream;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.util.concurrent.ExecutionException;

public class CameraActivity extends AppCompatActivity {

    private static final String TAG = "CameraActivity";

    private PreviewView viewFinder;
    private View btnCapturePhoto;
    private ImageButton btnFlash, btnClose;
    private View btnSwitchCamera, btnGallery;
    private LinearLayout layoutPermissionDenied;
    private Button btnGrantPermission;

    private ImageCapture imageCapture;
    private ProcessCameraProvider cameraProvider;
    private boolean isFrontCamera = false;
    private int flashModeState = 0; // 0: OFF (white), 1: ON (yellow), 2: AUTO (dynamic white/yellow based on light)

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
        btnClose = findViewById(R.id.btnClose);
        btnFlash = findViewById(R.id.btnFlash);
        btnSwitchCamera = findViewById(R.id.btnSwitchCamera);
        btnGallery = findViewById(R.id.btnGallery);
        layoutPermissionDenied = findViewById(R.id.layoutPermissionDenied);
        btnGrantPermission = findViewById(R.id.btnGrantPermission);
    }

    private void setupClickListeners() {
        if (btnClose != null) {
            btnClose.setOnClickListener(v -> finish());
        }

        // Clic direct pour cycler le flash (OFF blanc -> ON jaune -> AUTO avec A dynamique)
        if (btnFlash != null) {
            btnFlash.setOnClickListener(v -> {
                flashModeState = (flashModeState + 1) % 3;
                if (imageCapture != null) {
                    if (flashModeState == 0) {
                        imageCapture.setFlashMode(ImageCapture.FLASH_MODE_OFF);
                        btnFlash.setImageResource(R.drawable.ic_flash);
                        btnFlash.setColorFilter(Color.parseColor("#FFFFFF"));
                        Toast.makeText(this, "Flash : Désactivé", Toast.LENGTH_SHORT).show();
                    } else if (flashModeState == 1) {
                        imageCapture.setFlashMode(ImageCapture.FLASH_MODE_ON);
                        btnFlash.setImageResource(R.drawable.ic_flash);
                        btnFlash.setColorFilter(Color.parseColor("#FFD700")); // Jaune
                        Toast.makeText(this, "Flash : Activé", Toast.LENGTH_SHORT).show();
                    } else {
                        imageCapture.setFlashMode(ImageCapture.FLASH_MODE_AUTO);
                        btnFlash.setImageResource(R.drawable.ic_flash_auto);
                        Toast.makeText(this, "Flash : Automatique", Toast.LENGTH_SHORT).show();
                    }
                }
            });
        }

        if (btnSwitchCamera != null) {
            btnSwitchCamera.setOnTouchListener((v, event) -> {
                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        v.animate().scaleX(1.15f).scaleY(1.15f).rotation(180f).setDuration(120).start();
                        return true;
                    case MotionEvent.ACTION_UP:
                    case MotionEvent.ACTION_CANCEL:
                        v.animate().scaleX(1.0f).scaleY(1.0f).rotation(0f).setDuration(120).start();
                        v.performClick();
                        isFrontCamera = !isFrontCamera;
                        startCamera();
                        return true;
                }
                return false;
            });
        }

        if (btnGallery != null) {
            btnGallery.setOnClickListener(v -> {
                Intent intent = new Intent(Intent.ACTION_PICK, android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
                startActivityForResult(intent, 100);
            });
        }

        if (btnCapturePhoto != null) {
            btnCapturePhoto.setOnTouchListener((v, event) -> {
                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        v.animate().scaleX(1.15f).scaleY(1.15f).setDuration(100).start();
                        v.setBackgroundResource(R.drawable.shutter_button_shape_pressed);
                        return true;
                    case MotionEvent.ACTION_UP:
                    case MotionEvent.ACTION_CANCEL:
                        v.animate().scaleX(1.0f).scaleY(1.0f).setDuration(100).start();
                        v.setBackgroundResource(R.drawable.shutter_button_shape);
                        v.performClick();
                        capturePhoto();
                        return true;
                }
                return false;
            });
        }

        btnGrantPermission.setOnClickListener(v -> PermissionManager.requestCameraPermission(
                CameraActivity.this,
                PermissionManager.CAMERA_PERMISSION_REQUEST_CODE
        ));
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 100 && resultCode == RESULT_OK && data != null && data.getData() != null) {
            android.net.Uri imageUri = data.getData();
            try {
                InputStream inputStream = getContentResolver().openInputStream(imageUri);
                File photoFile = new File(getCacheDir(), "agridoc_gallery_" + System.currentTimeMillis() + ".jpg");
                FileOutputStream outputStream = new FileOutputStream(photoFile);
                byte[] buffer = new byte[1024];
                int length;
                while ((length = inputStream.read(buffer)) > 0) {
                    outputStream.write(buffer, 0, length);
                }
                outputStream.close();
                inputStream.close();

                Intent intent = new Intent(CameraActivity.this, ResultActivity.class);
                intent.putExtra("image_path", photoFile.getAbsolutePath());
                startActivity(intent);
                finish();
            } catch (Exception e) {
                Log.e(TAG, "Erreur lors de la sélection de l'image de la galerie", e);
                Toast.makeText(this, "Erreur lors du chargement de l'image", Toast.LENGTH_SHORT).show();
            }
        }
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
                hideCameraUrlError();
            }
        }
    }

    private void hideCameraUrlError() {
        hideCameraUi();
        Toast.makeText(this, R.string.camera_permission_denied_message, Toast.LENGTH_LONG).show();
    }

    private void startCamera() {
        ListenableFuture<ProcessCameraProvider> cameraProviderFuture = ProcessCameraProvider.getInstance(this);

        cameraProviderFuture.addListener(() -> {
            try {
                cameraProvider = cameraProviderFuture.get();
                bindCameraUseCases();
            } catch (ExecutionException | InterruptedException e) {
                Log.e(TAG, "Erreur d'initialisation du ProcessCameraProvider: ", e);
                Toast.makeText(this, "Erreur de la caméra", Toast.LENGTH_SHORT).show();
            }
        }, ContextCompat.getMainExecutor(this));
    }

    @ExperimentalGetImage
    private void bindCameraUseCases() {
        if (cameraProvider == null) return;

        cameraProvider.unbindAll();

        Preview preview = new Preview.Builder().build();
        preview.setSurfaceProvider(viewFinder.getSurfaceProvider());

        int tfliteFlashMode = ImageCapture.FLASH_MODE_OFF;
        if (flashModeState == 1) {
            tfliteFlashMode = ImageCapture.FLASH_MODE_ON;
        } else if (flashModeState == 2) {
            tfliteFlashMode = ImageCapture.FLASH_MODE_AUTO;
        }

        imageCapture = new ImageCapture.Builder()
                .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                .setFlashMode(tfliteFlashMode)
                .build();

        ImageAnalysis imageAnalysis = new ImageAnalysis.Builder()
                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                .build();

        imageAnalysis.setAnalyzer(ContextCompat.getMainExecutor(this), image -> {
            android.media.Image mediaImage = image.getImage();
            if (mediaImage != null) {
                ByteBuffer buffer = mediaImage.getPlanes()[0].getBuffer();
                byte[] data = new byte[buffer.remaining()];
                buffer.get(data);

                long sum = 0;
                int sampleStep = Math.max(1, data.length / 100);
                for (int i = 0; i < data.length; i += sampleStep) {
                    sum += (data[i] & 0xFF);
                }
                long averageLuminance = sum / (data.length / sampleStep + 1);

                image.close();

                if (flashModeState == 2 && btnFlash != null) {
                    if (averageLuminance < 65) {
                        btnFlash.setColorFilter(Color.parseColor("#FFD700"));
                    } else {
                        btnFlash.setColorFilter(Color.parseColor("#FFFFFF"));
                    }
                }
            } else {
                image.close();
            }
        });

        CameraSelector cameraSelector = isFrontCamera ? CameraSelector.DEFAULT_FRONT_CAMERA : CameraSelector.DEFAULT_BACK_CAMERA;

        try {
            cameraProvider.bindToLifecycle(
                    this,
                    cameraSelector,
                    preview,
                    imageCapture,
                    imageAnalysis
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
