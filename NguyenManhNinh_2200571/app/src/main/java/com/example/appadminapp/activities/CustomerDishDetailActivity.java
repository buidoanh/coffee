package com.example.appadminapp.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.appadminapp.R;
import com.example.appadminapp.models.MenuDish;

import java.util.Locale;

public class CustomerDishDetailActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_customer_dish_detail);

        // Nhận dữ liệu món ăn từ intent
        MenuDish dish = (MenuDish) getIntent().getSerializableExtra("dish");
        if (dish != null) {
            TextView tvName = findViewById(R.id.tvDishName);
            TextView tvPrice = findViewById(R.id.tvDishPrice);
            TextView tvDesc = findViewById(R.id.tvDishDescription);
            ImageView ivImage = findViewById(R.id.ivDishImage);
            tvName.setText(dish.getTitle());
            tvPrice.setText(String.format(Locale.getDefault(), "%,d VND", dish.getPrice()));
            tvDesc.setText(""); // Có thể bổ sung mô tả nếu có
            if (dish.getImageUri() != null && !dish.getImageUri().isEmpty()) {
                ivImage.setImageURI(android.net.Uri.parse(dish.getImageUri()));
            } else {
                ivImage.setImageResource(R.drawable.banner_placeholder);
            }
            // Xử lý tăng/giảm số lượng và thêm vào giỏ hàng
            Button btnDecrease = findViewById(R.id.btnDecrease);
            Button btnIncrease = findViewById(R.id.btnIncrease);
            TextView tvQuantity = findViewById(R.id.tvQuantity);
            Button btnAddToCart = findViewById(R.id.btnAddToCart);
            final int[] quantity = {1};
            tvQuantity.setText(String.valueOf(quantity[0]));
            btnDecrease.setOnClickListener(v -> {
                if (quantity[0] > 1) {
                    quantity[0]--;
                    tvQuantity.setText(String.valueOf(quantity[0]));
                }
            });
            btnIncrease.setOnClickListener(v -> {
                quantity[0]++;
                tvQuantity.setText(String.valueOf(quantity[0]));
            });
            btnAddToCart.setOnClickListener(v -> {
                // Lấy userId thực tế từ SharedPreferences
                android.content.SharedPreferences prefs = getSharedPreferences("user_prefs", MODE_PRIVATE);
                long userId = prefs.getLong("user_id", -1);
                if (userId == -1) {
                    Toast.makeText(this, "Phiên đăng nhập không hợp lệ. Vui lòng đăng nhập lại!", Toast.LENGTH_LONG).show();
                    startActivity(new Intent(this, LoginActivity.class));
                    finish();
                    return;
                }
                // Thêm vào giỏ hàng
                com.example.appadminapp.database.DatabaseHelper db = com.example.appadminapp.database.DatabaseHelper.getInstance(this);
                db.addToCart(userId, dish, quantity[0]);
                Toast.makeText(this, "Đã thêm vào giỏ hàng", Toast.LENGTH_SHORT).show();
                // Chuyển sang màn hình giỏ hàng
                Intent intent = new Intent(this, CustomerCartActivity.class);
                startActivity(intent);
                finish();
            });
        }
        // TODO: Xử lý chọn số lượng và thêm vào giỏ hàng
    }
}
