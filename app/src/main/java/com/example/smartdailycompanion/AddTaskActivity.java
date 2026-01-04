package com.example.smartdailycompanion;

import android.Manifest;
import android.content.Intent;
import android.content.SharedPreferences;  // ADD THIS IMPORT
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.io.ByteArrayOutputStream;
import java.lang.reflect.Type;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

public class AddTaskActivity extends AppCompatActivity {

    private static final int CAMERA_REQUEST_CODE = 100;
    private static final int CAMERA_PERMISSION_CODE = 101;

    private EditText taskTitleEditText, taskDescriptionEditText;
    private Button saveTaskButton, takePhotoButton;
    private ImageView taskImageView;
    private SharedPreferences sharedPreferences;
    private Gson gson;
    private Bitmap taskPhoto;
    private String imageBase64 = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_task);

        sharedPreferences = getSharedPreferences("TaskPrefs", MODE_PRIVATE);
        gson = new Gson();

        initializeViews();
        setupClickListeners();
    }

    private void initializeViews() {
        taskTitleEditText = findViewById(R.id.task_title_edittext);
        taskDescriptionEditText = findViewById(R.id.task_description_edittext);
        saveTaskButton = findViewById(R.id.save_task_button);
        takePhotoButton = findViewById(R.id.take_photo_button);
        taskImageView = findViewById(R.id.task_image_view);
    }

    private void setupClickListeners() {
        saveTaskButton.setOnClickListener(v -> saveTask());

        takePhotoButton.setOnClickListener(v -> {
            if (checkCameraPermission()) {
                openCamera();
            } else {
                requestCameraPermission();
            }
        });
    }

    private boolean checkCameraPermission() {
        return ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED;
    }

    private void requestCameraPermission() {
        ActivityCompat.requestPermissions(this,
                new String[]{Manifest.permission.CAMERA},
                CAMERA_PERMISSION_CODE);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == CAMERA_PERMISSION_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                openCamera();
            } else {
                Toast.makeText(this, "Camera permission denied", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void openCamera() {
        Intent cameraIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        if (cameraIntent.resolveActivity(getPackageManager()) != null) {
            startActivityForResult(cameraIntent, CAMERA_REQUEST_CODE);
        } else {
            Toast.makeText(this, "No camera app found", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == CAMERA_REQUEST_CODE && resultCode == RESULT_OK) {
            if (data != null && data.getExtras() != null) {
                taskPhoto = (Bitmap) data.getExtras().get("data");
                taskImageView.setImageBitmap(taskPhoto);

                // Convert bitmap to base64 for storage
                ByteArrayOutputStream stream = new ByteArrayOutputStream();
                taskPhoto.compress(Bitmap.CompressFormat.PNG, 100, stream);
                byte[] byteArray = stream.toByteArray();
                imageBase64 = android.util.Base64.encodeToString(byteArray, android.util.Base64.DEFAULT);

                Toast.makeText(this, "Photo captured!", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void saveTask() {
        String title = taskTitleEditText.getText().toString().trim();
        String description = taskDescriptionEditText.getText().toString().trim();

        if (TextUtils.isEmpty(title)) {
            taskTitleEditText.setError("Task title is required");
            return;
        }

        // Generate unique ID and timestamp
        String id = UUID.randomUUID().toString();
        String timestamp = new SimpleDateFormat("dd-MM-yyyy HH:mm", Locale.getDefault())
                .format(new Date());

        // Create new task with optional image
        Task newTask = new Task(id, title, description, timestamp);
        if (!imageBase64.isEmpty()) {
            newTask.setImageBase64(imageBase64);
        }

        // Get existing tasks
        String tasksJson = sharedPreferences.getString("tasks", "[]");
        Type taskListType = new TypeToken<ArrayList<Task>>(){}.getType();
        List<Task> tasks = gson.fromJson(tasksJson, taskListType);

        if (tasks == null) {
            tasks = new ArrayList<>();
        }

        // Add new task
        tasks.add(newTask);

        // Save back to SharedPreferences
        String updatedTasksJson = gson.toJson(tasks);
        sharedPreferences.edit()
                .putString("tasks", updatedTasksJson)
                .apply();

        Toast.makeText(this, "Task saved successfully!", Toast.LENGTH_SHORT).show();
        finish();
    }
}