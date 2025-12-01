package com.example.gamestorelyta.activity;

import android.graphics.Bitmap;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.gamestorelyta.R;
import com.example.gamestorelyta.adapter.ScreenshotAdapter;
import com.example.gamestorelyta.database.DatabaseHelper;
import com.example.gamestorelyta.model.Game;
import com.example.gamestorelyta.model.Screenshot;
import com.example.gamestorelyta.util.ImageUtils;
import java.util.List;

public class GameDetailActivity extends AppCompatActivity {
    private ImageView ivThumbnail;
    private TextView tvTitle, tvCategory, tvDescription;
    private RecyclerView recyclerViewScreenshots;
    private DatabaseHelper databaseHelper;
    private Game game;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game_detail);

        // Terima Game object dari intent
        game = getIntent().getParcelableExtra("GAME");
        databaseHelper = new DatabaseHelper(this);

        initViews();
        loadGameDetail();
    }

    private void initViews() {
        ivThumbnail = findViewById(R.id.ivThumbnail);
        tvTitle = findViewById(R.id.tvTitle);
        tvCategory = findViewById(R.id.tvCategory);
        tvDescription = findViewById(R.id.tvDescription);
        recyclerViewScreenshots = findViewById(R.id.recyclerViewScreenshots);

        recyclerViewScreenshots.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
    }

    private void loadGameDetail() {
        if (game != null) {
            // Set main game info langsung dari object Game
            tvTitle.setText(game.getTitle());
            tvCategory.setText(game.getCategory());
            tvDescription.setText(game.getDescription());

            // Set thumbnail
            if (game.getThumbnail() != null) {
                Bitmap thumbnailBitmap = ImageUtils.byteArrayToBitmap(game.getThumbnail());
                ivThumbnail.setImageBitmap(thumbnailBitmap);
            } else {
                ivThumbnail.setImageResource(R.drawable.image_placeholder);
            }

            // Load screenshots
            loadScreenshots();
        }
    }

    private void loadScreenshots() {
        if (game != null) {
            List<Screenshot> screenshots = databaseHelper.getScreenshotsByGameId(game.getId());
            ScreenshotAdapter adapter = new ScreenshotAdapter(screenshots, null);
            recyclerViewScreenshots.setAdapter(adapter);
        }
    }
}