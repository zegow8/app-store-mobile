package com.example.gamestorelyta.model;

public class Screenshot {
    private int id;
    private int gameId;
    private byte[] image;

    public Screenshot() {}

    public Screenshot(int gameId, byte[] image) {
        this.gameId = gameId;
        this.image = image;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getGameId() { return gameId; }
    public void setGameId(int gameId) { this.gameId = gameId; }

    public byte[] getImage() { return image; }
    public void setImage(byte[] image) { this.image = image; }
}