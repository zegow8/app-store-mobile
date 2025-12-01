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
import android.widget.Toast;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import com.example.gamestorelyta.R;
import com.example.gamestorelyta.database.DatabaseHelper;
import com.example.gamestorelyta.model.Game;
import com.example.gamestorelyta.util.ImageUtils;
import java.io.IOException;

public class EditGameActivity extends AppCompatActivity {
    private static final int PICK_IMAGE_REQUEST = 1;

    private EditText etTitle, etDescription;
    private Spinner spinnerCategory;
    private Button btnUpdate, btnDelete;
    private ImageButton fabEditImage;
    private ImageView ivThumbnailPreview;
    private DatabaseHelper databaseHelper;
    private Game game;
    private byte[] thumbnailBytes;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_game);

        // Ambil Game object dari intent
        game = getIntent().getParcelableExtra("GAME");
        databaseHelper = new DatabaseHelper(this);

        initViews();
        setupCategorySpinner();
        loadGameData();
        setListeners();
    }

    private void initViews() {
        etTitle = findViewById(R.id.etTitle);
        etDescription = findViewById(R.id.etDescription);
        spinnerCategory = findViewById(R.id.spinnerCategory);
        btnUpdate = findViewById(R.id.btnUpdate);
        btnDelete = findViewById(R.id.btnDelete);
        fabEditImage = findViewById(R.id.fabEditImage);
        ivThumbnailPreview = findViewById(R.id.ivThumbnailPreview);
    }

    private void setupCategorySpinner() {
        String[] categories = getResources().getStringArray(R.array.game_categories);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, categories);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(adapter);
    }

    private void loadGameData() {
        if (game != null) {
            etTitle.setText(game.getTitle());
            etDescription.setText(game.getDescription());

            // Set spinner selection
            String[] categories = getResources().getStringArray(R.array.game_categories);
            for (int i = 0; i < categories.length; i++) {
                if (categories[i].equals(game.getCategory())) {
                    spinnerCategory.setSelection(i);
                    break;
                }
            }

            // Load thumbnail
            thumbnailBytes = game.getThumbnail();
            if (thumbnailBytes != null) {
                Bitmap bitmap = ImageUtils.byteArrayToBitmap(thumbnailBytes);
                ivThumbnailPreview.setImageBitmap(bitmap);
            }
        }
    }

    private void setListeners() {
        fabEditImage.setOnClickListener(v -> selectImage());
        btnUpdate.setOnClickListener(v -> updateGame());
        btnDelete.setOnClickListener(v -> deleteGame());
    }

    private void selectImage() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        startActivityForResult(intent, PICK_IMAGE_REQUEST);
    }

    private void updateGame() {
        String title = etTitle.getText().toString().trim();
        String description = etDescription.getText().toString().trim();
        String category = spinnerCategory.getSelectedItem().toString();

        if (title.isEmpty()) {
            etTitle.setError("Title is required");
            return;
        }

        if (thumbnailBytes == null) {
            Toast.makeText(this, "Please select a thumbnail image", Toast.LENGTH_SHORT).show();
            return;
        }

        if (game != null) {
            game.setTitle(title);
            game.setDescription(description);
            game.setCategory(category);
            game.setThumbnail(thumbnailBytes);

            int result = databaseHelper.updateGame(game);
            if (result > 0) {
                Toast.makeText(this, "Game updated successfully", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Failed to update game", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void deleteGame() {
        if (game != null) {
            databaseHelper.deleteGame(game.getId());
            Toast.makeText(this, "Game deleted successfully", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == RESULT_OK && data != null) {
            Uri imageUri = data.getData();
            if (imageUri != null) {
                try {
                    Bitmap bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), imageUri);
                    // Resize biar ga terlalu besar
                    Bitmap resizedBitmap = Bitmap.createScaledBitmap(bitmap, 400, 400, true);
                    thumbnailBytes = ImageUtils.bitmapToByteArray(resizedBitmap);

                    ivThumbnailPreview.setImageBitmap(resizedBitmap);
                    Toast.makeText(this, "Image updated", Toast.LENGTH_SHORT).show();
                } catch (IOException e) {
                    e.printStackTrace();
                    Toast.makeText(this, "Failed to load image", Toast.LENGTH_SHORT).show();
                }
            }
        }
    }
}
