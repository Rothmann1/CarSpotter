package com.katza.carspotter.models;

import android.graphics.Bitmap;

import com.google.firebase.firestore.Exclude;

public class CarScan {
    private String make;
    private String model;
    private String generation;
    private String color;
    private double confidence;
    private long timestamp;
    private String photoBase64;
    private transient Bitmap photo;

    public CarScan() {
    }

    public CarScan(String make, String model, String generation, String color, double confidence) {
        this.make = make;
        this.model = model;
        this.generation = generation;
        this.color = color;
        this.confidence = confidence;
        this.timestamp = System.currentTimeMillis();
    }

    public String getMake() { return make; }
    public String getModel() { return model; }
    public String getGeneration() { return generation; }
    public String getColor() { return color; }
    public double getConfidence() { return confidence; }
    public long getTimestamp() { return timestamp; }
    public String getPhotoBase64() { return photoBase64; }

    public void setPhotoBase64(String photoBase64) {
        this.photoBase64 = photoBase64;
    }

    @Exclude
    public Bitmap getPhoto() { return photo; }

    @Exclude
    public void setPhoto(Bitmap photo) { this.photo = photo; }
}