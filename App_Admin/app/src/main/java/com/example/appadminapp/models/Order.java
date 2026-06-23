package com.example.appadminapp.models;

/**
 * Order model extended to include DB primary id (id).
 * Note: orderId remains the order_code value stored in O_COL_ORDER_CODE.
 */
public class Order {
    private long id; // DB primary key (O_COL_ID)
    private int orderId; // order code (O_COL_ORDER_CODE)
    private String date;
    private String customerName;
    private String table;
    private String status;
    private int totalAmount; // Tổng tiền hóa đơn
    private String paidDate; // Ngày thanh toán

    public Order() {}

    public Order(int orderId, String date, String customerName, String table, String status, int totalAmount, String paidDate) {
        this.orderId = orderId;
        this.date = date;
        this.customerName = customerName;
        this.table = table;
        this.status = status;
        this.totalAmount = totalAmount;
        this.paidDate = paidDate;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public int getOrderId() { return orderId; }
    public void setOrderId(int orderId) { this.orderId = orderId; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public String getCustomerName() { return customerName; }
    public void setCustomerName(String customerName) { this.customerName = customerName; }

    public String getTable() { return table; }
    public void setTable(String table) { this.table = table; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public int getTotalAmount() { return totalAmount; }
    public void setTotalAmount(int totalAmount) { this.totalAmount = totalAmount; }

    public String getPaidDate() { return paidDate; }
    public void setPaidDate(String paidDate) { this.paidDate = paidDate; }
}