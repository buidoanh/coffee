package com.example.appadminapp.models;

import java.io.Serializable;

/**
 * MenuDish: model cho từng món trong 1 loại.
 * Trường:
 * - id: khóa chính
 * - title: tên món
 * - price: giá lưu dưới dạng long (ví dụ 35000)
 * - imageUri: Uri ảnh (lưu string từ ACTION_OPEN_DOCUMENT)
 * - categoryId: id của loại (menu_items.id)
 * - available: true = còn món, false = hết món
 */
public class MenuDish implements Serializable {
    private long id;
    private String title;
    private long price;
    private String imageUri;
    private long categoryId;
    private boolean available;

    public MenuDish() {
    }

    public MenuDish(String title, long price, String imageUri, long categoryId, boolean available) {
        this.title = title;
        this.price = price;
        this.imageUri = imageUri;
        this.categoryId = categoryId;
        this.available = available;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public long getPrice() {
        return price;
    }

    public void setPrice(long price) {
        this.price = price;
    }

    public String getImageUri() {
        return imageUri;
    }

    public void setImageUri(String imageUri) {
        this.imageUri = imageUri;
    }

    public long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(long categoryId) {
        this.categoryId = categoryId;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    @Override
    public String toString() {
        return "MenuDish{" +
                "id=" + id +
                ", title='" + title + '\'' +
                ", price=" + price +
                ", imageUri='" + imageUri + '\'' +
                ", categoryId=" + categoryId +
                ", available=" + available +
                '}';
    }
}