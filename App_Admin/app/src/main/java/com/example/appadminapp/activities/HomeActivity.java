package com.example.appadminapp.activities;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.util.TypedValue;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewTreeObserver;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.core.view.GravityCompat;
import androidx.core.widget.ImageViewCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.appadminapp.R;
import com.example.appadminapp.adapters.MenuCategoryAdapter;
import com.example.appadminapp.database.DatabaseHelper;
import com.example.appadminapp.models.MenuCategory;
import com.example.appadminapp.models.Order;
import com.google.android.material.navigation.NavigationView;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.List;

/**
 * HomeActivity - updated with small runtime safeguards:
 * - setMinimumHeight on critical sections to avoid collapse
 * - OnGlobalLayoutListener to log measured sizes and force relayout when needed
 * - otherwise keeps previous reload/startActivityForResult behavior
 */
public class HomeActivity extends AppCompatActivity {

    private static final String TAG = "HomeActivity";

    // request codes
    private static final int REQ_MENU_LIST = 5001;
    private static final int REQ_MENU_ITEMS = 5002;

    private LinearLayout layoutOrders;
    private DatabaseHelper db;

    // Drawer/navigation
    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private ImageButton btnMenu;

    // Categories list
    private RecyclerView rvCategories;
    private MenuCategoryAdapter categoriesAdapter;

    // layout listeners
    private ViewTreeObserver.OnGlobalLayoutListener rvGlobalListener;
    private ViewTreeObserver.OnGlobalLayoutListener ordersGlobalListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        db = DatabaseHelper.getInstance(this);

        setupStatusBar();
        setupToolbarAndDrawer();
        setupCategories();
        setupBanner();
        setupEmbeddedCategories();
        setupOrders();

