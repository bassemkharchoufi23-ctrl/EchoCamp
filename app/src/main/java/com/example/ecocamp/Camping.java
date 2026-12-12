package com.example.ecocamp;


// في Camping.java - تأكد من أن constructor بهذا الترتيب
public class Camping {
    private int id;
    private String name;
    private double price;
    private String imageUri;

    // Constructor بالترتيب الصحيح
    public Camping(int id, String name, double price, String imageUri) {
        this.id = id;
        this.name = name;
        this.price = price;
        this.imageUri = imageUri;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public String getImageUri() { return imageUri; }
    public void setImageUri(String imageUri) { this.imageUri = imageUri; }
}