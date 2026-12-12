package com.example.ecocamp;

public class AlbumItem {
    private int id;
    private String name;
    private String imageUri;

    public AlbumItem(int id, String name, String imageUri) {
        this.id = id;
        this.name = name;
        this.imageUri = imageUri;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getImageUri() { return imageUri; }
}
