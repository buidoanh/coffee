package com.example.appadminapp.models;

import android.os.Parcel;
import android.os.Parcelable;

import java.io.Serializable;
import java.util.Objects;

/**
 * OrderItem model (updated)
 *
 * - Implements Parcelable for passing between Activities/Fragments.
 * - Implements Serializable for DB/intent fallback compatibility.
 * - Added constructors, convenience methods (increase/decrease qty), subtotal getter.
 * - Overridden equals/hashCode/toString for easier comparisons and logging.
 */
public class OrderItem implements Serializable, Parcelable {
    private long id;
    private long orderId;
    private long menuDishId;
    private String title;
    private long unitPrice;
    private int qty;
    private String imageUri;

    public OrderItem() { }

    /**
     * Convenience constructor for creating a new order item.
     */
    public OrderItem(long orderId, long menuDishId, String title, long unitPrice, int qty, String imageUri) {
        this.orderId = orderId;
        this.menuDishId = menuDishId;
        this.title = title;
        this.unitPrice = unitPrice;
        this.qty = Math.max(0, qty);
        this.imageUri = imageUri;
    }

    /**
     * Full constructor including primary key id.
     */
    public OrderItem(long id, long orderId, long menuDishId, String title, long unitPrice, int qty, String imageUri) {
        this.id = id;
        this.orderId = orderId;
        this.menuDishId = menuDishId;
        this.title = title;
        this.unitPrice = unitPrice;
        this.qty = Math.max(0, qty);
        this.imageUri = imageUri;
    }

    // Getters / setters
    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getOrderId() { return orderId; }
    public void setOrderId(long orderId) { this.orderId = orderId; }

    public long getMenuDishId() { return menuDishId; }
    public void setMenuDishId(long menuDishId) { this.menuDishId = menuDishId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public long getUnitPrice() { return unitPrice; }
    public void setUnitPrice(long unitPrice) { this.unitPrice = unitPrice; }

    public int getQty() { return qty; }
    public void setQty(int qty) { this.qty = Math.max(0, qty); }

    public String getImageUri() { return imageUri; }
    public void setImageUri(String imageUri) { this.imageUri = imageUri; }

    // Convenience
    public long getSubtotal() {
        return unitPrice * (long) qty;
    }

    public void increaseQty(int delta) {
        if (delta <= 0) return;
        this.qty = Math.max(0, this.qty + delta);
    }

    public void decreaseQty(int delta) {
        if (delta <= 0) return;
        this.qty = Math.max(0, this.qty - delta);
    }

    // equals/hashCode based on menuDishId + orderId (useful when checking duplicates within same order)
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        OrderItem orderItem = (OrderItem) o;
        return orderId == orderItem.orderId &&
                menuDishId == orderItem.menuDishId;
    }

    @Override
    public int hashCode() {
        return Objects.hash(orderId, menuDishId);
    }

    @Override
    public String toString() {
        return "OrderItem{" +
                "id=" + id +
                ", orderId=" + orderId +
                ", menuDishId=" + menuDishId +
                ", title='" + title + '\'' +
                ", unitPrice=" + unitPrice +
                ", qty=" + qty +
                ", imageUri='" + imageUri + '\'' +
                '}';
    }

    // === Parcelable implementation ===
    protected OrderItem(Parcel in) {
        id = in.readLong();
        orderId = in.readLong();
        menuDishId = in.readLong();
        title = in.readString();
        unitPrice = in.readLong();
        qty = in.readInt();
        imageUri = in.readString();
    }

    @Override
    public void writeToParcel(Parcel dest, int flags) {
        dest.writeLong(id);
        dest.writeLong(orderId);
        dest.writeLong(menuDishId);
        dest.writeString(title);
        dest.writeLong(unitPrice);
        dest.writeInt(qty);
        dest.writeString(imageUri);
    }

    @Override
    public int describeContents() {
        return 0;
    }

    public static final Parcelable.Creator<OrderItem> CREATOR = new Parcelable.Creator<OrderItem>() {
        @Override
        public OrderItem createFromParcel(Parcel in) {
            return new OrderItem(in);
        }

        @Override
        public OrderItem[] newArray(int size) {
            return new OrderItem[size];
        }
    };
}