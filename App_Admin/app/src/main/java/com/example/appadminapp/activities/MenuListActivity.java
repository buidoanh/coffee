package com.example.appadminapp.activities;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.appadminapp.R;
import com.example.appadminapp.adapters.MenuCategoryAdapter;
import com.example.appadminapp.database.DatabaseHelper;
import com.example.appadminapp.models.MenuCategory;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;

/**
 * MenuListActivity: hiển thị danh sách loại thực đơn.
 * Cập nhật: khi AddCategoryActivity trả về RESULT_OK, propagate RESULT_OK lên caller (Home).
 */
public class MenuListActivity extends AppCompatActivity {

    public static final String EXTRA_CATEGORY_ID = "extra_category_id";
    public static final String EXTRA_CATEGORY_TITLE = "extra_category_title";

    private static final int REQ_ADD_CATEGORY = 2001;
    private RecyclerView rv;
    private LinearLayout emptyContainer;
    private ImageView btnAdd;
    private FloatingActionButton fabAdd;
    private MenuCategoryAdapter adapter;
    private DatabaseHelper db;

    private static final String TAG = "MenuListActivity";

    private long forwardedTableId = -1;
    private String forwardedTableName = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_menu_list);

        rv = findViewById(R.id.rv_menu_categories);
        emptyContainer = findViewById(R.id.empty_container_menu);
        btnAdd = findViewById(R.id.btn_add_menu);
        fabAdd = findViewById(R.id.fab_add_menu);

        db = DatabaseHelper.getInstance(this);

        // Read incoming extras (robust)
        Intent incoming = getIntent();
        if (incoming != null) {
            Bundle b = incoming.getExtras();
            if (b != null) {
                Object raw = b.get("table_id");
                if (raw instanceof Number) {
                    forwardedTableId = ((Number) raw).longValue();
                } else if (raw instanceof String) {
                    try { forwardedTableId = Long.parseLong((String) raw); } catch (Exception ignored) { forwardedTableId = -1; }
                }
                Object rawName = b.get("table_name");
                if (rawName != null) forwardedTableName = String.valueOf(rawName);
            }
        }

        if (forwardedTableName != null && !forwardedTableName.isEmpty()) {
            setTitle("Cà phê " + forwardedTableName);
        } else {
            setTitle(R.string.menu_list_title);
        }

        adapter = new MenuCategoryAdapter(this);
        adapter.setOnCategoryClickListener((c, pos) -> {
            if (c == null) return;
            if (isAdminUser()) {
                Intent i = new Intent(MenuListActivity.this, MenuItemsActivity.class);
                i.putExtra(EXTRA_CATEGORY_ID, c.getId());
                i.putExtra(EXTRA_CATEGORY_TITLE, c.getTitle());
                if (forwardedTableId != -1) {
                    i.putExtra("table_id", forwardedTableId);
                    if (forwardedTableName != null) i.putExtra("table_name", forwardedTableName);
                }
                startActivity(i);
            } else {
                // Khách hàng không được phép mở MenuItemsActivity
                Toast.makeText(this, "Bạn không có quyền truy cập chức năng này!", Toast.LENGTH_SHORT).show();
            }
        });

        rv.setLayoutManager(new LinearLayoutManager(this));
        rv.setAdapter(adapter);

        btnAdd.setOnClickListener(v -> openAdd());
        fabAdd.setOnClickListener(v -> openAdd());

        loadCategories();
    }

    private void openAdd() {
        startActivityForResult(new Intent(MenuListActivity.this, AddCategoryActivity.class), REQ_ADD_CATEGORY);
    }

    private void loadCategories() {
        new Thread(() -> {
            final List<MenuCategory> cats = db.getAllCategories();
            runOnUiThread(() -> {
                if (cats == null || cats.isEmpty()) {
                    emptyContainer.setVisibility(View.VISIBLE);
                    rv.setVisibility(View.GONE);
                } else {
                    emptyContainer.setVisibility(View.GONE);
                    rv.setVisibility(View.VISIBLE);
                    adapter.setCategories(cats);
                }
            });
        }).start();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQ_ADD_CATEGORY && resultCode == RESULT_OK) {
            // refresh local list
            loadCategories();
            // propagate change to caller (Home) so it can refresh its embedded list
            setResult(RESULT_OK);
        }
    }

    private boolean isAdminUser() {
        // TODO: Implement your logic to determine if the user is an admin
        return true; // Giả sử luôn là admin cho đến khi có logic thực sự
    }
}