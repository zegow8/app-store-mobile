package com.example.gamestorelyta.activity;

import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.gamestorelyta.R;
import com.example.gamestorelyta.adapter.ScreenshotAdapter;
import com.example.gamestorelyta.database.DatabaseHelper;
import com.example.gamestorelyta.model.Game;
import com.example.gamestorelyta.model.Screenshot;
import com.example.gamestorelyta.util.ImageUtils;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class CreateGameActivity extends AppCompatActivity {
    private static final int PICK_THUMBNAIL_REQUEST = 1;
    private static final int PICK_SCREENSHOT_REQUEST = 2;

    private EditText etTitle, etDescription;
    private Spinner spinnerCategory;
    private Button btnSave, btnAddScreenshot;
    private ImageButton fabAddImage;
    private ImageView ivThumbnailPreview;
    private RecyclerView recyclerViewScreenshots;
    private TextView tvNoScreenshots;
    private DatabaseHelper databaseHelper;
    private int userId;
    private byte[] thumbnailBytes;
    private List<Screenshot> screenshotList;
    private ScreenshotAdapter screenshotAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_game);

        userId = getIntent().getIntExtra("USER_ID", -1);
        databaseHelper = new DatabaseHelper(this);
        screenshotList = new ArrayList<>();

        initViews();
        setupCategorySpinner();
        setupScreenshotRecyclerView();
        setListeners();
    }

    private void initViews() {
        etTitle = findViewById(R.id.etTitle);
        etDescription = findViewById(R.id.etDescription);
        spinnerCategory = findViewById(R.id.spinnerCategory);
        btnSave = findViewById(R.id.btnSave);
        btnAddScreenshot = findViewById(R.id.btnAddScreenshot);
        fabAddImage = findViewById(R.id.fabAddImage);
        ivThumbnailPreview = findViewById(R.id.ivThumbnailPreview);
        recyclerViewScreenshots = findViewById(R.id.recyclerViewScreenshots);
        tvNoScreenshots = findViewById(R.id.tvNoScreenshots);
    }

    private void setupCategorySpinner() {
        String[] categories = getResources().getStringArray(R.array.game_categories);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, categories);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(adapter);
    }

    private void setupScreenshotRecyclerView() {
        // FIX: Gunakan empty list dulu
        screenshotAdapter = new ScreenshotAdapter(new ArrayList<>(), null);
        recyclerViewScreenshots.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        recyclerViewScreenshots.setAdapter(screenshotAdapter);
        updateScreenshotVisibility();
    }

    private void setListeners() {
        fabAddImage.setOnClickListener(v -> selectImage(PICK_THUMBNAIL_REQUEST, "Select Thumbnail"));
        btnAddScreenshot.setOnClickListener(v -> selectImage(PICK_SCREENSHOT_REQUEST, "Select Screenshot"));
        btnSave.setOnClickListener(v -> saveGame());
    }

    private void selectImage(int requestCode, String title) {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("image/*");
        intent.addCategory(Intent.CATEGORY_OPENABLE);

        try {
            startActivityForResult(Intent.createChooser(intent, title), requestCode);
        } catch (Exception e) {
            Toast.makeText(this, "Tidak bisa buka file manager", Toast.LENGTH_SHORT).show();
        }
    }

    private void saveGame() {
        String title = etTitle.getText().toString().trim();
        String description = etDescription.getText().toString().trim();
        String category = spinnerCategory.getSelectedItem().toString();

        if (title.isEmpty() || description.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        if (thumbnailBytes == null) {
            Toast.makeText(this, "Please select a thumbnail image", Toast.LENGTH_SHORT).show();
            return;
        }

        // Create game
        Game game = new Game(userId, title, description, category, thumbnailBytes);
        long gameId = databaseHelper.addGame(game);

        if (gameId != -1) {
            // Save screenshots
            saveScreenshots((int) gameId);
            Toast.makeText(this, "Game created successfully", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Failed to create game", Toast.LENGTH_SHORT).show();
        }
    }

    private void saveScreenshots(int gameId) {
        for (Screenshot screenshot : screenshotList) {
            screenshot.setGameId(gameId);
            databaseHelper.addScreenshot(screenshot);
        }
    }

    private void updateScreenshotList() {
        screenshotAdapter.updateData(screenshotList);
        updateScreenshotVisibility();
    }

    private void updateScreenshotVisibility() {
        if (screenshotList.isEmpty()) {
            recyclerViewScreenshots.setVisibility(android.view.View.GONE);
            tvNoScreenshots.setVisibility(android.view.View.VISIBLE);
        } else {
            recyclerViewScreenshots.setVisibility(android.view.View.VISIBLE);
            tvNoScreenshots.setVisibility(android.view.View.GONE);
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode == RESULT_OK && data != null) {
            Uri imageUri = data.getData();
            if (imageUri != null) {
                try {
                    Bitmap bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), imageUri);

                    if (requestCode == PICK_THUMBNAIL_REQUEST) {
                        // Handle thumbnail
                        Bitmap resizedBitmap = Bitmap.createScaledBitmap(bitmap, 400, 400, true);
                        thumbnailBytes = ImageUtils.bitmapToByteArray(resizedBitmap);
                        ivThumbnailPreview.setImageBitmap(resizedBitmap);
                        Toast.makeText(this, "Thumbnail selected", Toast.LENGTH_SHORT).show();

                    } else if (requestCode == PICK_SCREENSHOT_REQUEST) {
                        // Handle screenshot - FIX: langsung buat Screenshot object
                        Bitmap resizedBitmap = Bitmap.createScaledBitmap(bitmap, 600, 400, true);
                        byte[] screenshotBytes = ImageUtils.bitmapToByteArray(resizedBitmap);

                        Screenshot screenshot = new Screenshot();
                        screenshot.setImage(screenshotBytes);
                        screenshotList.add(screenshot);

                        updateScreenshotList();
                        Toast.makeText(this, "Screenshot added (" + screenshotList.size() + ")", Toast.LENGTH_SHORT).show();
                    }

                } catch (IOException e) {
                    e.printStackTrace();
                    Toast.makeText(this, "Failed to load image", Toast.LENGTH_SHORT).show();
                }
            }
        }
    }
}