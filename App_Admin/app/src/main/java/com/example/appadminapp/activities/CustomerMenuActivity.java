package com.example.appadminapp.activities;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.appadminapp.R;
import com.example.appadminapp.adapters.MenuCategoryAdapter;
import com.example.appadminapp.adapters.MenuItemAdapter;
import com.example.appadminapp.database.DatabaseHelper;
import com.example.appadminapp.models.MenuCategory;
import com.example.appadminapp.models.MenuDish;
import java.util.List;

public class CustomerMenuActivity extends AppCompatActivity {
    private RecyclerView rvCategories, rvDishes;
    private MenuCategoryAdapter categoryAdapter;
    private MenuItemAdapter dishAdapter;
    private DatabaseHelper db;
    private long selectedCategoryId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_customer_menu);
        Log.d("DEBUG", "CustomerMenuActivity onCreate: ĐÃ MỞ MÀN HÌNH THỰC ĐƠN KHÁCH HÀNG");
        Toast.makeText(this, "Đã mở CustomerMenuActivity", Toast.LENGTH_SHORT).show();
        Log.d("DEBUG", "Running Activity: " + this.getClass().getSimpleName());
        Log.d("DEBUG", "Layout loaded: activity_customer_menu");

        // Lấy userId từ SharedPreferences
        android.content.SharedPreferences prefs = getSharedPreferences("user_prefs", MODE_PRIVATE);
        String username = prefs.getString("username", null);
        long userId = prefs.getLong("user_id", -1);
        if (username == null || username.isEmpty() || userId == -1) {
            Toast.makeText(this, "Phiên đăng nhập không hợp lệ. Vui lòng đăng nhập lại!", Toast.LENGTH_LONG).show();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }

        db = DatabaseHelper.getInstance(this);
        rvCategories = findViewById(R.id.rvMenuCategories);
        rvDishes = findViewById(R.id.rvMenuDishes);

        // Setup category RecyclerView
        categoryAdapter = new MenuCategoryAdapter(this);
        rvCategories.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        rvCategories.setAdapter(categoryAdapter);
        List<MenuCategory> categories = db.getAllCategories();
        // Thêm mục "Tất cả" vào đầu danh sách
        MenuCategory allCategory = new MenuCategory();
        allCategory.setId(-1);
        allCategory.setTitle("Tất cả");
        categories.add(0, allCategory);
        categoryAdapter.setCategories(categories);

        // Setup dish RecyclerView
        dishAdapter = new MenuItemAdapter(this, true);
        rvDishes.setLayoutManager(new LinearLayoutManager(this));
        rvDishes.setAdapter(dishAdapter);

        // Load tất cả món khi vào menu lần đầu
        loadAllDishes();

        // Handle category click
        categoryAdapter.setOnCategoryClickListener((cat, pos) -> {
            selectedCategoryId = cat.getId();
            if (selectedCategoryId == -1) {
                loadAllDishes();
            } else {
                loadDishes(selectedCategoryId);
            }
        });

        // Handle dish click: tách riêng click vào item và click vào icon giỏ hàng
        dishAdapter.setOnItemClickListener(new MenuItemAdapter.OnItemClickListener() {
            @Override
            public void onItemClick(MenuDish dish, int pos, boolean isCartIcon) {
                if (isCartIcon) {
                    db.addToCart(userId, dish, 1);
                    Toast.makeText(CustomerMenuActivity.this, "Đã thêm vào giỏ hàng", Toast.LENGTH_SHORT).show();
                    // Truyền món vừa chọn sang CustomerCartActivity
                    Intent intent = new Intent(CustomerMenuActivity.this, CustomerCartActivity.class);
                    intent.putExtra("selected_dish", dish);
                    startActivity(intent);
                } else {
                    // Mở chi tiết món
                    Intent intent = new Intent(CustomerMenuActivity.this, CustomerDishDetailActivity.class);
                    intent.putExtra("dish", dish);
                    startActivity(intent);
                }
            }
        });
    }

    private void loadDishes(long categoryId) {
        List<MenuDish> dishes = db.getMenuDishesByCategory(categoryId);
        dishAdapter.setItems(dishes);
    }

    private void loadAllDishes() {
        List<MenuDish> allDishes = db.getAllMenuDishes();
        // Hiển thị số lượng món lấy được để debug
        Toast.makeText(this, "Số lượng món lấy được: " + (allDishes == null ? 0 : allDishes.size()), Toast.LENGTH_LONG).show();
        dishAdapter.setItems(allDishes);
    }
}
