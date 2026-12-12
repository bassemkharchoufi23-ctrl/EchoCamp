package com.example.ecocamp;

public class CampingSite {
    private int id;
    private String name;
    private double price;
    private String videoUri;
    private String imageUri;
    private double latitude;
    private double longitude;
    private String description;

    // Constructor pour la base de données
    public CampingSite(int id, String name, double price, String imageUri, String videoUri, double latitude, double longitude, String description) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.imageUri = imageUri;
        this.videoUri = videoUri;
        this.latitude = latitude;
        this.longitude = longitude;
        this.description = description;
    }

    // Constructor ancien (pour compatibilité temporaire ou simplifiée)
    public CampingSite(int id, String name, double price, String imageUri) {
        this(id, name, price, imageUri, null, 0.0, 0.0, "");
    }

    // Constructor complet sans ID
    public CampingSite(String name, double price, String imageUri, String videoUri,
                       double latitude, double longitude, String description) {
        this.id = 0;
        this.name = name;
        this.price = price;
        this.imageUri = imageUri;
        this.videoUri = videoUri;
        this.latitude = latitude;
        this.longitude = longitude;
        this.description = description;
    }

    // Getters
    public int getId() { return id; }
    public String getName() { return name; }
    public double getPrice() { return price; }
    public String getImageUri() { return imageUri; }
    public String getVideoUri() { return videoUri; }
    public double getLatitude() { return latitude; }
    public double getLongitude() { return longitude; }
    public String getDescription() { return description; }

    // Setters
    public void setId(int id) { this.id = id; }
    public void setName(String name) { this.name = name; }
    public void setPrice(double price) { this.price = price; }
    public void setImageUri(String imageUri) { this.imageUri = imageUri; }
    public void setVideoUri(String videoUri) { this.videoUri = videoUri; }
    public void setLatitude(double latitude) { this.latitude = latitude; }
    public void setLongitude(double longitude) { this.longitude = longitude; }
    public void setDescription(String description) { this.description = description; }
}