        View tvViewAll = findViewById(R.id.tv_menu_view_all);
        if (tvViewAll != null) {
            // open MenuListActivity for result so Home can refresh when categories change
            tvViewAll.setOnClickListener(v -> startActivityForResult(new Intent(HomeActivity.this, MenuListActivity.class), REQ_MENU_LIST));
        }
    }

    @Override
    protected void onStart() {
        super.onStart();
        reloadCategories();
        populateOrders();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // keep content updated
        reloadCategories();
        populateOrders();
    }

    @Override
    protected void onPause() {
        super.onPause();
        // remove global listeners to avoid leaks
        try {
            if (rvCategories != null && rvGlobalListener != null && rvCategories.getViewTreeObserver().isAlive()) {
                rvCategories.getViewTreeObserver().removeOnGlobalLayoutListener(rvGlobalListener);
            }
        } catch (Exception ignored) {}
        try {
            if (layoutOrders != null && ordersGlobalListener != null && layoutOrders.getViewTreeObserver().isAlive()) {
                layoutOrders.getViewTreeObserver().removeOnGlobalLayoutListener(ordersGlobalListener);
            }
        } catch (Exception ignored) {}
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        // If a child activity reported RESULT_OK, reload categories/orders to keep Home fixed and up-to-date.
        if (resultCode == RESULT_OK) {
            if (requestCode == REQ_MENU_LIST || requestCode == REQ_MENU_ITEMS) {
                Log.i(TAG, "onActivityResult: child returned RESULT_OK (requestCode=" + requestCode + "), reloading Home data");
                reloadCategories();
                populateOrders();
            }
        }
    }

    private void setupStatusBar() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            try { getWindow().setStatusBarColor(Color.parseColor("#5C2BD6")); }
            catch (Exception e) { Log.w(TAG, "setStatusBarColor failed", e); }
        }
    }

    private void setupToolbarAndDrawer() {
        Toolbar toolbar = findViewById(R.id.toolbar_home);
        if (toolbar != null) {
            setSupportActionBar(toolbar);
            if (getSupportActionBar() != null) getSupportActionBar().setDisplayShowTitleEnabled(false);
        }

        drawerLayout = findViewById(R.id.drawer_layout);
        navigationView = findViewById(R.id.nav_view);
        btnMenu = findViewById(R.id.btn_menu_home);
        if (btnMenu != null) {
            btnMenu.setOnClickListener(v -> {
                if (drawerLayout != null) drawerLayout.openDrawer(GravityCompat.START);
                else Toast.makeText(HomeActivity.this, "Menu clicked", Toast.LENGTH_SHORT).show();
            });
        }

        if (navigationView != null) {
            try {
                View header = navigationView.getHeaderView(0);
                if (header != null) {
                    TextView tvAdminHello = header.findViewById(R.id.tv_admin_hello);
                    TextView tvAdminName = header.findViewById(R.id.tv_admin_name);
                    Object userObj = tryGetUserObjectFromDb();
                    if (userObj != null) {
                        String username = tryGetStringProperty(userObj, new String[]{"getUsername", "getName", "getFullName", "getUserName"});
                        String role = tryGetStringProperty(userObj, new String[]{"getRole", "getPosition", "getType"});
                        String phone = tryGetStringProperty(userObj, new String[]{"getPhone", "getPhoneNumber", "getMobile"});
                        String email = tryGetStringProperty(userObj, new String[]{"getEmail", "getMail"});
                        if (username == null || username.isEmpty()) username = "Admin";
                        if (tvAdminHello != null) tvAdminHello.setText("Xin chào " + username);
                        String second = (role != null ? role : "");
                        if (phone != null && !phone.isEmpty()) second += (second.isEmpty() ? "" : " - ") + phone;
                        if (email != null && !email.isEmpty()) second += (second.isEmpty() ? "" : " - ") + email;
                        if (tvAdminName != null && !second.isEmpty()) tvAdminName.setText(second);
                    }
                }
            } catch (Exception e) { Log.w(TAG, "populate header failed", e); }

            navigationView.setNavigationItemSelectedListener(item -> {
                handleNavItem(item);
                if (drawerLayout != null) drawerLayout.closeDrawers();
                return true;
            });
        }
    }

    private Object tryGetUserObjectFromDb() {
        if (db == null) return null;
        String[] methodNames = new String[]{"getCurrentUser", "getCurrentAccount", "getAdmin", "getUser",
                "getUserById", "getAllUsers", "getAllStaff", "getStaff"};
        for (String name : methodNames) {
            try {
                Method m = db.getClass().getMethod(name);
                Object res = m.invoke(db);
                if (res == null) continue;
                if (res instanceof List) {
                    List<?> list = (List<?>) res;
                    if (!list.isEmpty()) return list.get(0);
                } else return res;
            } catch (NoSuchMethodException ignored) {
            } catch (IllegalAccessException | InvocationTargetException e) {
                Log.w(TAG, "invoke " + name + " failed: " + e.getMessage());
            } catch (Exception e) {
                Log.w(TAG, "unexpected when invoking " + name, e);
            }
        }
        try {
            Method m = db.getClass().getMethod("getUserById", int.class);
            Object res = m.invoke(db, 1);
            if (res != null) return res;
        } catch (Exception ignored) {}
        return null;
    }

    private String tryGetStringProperty(Object obj, String[] getterNames) {
        if (obj == null) return null;
        for (String g : getterNames) {
            try {
                Method mg = obj.getClass().getMethod(g);
                Object val = mg.invoke(obj);
                if (val != null) return String.valueOf(val);
            } catch (NoSuchMethodException ignored) {
            } catch (IllegalAccessException | InvocationTargetException e) {
                Log.w(TAG, "invoke user getter " + g + " failed", e);
            } catch (Exception ignored) {}
        }
        try {
            String[] fields = new String[]{"username", "name", "fullName", "role", "phone", "email"};
            for (String f : fields) {
                try {
                    java.lang.reflect.Field field = obj.getClass().getField(f);
                    Object val = field.get(obj);
                    if (val != null) return String.valueOf(val);
                } catch (NoSuchFieldException ignored) {}
            }
        } catch (Exception ignored) {}
        return null;
    }

    private void setupCategories() {
        applyCategory(R.id.item_stat, R.id.img_stat, R.id.tv_stat, R.drawable.ic_stats, "Thống kê\nDoanh thu");
        applyCategory(R.id.item_tables, R.id.img_tables, R.id.tv_tables, R.drawable.ic_tables, "Xem danh\nsách bàn");
        applyCategory(R.id.item_add, R.id.img_add, R.id.tv_add, R.drawable.ic_add_menu, "Thêm\nThực đơn");
        applyCategory(R.id.item_staff, R.id.img_staff, R.id.tv_staff, R.drawable.ic_staff, "Thông tin\nnhân viên");
    }

    private void setupBanner() {
        ImageView imgBanner = findViewById(R.id.img_featured_main);
        if (imgBanner != null) {
            imgBanner.setImageDrawable(ContextCompat.getDrawable(this, R.drawable.banner_coffee));
            ImageViewCompat.setImageTintList(imgBanner, null);
            imgBanner.setAdjustViewBounds(true);
            imgBanner.setScaleType(ImageView.ScaleType.CENTER_CROP);
        }
    }

    private void setupEmbeddedCategories() {
        rvCategories = findViewById(R.id.rv_categories);
        if (rvCategories == null) {
            Log.i(TAG, "rv_categories not found; skipping embedded categories");
            return;
        }

        // safe config
        rvCategories.setNestedScrollingEnabled(false);
        rvCategories.setHasFixedSize(false);
        rvCategories.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false));
        categoriesAdapter = new MenuCategoryAdapter(this);
        // Nếu là admin mới set listener mở MenuItemsActivity, còn khách hàng thì không làm gì (filter đã xử lý ở CustomerMenuActivity)
        if (isAdminUser()) {
            categoriesAdapter.setOnCategoryClickListener((c, pos) -> {
                if (c == null) return;
                Intent i = new Intent(HomeActivity.this, MenuItemsActivity.class);
                i.putExtra(MenuItemsActivity.EXTRA_CATEGORY_ID, c.getId());
                i.putExtra(MenuItemsActivity.EXTRA_CATEGORY_TITLE, c.getTitle());
                // open for result so Home can update when items change
                startActivityForResult(i, REQ_MENU_ITEMS);
            });
        }
        rvCategories.setAdapter(categoriesAdapter);

        // enforce a reasonable minimum height in pixels (so it doesn't collapse to 0)
        final int minDp = 140;
        final int minPx = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, minDp, getResources().getDisplayMetrics());
        rvCategories.setMinimumHeight(minPx);

        // add a global layout listener to log and recover if the height becomes unexpectedly small
        rvGlobalListener = new ViewTreeObserver.OnGlobalLayoutListener() {
            @Override
            public void onGlobalLayout() {
                try {
                    int h = rvCategories.getHeight();
                    Log.d(TAG, "rvCategories global layout: height=" + h + " vis=" + rvCategories.getVisibility());
                    if (h < minPx) {
                        Log.w(TAG, "rvCategories measured too small (" + h + "), enforcing minPx=" + minPx);
                        rvCategories.setMinimumHeight(minPx);
                        rvCategories.requestLayout();
                        rvCategories.invalidate();
                    }
                } catch (Exception e) {
                    Log.w(TAG, "rvCategories global layout listener error", e);
                }
            }
        };
        rvCategories.getViewTreeObserver().addOnGlobalLayoutListener(rvGlobalListener);

        reloadCategories();
    }

    private void reloadCategories() {
        if (rvCategories == null || categoriesAdapter == null) {
            Log.w(TAG, "reloadCategories: rvCategories or categoriesAdapter is null");
            // Đảm bảo rvCategories vẫn hiện nếu có thể
            if (rvCategories != null) rvCategories.setVisibility(View.VISIBLE);
            return;
        }
        new Thread(() -> {
            List<MenuCategory> cats = Collections.emptyList();
            try {
                cats = db.getAllCategories();
                Log.i(TAG, "reloadCategories: loaded " + (cats == null ? 0 : cats.size()) + " categories");
            } catch (Exception e) {
                Log.w(TAG, "reloadCategories: db.getAllCategories failed", e);
            }
            final List<MenuCategory> finalCats = cats != null ? cats : Collections.emptyList();
            runOnUiThread(() -> {
                try {
                    categoriesAdapter.setCategories(finalCats);
                } catch (Exception e) {
                    Log.w(TAG, "reloadCategories: UI update failed", e);
                } finally {
                    // Luôn đảm bảo rvCategories hiển thị
                    if (rvCategories != null) {
                        rvCategories.setVisibility(View.VISIBLE);
                        rvCategories.requestLayout();
                        rvCategories.invalidate();
                    }
                }
            });
        }).start();
    }

    private void setupOrders() {
        layoutOrders = findViewById(R.id.layout_orders_list);
        if (layoutOrders == null) {
            Log.w(TAG, "setupOrders: layoutOrders not found");
            return;
        }

        // enforce a minimum height for orders section so it doesn't disappear unexpectedly
        final int minDpOrders = 80;
        final int minPxOrders = (int) TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_DIP, minDpOrders, getResources().getDisplayMetrics());
        layoutOrders.setMinimumHeight(minPxOrders);

        // listener for orders container height
        ordersGlobalListener = new ViewTreeObserver.OnGlobalLayoutListener() {
            @Override
            public void onGlobalLayout() {
                try {
                    int h = layoutOrders.getHeight();
                    Log.d(TAG, "layoutOrders global layout: height=" + h + " vis=" + layoutOrders.getVisibility());
                    if (h < minPxOrders) {
                        Log.w(TAG, "layoutOrders measured too small (" + h + "), enforcing minPx=" + minPxOrders);
                        layoutOrders.setMinimumHeight(minPxOrders);
                        layoutOrders.requestLayout();
                        layoutOrders.invalidate();
                    }
                } catch (Exception e) {
                    Log.w(TAG, "layoutOrders global layout listener error", e);
                }
            }
        };
        layoutOrders.getViewTreeObserver().addOnGlobalLayoutListener(ordersGlobalListener);

        new Thread(() -> {
            try {
                if (db.getAllOrders().isEmpty()) {
                    db.addOrder(new Order(1, "21-12-2021", "truong phu dong", "B1", "ĐÃ THANH TOÁN", 100000, "21-12-2021"));
                }
            } catch (Exception e) {
                Log.w(TAG, "setupOrders db operations failed", e);
            }
            runOnUiThread(this::populateOrders);
        }).start();
    }

    private void populateOrders() {
        if (layoutOrders == null) {
            Log.w(TAG, "populateOrders: layoutOrders is null");
            return;
        }
        new Thread(() -> {
            List<Order> orders = Collections.emptyList();
            try {
                orders = db.getAllOrders();
                Log.i(TAG, "populateOrders: loaded " + (orders == null ? 0 : orders.size()) + " orders");
            } catch (Exception e) {
                Log.w(TAG, "populateOrders: getAllOrders failed", e);
            }
            final List<Order> finalOrders = orders != null ? orders : Collections.emptyList();
            runOnUiThread(() -> {
                try {
                    layoutOrders.removeAllViews();
                    if (finalOrders.isEmpty()) {
                        // giữ layoutOrders luôn hiển thị
                        layoutOrders.setVisibility(View.VISIBLE);
                        return;
                    }
                    for (Order o : finalOrders) {
                        View item = getLayoutInflater().inflate(R.layout.item_order, layoutOrders, false);
                        TextView tvCode = item.findViewById(R.id.tv_order_code);
                        TextView tvDate = item.findViewById(R.id.tv_order_date);
                        TextView tvStatus = item.findViewById(R.id.tv_status);
                        if (tvCode != null) tvCode.setText("Mã đơn: " + o.getOrderId());
                        if (tvDate != null) tvDate.setText(o.getDate());
                        if (tvStatus != null) tvStatus.setText(o.getStatus());
                        item.setOnClickListener(v -> {
                            Intent i = new Intent(this, OrderDetailActivity.class);
                            i.putExtra(OrderDetailActivity.EXTRA_ORDER_CODE, o.getOrderId());
                            startActivity(i);
                        });
                        layoutOrders.addView(item);
                    }
                } catch (Exception e) {
                    Log.w(TAG, "populateOrders: UI update failed", e);
                } finally {
                    // Luôn đảm bảo layoutOrders hiển thị
                    layoutOrders.setVisibility(View.VISIBLE);
                    layoutOrders.requestLayout();
                    layoutOrders.invalidate();
                }
            });
        }).start();
    }

    private void applyCategory(int rootId, int imgId, int tvId, int drawableRes, String title) {
        View root = findViewById(rootId);
        if (root == null) { Log.w(TAG, "applyCategory: root not found for id " + rootId); return; }

        ImageView img = root.findViewById(imgId);
        if (img != null) {
            img.setImageResource(drawableRes);
            ImageViewCompat.setImageTintList(img, ColorStateList.valueOf(ContextCompat.getColor(this, R.color.brandBlack)));
            img.clearColorFilter();
            img.setAdjustViewBounds(true);
            img.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        }

        TextView tv = root.findViewById(tvId);
        if (tv != null) { tv.setText(title); tv.setVisibility(View.VISIBLE); }

        root.setOnClickListener(v -> {
            int id = v.getId();
            if (id == R.id.item_stat) startActivity(new Intent(HomeActivity.this, StatsActivity.class));
            else if (id == R.id.item_tables) startActivity(new Intent(HomeActivity.this, TableManagerActivity.class));
            else if (id == R.id.item_add) startActivityForResult(new Intent(HomeActivity.this, MenuListActivity.class), REQ_MENU_LIST);
            else if (id == R.id.item_staff) startActivity(new Intent(HomeActivity.this, StaffListActivity.class));
        });
    }

    private void handleNavItem(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.nav_home) { }
        else if (id == R.id.nav_stats) startActivity(new Intent(this, StatsActivity.class));
        else if (id == R.id.nav_tables) startActivity(new Intent(this, TableManagerActivity.class));
        else if (id == R.id.nav_menu) startActivity(new Intent(this, CustomerMenuActivity.class));
        else if (id == R.id.nav_staff) startActivity(new Intent(this, StaffListActivity.class));
        else if (id == R.id.nav_logout) logout();
    }

    private void logout() {
        // Xóa thông tin đăng nhập
        android.content.SharedPreferences prefs = getSharedPreferences("user_prefs", MODE_PRIVATE);
        prefs.edit().clear().apply();
        Toast.makeText(this, "Đăng xuất", Toast.LENGTH_SHORT).show();
        // Chuyển về màn hình đăng nhập và clear task stack
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    // Thêm hàm kiểm tra quyền admin
    private boolean isAdminUser() {
        // TODO: Thay thế bằng logic kiểm tra quyền thực tế của bạn
        // Ví dụ: kiểm tra SharedPreferences hoặc biến toàn cục lưu trạng thái user
        // return getCurrentUser().isAdmin();
        // Ví dụ mẫu:
        android.content.SharedPreferences prefs = getSharedPreferences("user_prefs", MODE_PRIVATE);
        return prefs.getBoolean("is_admin", false); // Mặc định là false (khách hàng)
    }
}
