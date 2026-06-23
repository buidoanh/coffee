package com.example.appadminapp.models;

import java.io.Serializable;

/**
 * MenuItem (backwards compatible)
 * - imageRes: local drawable resource id (cũ)
 * - imageUri: uri string (mới, khi user pick ảnh từ Files/Google)
 */
public class MenuItem implements Serializable {
    private long id;
    private String title;
    private int imageRes = 0;     // optional local drawable ref
    private String imageUri = ""; // optional uri string

    public MenuItem() {}

    // constructor for drawable-based items
    public MenuItem(String title, int imageRes) {
        this.title = title;
        this.imageRes = imageRes;
    }

    // constructor for uri-based items
    public MenuItem(String title, String imageUri) {
        this.title = title;
        this.imageUri = imageUri;
    }

    public MenuItem(long id, String title, int imageRes, String imageUri) {
        this.id = id;
        this.title = title;
        this.imageRes = imageRes;
        this.imageUri = imageUri;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public int getImageRes() { return imageRes; }
    public void setImageRes(int imageRes) { this.imageRes = imageRes; }

    public String getImageUri() { return imageUri; }
    public void setImageUri(String imageUri) { this.imageUri = imageUri; }

    /**
     * Helper: true nếu có imageUri (ưu tiên), ngược lại dùng imageRes nếu >0
     */
    public boolean hasImageUri() {
        return imageUri != null && !imageUri.trim().isEmpty();
    }

    @Override
    public String toString() {
        return "MenuItem{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", imageRes=" + imageRes +
                ", imageUri='" + imageUri + '\'' +
                '}';
    }
}