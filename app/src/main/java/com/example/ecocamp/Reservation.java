package com.example.ecocamp;

public class Reservation {
    private String email;
    private String campName;
    private String date;
    private String phone;
    private String status; // pending / accepted / rejected
    private String imageUri; // Camp image
    private String adminComment; // Optional admin comment attached to the reservation

    public Reservation(String email, String campName, String date, String phone, String status, String imageUri, String adminComment) {
        this.email = email;
        this.campName = campName;
        this.date = date;
        this.phone = phone;
        this.status = status;
        this.imageUri = imageUri;
        this.adminComment = adminComment;
    }

    // Backwards-compatible constructor (no admin comment)
    public Reservation(String email, String campName, String date, String phone, String status, String imageUri) {
        this(email, campName, date, phone, status, imageUri, null);
    }
    
    // Backwards-compatible constructor defaulting status to pending
    public Reservation(String email, String campName, String date, String phone, String status) {
        this(email, campName, date, phone, status, null);
    }

    public Reservation(String email, String campName, String date, String phone) {
        this(email, campName, date, phone, "pending", null);
    }

    public String getEmail() {
        return email;
    }

    public String getCampName() {
        return campName;
    }

    public String getDate() {
        return date;
    }

    public String getPhone() {
        return phone;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
    
    public String getImageUri() {
        return imageUri;
    }

    public String getAdminComment() {
        return adminComment;
    }
}
