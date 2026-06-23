package com.example.appadminapp.models;

public class Category {
    private final String title;
    private final int iconRes;

    public Category(String title, int iconRes) {
        this.title = title;
        this.iconRes = iconRes;
    }

    public String getTitle() { return title; }
    public int getIconRes() { return iconRes; }
}