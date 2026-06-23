package com.example.appadminapp.models;

import java.io.Serializable;
import java.util.Objects;

/**
 * Model representing a product/menu item shown in the grid (MenuItemsActivity / MenuProductAdapter).
 * - image: can be a drawable resource name, drawable resource id string, or a URI/URL.
 * - price is stored as long (cents or whole currency units depending on your conventions).
 */
public class MenuProduct implements Serializable {
    private long id;
    private long categoryId;
    private String name;
    private long price;
    private String image;
    private boolean available;

    public MenuProduct() { }

    public MenuProduct(long id, long categoryId, String name, long price, String image, boolean available) {
        this.id = id;
        this.categoryId = categoryId;
        this.name = name;
        this.price = price;
        this.image = image;
        this.available = available;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getCategoryId() { return categoryId; }
    public void setCategoryId(long categoryId) { this.categoryId = categoryId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public long getPrice() { return price; }
    public void setPrice(long price) { this.price = price; }

    public String getImage() { return image; }
    public void setImage(String image) { this.image = image; }

    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }

    @Override
    public String toString() {
        return "MenuProduct{" +
                "id=" + id +
                ", categoryId=" + categoryId +
                ", name='" + name + '\'' +
                ", price=" + price +
                ", image='" + image + '\'' +
                ", available=" + available +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        MenuProduct that = (MenuProduct) o;
        return id == that.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}