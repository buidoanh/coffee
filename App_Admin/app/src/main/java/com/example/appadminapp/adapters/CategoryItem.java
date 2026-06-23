package com.example.appadminapp.adapters;

public class CategoryItem {
    private String title;
    private int iconRes;

    public CategoryItem(String title, int iconRes) {
        this.title = title;
        this.iconRes = iconRes;
    }

    public String getTitle() { return title; }
    public int getIconRes() { return iconRes; }
    public void setTitle(String title) { this.title = title; }
    public void setIconRes(int iconRes) { this.iconRes = iconRes; }
}