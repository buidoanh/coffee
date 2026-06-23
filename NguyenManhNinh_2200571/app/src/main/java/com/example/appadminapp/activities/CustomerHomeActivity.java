package com.example.appadminapp.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.view.GravityCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.appcompat.widget.SearchView;
import com.example.appadminapp.R;
import com.example.appadminapp.adapters.MenuItemAdapter;
import com.example.appadminapp.database.DatabaseHelper;
import com.example.appadminapp.models.MenuDish;
import com.google.android.material.navigation.NavigationView;
import java.util.ArrayList;
import java.util.List;

public class CustomerHomeActivity extends AppCompatActivity {
    private MenuItemAdapter featuredAdapter;
    private List<MenuDish> allDishes = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_customer_home);

        DrawerLayout drawerLayout = findViewById(R.id.drawer_layout);
        NavigationView navigationView = findViewById(R.id.navigation_view);
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        // Add cart icon to toolbar
        toolbar.setNavigationIcon(android.R.drawable.ic_menu_sort_by_size);
        toolbar.setNavigationOnClickListener(v -> drawerLayout.openDrawer(GravityCompat.START));

        // Handle navigation item clicks
        navigationView.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                drawerLayout.closeDrawers();
            } else if (id == R.id.nav_menu) {
                startActivity(new Intent(this, CustomerMenuActivity.class));
            } else if (id == R.id.nav_cart) {
                startActivity(new Intent(this, CustomerCartActivity.class));
            } else if (id == R.id.nav_payment) {
                startActivity(new Intent(this, CustomerPaymentActivity.class));
            } else if (id == R.id.nav_order_history) {
                startActivity(new Intent(this, CustomerOrderHistoryActivity.class));
            } else if (id == R.id.nav_logout) {
                // Xử lý đăng xuất cho user khách hàng
                android.content.SharedPreferences prefs = getSharedPreferences("user_prefs", MODE_PRIVATE);
                prefs.edit().clear().apply();
                Toast.makeText(this, "Đăng xuất", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(this, LoginActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            }
            drawerLayout.closeDrawers();
            return true;
        });

        // Banner
        ImageView imgBanner = findViewById(R.id.imgBanner);
        imgBanner.setImageResource(R.drawable.bannerr);

        // Sản phẩm nổi bật
        RecyclerView rvFeatured = findViewById(R.id.rvFeaturedDishes);
        rvFeatured.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false));
        featuredAdapter = new MenuItemAdapter(this, true);
        rvFeatured.setAdapter(featuredAdapter);

        // Lấy dữ liệu menu
        DatabaseHelper db = DatabaseHelper.getInstance(this);
        allDishes = db.getAllMenuDishes();
        featuredAdapter.setItems(allDishes);
        Toast.makeText(this, "Số lượng món: " + allDishes.size(), Toast.LENGTH_LONG).show();
        // Đảm bảo SearchView luôn để trống khi vào màn hình
        SearchView searchView = findViewById(R.id.searchView);
        searchView.setQuery("", false);
        searchView.clearFocus();

        // Tìm kiếm
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                filterDishes(query);
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                filterDishes(newText);
                return true;
            }
        });
    }

    private void filterDishes(String query) {
        if (allDishes == null) return;
        List<MenuDish> filtered = new ArrayList<>();
        for (MenuDish d : allDishes) {
            if (d.getTitle() != null && d.getTitle().toLowerCase().contains(query.toLowerCase())) {
                filtered.add(d);
            }
        }
        featuredAdapter.setItems(filtered);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_cart_icon, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_cart) {
            startActivity(new Intent(this, CartActivity.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
