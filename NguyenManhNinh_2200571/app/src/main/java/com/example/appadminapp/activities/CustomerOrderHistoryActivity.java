package com.example.appadminapp.activities;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.appadminapp.R;
import com.example.appadminapp.adapters.OrderHistoryAdapter;
import com.example.appadminapp.database.DatabaseHelper;
import com.example.appadminapp.models.Order;
import java.util.List;

public class CustomerOrderHistoryActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_customer_order_history);

        RecyclerView rvOrderHistory = findViewById(R.id.rvOrderHistory);
        rvOrderHistory.setLayoutManager(new LinearLayoutManager(this));
        DatabaseHelper db = DatabaseHelper.getInstance(this);
        // Lấy userId từ SharedPreferences
        android.content.SharedPreferences prefs = getSharedPreferences("user_prefs", MODE_PRIVATE);
        long userId = prefs.getLong("user_id", -1);
        List<Order> orders;
        if (userId != -1) {
            orders = db.getOrdersByUserId(userId);
        } else {
            orders = new java.util.ArrayList<>();
        }
        OrderHistoryAdapter adapter = new OrderHistoryAdapter(this, orders);
        rvOrderHistory.setAdapter(adapter);
        // TODO: Xử lý click vào đơn hàng để xem chi tiết nếu cần
    }
}
