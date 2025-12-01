package com.example.gamestorelyta.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import com.example.gamestorelyta.model.Game;
import com.example.gamestorelyta.model.Screenshot;
import com.example.gamestorelyta.model.User;
import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "GameStore.db";
    private static final int DATABASE_VERSION = 1;

    // Table Names
    private static final String TABLE_USERS = "users";
    private static final String TABLE_GAMES = "games";
    private static final String TABLE_SCREENSHOTS = "screenshots";

    // Common Column Names
    private static final String KEY_ID = "id";

    // Users Table Columns
    private static final String KEY_USERNAME = "username";
    private static final String KEY_PASSWORD = "password";

    // Games Table Columns
    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_TITLE = "title";
    private static final String KEY_DESCRIPTION = "description";
    private static final String KEY_CATEGORY = "category";
    private static final String KEY_THUMBNAIL = "thumbnail";
    private static final String KEY_CREATED_AT = "created_at";

    // Screenshots Table Columns
    private static final String KEY_GAME_ID = "game_id";
    private static final String KEY_IMAGE = "image";

    // Create Tables SQL
    private static final String CREATE_TABLE_USERS = "CREATE TABLE " + TABLE_USERS + "("
            + KEY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
            + KEY_USERNAME + " TEXT UNIQUE,"
            + KEY_PASSWORD + " TEXT" + ")";

    private static final String CREATE_TABLE_GAMES = "CREATE TABLE " + TABLE_GAMES + "("
            + KEY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
            + KEY_USER_ID + " INTEGER,"
            + KEY_TITLE + " TEXT,"
            + KEY_DESCRIPTION + " TEXT,"
            + KEY_CATEGORY + " TEXT,"
            + KEY_THUMBNAIL + " BLOB,"
            + KEY_CREATED_AT + " DATETIME DEFAULT CURRENT_TIMESTAMP" + ")";

    private static final String CREATE_TABLE_SCREENSHOTS = "CREATE TABLE " + TABLE_SCREENSHOTS + "("
            + KEY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
            + KEY_GAME_ID + " INTEGER,"
            + KEY_IMAGE + " BLOB" + ")";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE_USERS);
        db.execSQL(CREATE_TABLE_GAMES);
        db.execSQL(CREATE_TABLE_SCREENSHOTS);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_GAMES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_SCREENSHOTS);
        onCreate(db);
    }

    // User Methods
    public long addUser(User user) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(KEY_USERNAME, user.getUsername());
        values.put(KEY_PASSWORD, user.getPassword());
        return db.insert(TABLE_USERS, null, values);
    }

    public User getUser(String username, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS,
                new String[]{KEY_ID, KEY_USERNAME, KEY_PASSWORD},
                KEY_USERNAME + "=? AND " + KEY_PASSWORD + "=?",
                new String[]{username, password}, null, null, null);

        if (cursor != null && cursor.moveToFirst()) {
            User user = new User();
            user.setId(cursor.getInt(cursor.getColumnIndexOrThrow(KEY_ID)));
            user.setUsername(cursor.getString(cursor.getColumnIndexOrThrow(KEY_USERNAME)));
            user.setPassword(cursor.getString(cursor.getColumnIndexOrThrow(KEY_PASSWORD)));
            cursor.close();
            return user;
        }
        return null;
    }

    public boolean checkUsername(String username) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS,
                new String[]{KEY_ID},
                KEY_USERNAME + "=?",
                new String[]{username}, null, null, null);
        boolean exists = (cursor.getCount() > 0);
        cursor.close();
        return exists;
    }

    // Game Methods
    public long addGame(Game game) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(KEY_USER_ID, game.getUserId());
        values.put(KEY_TITLE, game.getTitle());
        values.put(KEY_DESCRIPTION, game.getDescription());
        values.put(KEY_CATEGORY, game.getCategory());
        values.put(KEY_THUMBNAIL, game.getThumbnail());
        return db.insert(TABLE_GAMES, null, values);
    }

    public List<Game> getAllGames(int userId) {
        List<Game> games = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_GAMES,
                null, KEY_USER_ID + "=?", new String[]{String.valueOf(userId)},
                null, null, KEY_CREATED_AT + " DESC");

        if (cursor.moveToFirst()) {
            do {
                Game game = new Game();
                game.setId(cursor.getInt(cursor.getColumnIndexOrThrow(KEY_ID)));
                game.setUserId(cursor.getInt(cursor.getColumnIndexOrThrow(KEY_USER_ID)));
                game.setTitle(cursor.getString(cursor.getColumnIndexOrThrow(KEY_TITLE)));
                game.setDescription(cursor.getString(cursor.getColumnIndexOrThrow(KEY_DESCRIPTION)));
                game.setCategory(cursor.getString(cursor.getColumnIndexOrThrow(KEY_CATEGORY)));
                game.setThumbnail(cursor.getBlob(cursor.getColumnIndexOrThrow(KEY_THUMBNAIL)));
                game.setCreatedAt(cursor.getString(cursor.getColumnIndexOrThrow(KEY_CREATED_AT)));
                games.add(game);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return games;
    }

    public Game getGame(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_GAMES,
                null, KEY_ID + "=?", new String[]{String.valueOf(id)},
                null, null, null);

        if (cursor != null && cursor.moveToFirst()) {
            Game game = new Game();
            game.setId(cursor.getInt(cursor.getColumnIndexOrThrow(KEY_ID)));
            game.setUserId(cursor.getInt(cursor.getColumnIndexOrThrow(KEY_USER_ID)));
            game.setTitle(cursor.getString(cursor.getColumnIndexOrThrow(KEY_TITLE)));
            game.setDescription(cursor.getString(cursor.getColumnIndexOrThrow(KEY_DESCRIPTION)));
            game.setCategory(cursor.getString(cursor.getColumnIndexOrThrow(KEY_CATEGORY)));
            game.setThumbnail(cursor.getBlob(cursor.getColumnIndexOrThrow(KEY_THUMBNAIL)));
            game.setCreatedAt(cursor.getString(cursor.getColumnIndexOrThrow(KEY_CREATED_AT)));
            cursor.close();
            return game;
        }
        return null;
    }

    public int updateGame(Game game) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(KEY_TITLE, game.getTitle());
        values.put(KEY_DESCRIPTION, game.getDescription());
        values.put(KEY_CATEGORY, game.getCategory());
        values.put(KEY_THUMBNAIL, game.getThumbnail());
        return db.update(TABLE_GAMES, values, KEY_ID + "=?", new String[]{String.valueOf(game.getId())});
    }

    public void deleteGame(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_SCREENSHOTS, KEY_GAME_ID + "=?", new String[]{String.valueOf(id)});
        db.delete(TABLE_GAMES, KEY_ID + "=?", new String[]{String.valueOf(id)});
    }

    public List<Game> searchGames(int userId, String query, String category) {
        List<Game> games = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String selection = KEY_USER_ID + "=?";
        List<String> selectionArgs = new ArrayList<>();
        selectionArgs.add(String.valueOf(userId));

        if (query != null && !query.isEmpty()) {
            selection += " AND " + KEY_TITLE + " LIKE ?";
            selectionArgs.add("%" + query + "%");
        }

        if (category != null && !category.equals("All Categories")) {
            selection += " AND " + KEY_CATEGORY + "=?";
            selectionArgs.add(category);
        }

        Cursor cursor = db.query(TABLE_GAMES, null, selection,
                selectionArgs.toArray(new String[0]), null, null, KEY_CREATED_AT + " DESC");

        if (cursor.moveToFirst()) {
            do {
                Game game = new Game();
                game.setId(cursor.getInt(cursor.getColumnIndexOrThrow(KEY_ID)));
                game.setUserId(cursor.getInt(cursor.getColumnIndexOrThrow(KEY_USER_ID)));
                game.setTitle(cursor.getString(cursor.getColumnIndexOrThrow(KEY_TITLE)));
                game.setDescription(cursor.getString(cursor.getColumnIndexOrThrow(KEY_DESCRIPTION)));
                game.setCategory(cursor.getString(cursor.getColumnIndexOrThrow(KEY_CATEGORY)));
                game.setThumbnail(cursor.getBlob(cursor.getColumnIndexOrThrow(KEY_THUMBNAIL)));
                game.setCreatedAt(cursor.getString(cursor.getColumnIndexOrThrow(KEY_CREATED_AT)));
                games.add(game);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return games;
    }

    // Screenshot Methods
    public long addScreenshot(Screenshot screenshot) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(KEY_GAME_ID, screenshot.getGameId());
        values.put(KEY_IMAGE, screenshot.getImage());
        return db.insert(TABLE_SCREENSHOTS, null, values);
    }

    public List<Screenshot> getScreenshotsByGameId(int gameId) {
        List<Screenshot> screenshots = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_SCREENSHOTS,
                null, KEY_GAME_ID + "=?", new String[]{String.valueOf(gameId)},
                null, null, null);

        if (cursor.moveToFirst()) {
            do {
                Screenshot screenshot = new Screenshot();
                screenshot.setId(cursor.getInt(cursor.getColumnIndexOrThrow(KEY_ID)));
                screenshot.setGameId(cursor.getInt(cursor.getColumnIndexOrThrow(KEY_GAME_ID)));
                screenshot.setImage(cursor.getBlob(cursor.getColumnIndexOrThrow(KEY_IMAGE)));
                screenshots.add(screenshot);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return screenshots;
    }

    public void deleteScreenshotsByGameId(int gameId) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_SCREENSHOTS, KEY_GAME_ID + "=?", new String[]{String.valueOf(gameId)});
    }
}