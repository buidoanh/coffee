package com.example.appadminapp.models;

import java.io.Serializable;

/**
 * MenuCategory: model lưu thông tin "loại thực đơn" (title + imageUri)
 */
public class MenuCategory implements Serializable {
    private long id;
    private String title;
    private String imageUri;

    public MenuCategory() {}

    public MenuCategory(String title, String imageUri) {
        this.title = title;
        this.imageUri = imageUri;
    }

    public MenuCategory(long id, String title, String imageUri) {
        this.id = id;
        this.title = title;
        this.imageUri = imageUri;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getImageUri() { return imageUri; }
    public void setImageUri(String imageUri) { this.imageUri = imageUri; }

    @Override
    public String toString() {
        return "MenuCategory{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", imageUri='" + imageUri + '\'' +
                '}';
    }
}