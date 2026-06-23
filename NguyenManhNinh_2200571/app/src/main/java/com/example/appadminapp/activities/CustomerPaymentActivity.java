package com.example.appadminapp.activities;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import com.example.appadminapp.R;
import android.widget.Button;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;
import com.example.appadminapp.database.DatabaseHelper;
import android.widget.ImageView;

public class CustomerPaymentActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_customer_payment);
        Button btnConfirm = findViewById(R.id.btnConfirmPayment);
        RadioGroup rgPayment = findViewById(R.id.rgPaymentMethod);
        ImageView ivDishThumb = findViewById(R.id.ivDishThumb);
        TextView tvDishName = findViewById(R.id.tvDishName);
        TextView tvDishQty = findViewById(R.id.tvDishQty);
        TextView tvTotalAmount = findViewById(R.id.tvTotalAmount);
        TextView tvOrderCode = findViewById(R.id.tvOrderCode);
        // Lấy orderId từ Intent
        long orderId = getIntent().getLongExtra("order_id", -1);
        if (orderId == -1) {
            Toast.makeText(this, "Không tìm thấy đơn hàng để thanh toán!", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        DatabaseHelper db = DatabaseHelper.getInstance(this);
        long total = 0;
        java.util.List<com.example.appadminapp.models.OrderItem> items = db.getOrderItemsByOrderId(orderId);
        if (items != null && !items.isEmpty()) {
            com.example.appadminapp.models.OrderItem firstItem = items.get(0);
            // Hiển thị ảnh món nếu có (nếu OrderItem có trường imageUri)
            if (firstItem.getImageUri() != null && !firstItem.getImageUri().isEmpty()) {
                try {
                    ivDishThumb.setImageURI(android.net.Uri.parse(firstItem.getImageUri()));
                } catch (Exception e) {
                    ivDishThumb.setImageResource(R.drawable.ic_launcher_foreground);
                }
            } else {
                ivDishThumb.setImageResource(R.drawable.ic_launcher_foreground);
            }
            tvDishName.setText(firstItem.getTitle());
            tvDishQty.setText("Số lượng: " + firstItem.getQty());
        }
        for (com.example.appadminapp.models.OrderItem item : items) {
            total += item.getUnitPrice() * item.getQty();
        }
        tvTotalAmount.setText(String.format("Tổng tiền: %,d VND", total));
        // Hiển thị mã đơn trên giao diện
        tvOrderCode.setText("Mã đơn: " + orderId);
        btnConfirm.setOnClickListener(v -> {
            // Cập nhật trạng thái đơn hàng thành PAID và cập nhật thời gian thực
            String now = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.getDefault()).format(new java.util.Date());
            int rows = db.updateOrderStatusAndTime(orderId, "PAID", now);
            if (rows > 0) {
                Toast.makeText(this, "Thanh toán thành công!", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(this, CustomerOrderHistoryActivity.class));
                finish();
            } else {
                Toast.makeText(this, "Không thể cập nhật trạng thái đơn hàng!", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
