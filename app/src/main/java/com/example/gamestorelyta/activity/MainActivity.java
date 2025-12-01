package com.example.gamestorelyta.activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.gamestorelyta.R;
import com.example.gamestorelyta.adapter.GameAdapter;
import com.example.gamestorelyta.database.DatabaseHelper;
import com.example.gamestorelyta.model.Game;
import java.util.List;

public class MainActivity extends AppCompatActivity {
    private RecyclerView recyclerView;
    private GameAdapter gameAdapter;
    private DatabaseHelper databaseHelper;
    private int userId;
    private Button fabAdd;
    private EditText etSearch;
    private Spinner spinnerCategory;
    private Button btnSearch;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        userId = getIntent().getIntExtra("USER_ID", -1);
        databaseHelper = new DatabaseHelper(this);

        initViews();
        setupCategorySpinner();
        loadGames("", "All Categories");
        setListeners();
    }

    private void initViews() {
        recyclerView = findViewById(R.id.recyclerView);
        fabAdd = findViewById(R.id.fabAdd);
        etSearch = findViewById(R.id.etSearch);
        spinnerCategory = findViewById(R.id.spinnerCategory);
        btnSearch = findViewById(R.id.btnSearch);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
    }

    private void setupCategorySpinner() {
        String[] categories = getResources().getStringArray(R.array.game_categories);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, categories);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(adapter);
    }

    private void setListeners() {
        fabAdd.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, CreateGameActivity.class);
            intent.putExtra("USER_ID", userId);
            startActivity(intent);
        });

        btnSearch.setOnClickListener(v -> {
            String query = etSearch.getText().toString().trim();
            String category = spinnerCategory.getSelectedItem().toString();
            loadGames(query, category);
        });
    }

    private void loadGames(String query, String category) {
        List<Game> games = databaseHelper.searchGames(userId, query, category);
        if (gameAdapter == null) {
            gameAdapter = new GameAdapter(games, this::onGameClick);
            recyclerView.setAdapter(gameAdapter);
        } else {
            gameAdapter.updateData(games);
        }
    }

    private void onGameClick(Game game, String action) {
        switch (action) {
            case "VIEW":
                Intent detailIntent = new Intent(this, GameDetailActivity.class);
                detailIntent.putExtra("GAME", game); // Kirim object Game langsung
                startActivity(detailIntent);
                break;
            case "EDIT":
                Intent editIntent = new Intent(this, EditGameActivity.class);
                editIntent.putExtra("GAME", game); // Juga kirim object Game
                startActivity(editIntent);
                break;
            case "DELETE":
                databaseHelper.deleteGame(game.getId());
                loadGames("", "All Categories");
                break;
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.menu_logout) {
            logout();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void logout() {
        Intent intent = new Intent(MainActivity.this, LoginActivity.class);
        startActivity(intent);
        finish();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadGames("", "All Categories");
    }
}