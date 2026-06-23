package com.example.appadminapp.activities;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.appadminapp.R;
import com.example.appadminapp.adapters.MenuItemAdapter;
import com.example.appadminapp.database.DatabaseHelper;
import com.example.appadminapp.models.MenuDish;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.text.DecimalFormat;
import java.util.List;

/**
 * MenuItemsActivity - hiển thị danh sách món trong 1 category.
 * Nếu được mở kèm table_id -> luồng đặt món.
 *
 * Cập nhật: propagate RESULT_OK lên caller khi món thay đổi (thêm/sửa/xóa).
 */
public class MenuItemsActivity extends AppCompatActivity {

    private static final String TAG = "MenuItemsActivity";

    public static final String EXTRA_CATEGORY_ID = "extra_category_id";
    public static final String EXTRA_CATEGORY_TITLE = "extra_category_title";

    private static final int REQ_ADD_MENU_ITEM = 3001;
    private static final int REQ_EDIT_MENU_ITEM = 3002;

    private RecyclerView rv;
    private View emptyContainer;
    private TextView tvTitle;
    private FloatingActionButton fabAdd;
    private MenuItemAdapter adapter;
    private DatabaseHelper db;

    private long categoryId;
    private String categoryTitle;

    // Thông tin bàn (nếu mở từ TableManager)
    private long tableId = -1;
    private String tableName = null;

    private boolean isCustomer = false;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_menu_items);

        rv = findViewById(R.id.rv_menu_items);
        emptyContainer = findViewById(R.id.empty_container_menu_items);
        tvTitle = findViewById(R.id.toolbar_title_menu_items);
        fabAdd = findViewById(R.id.fab_add_menu_item);

        db = DatabaseHelper.getInstance(this);

        // Xác định role (giả sử truyền qua intent hoặc lấy từ shared preferences)
        Intent intent = getIntent();
        isCustomer = intent.getBooleanExtra("is_customer", false);

        // Read extras robustly
        categoryId = -1;
        categoryTitle = null;
        if (intent != null) {
            if (intent.hasExtra(EXTRA_CATEGORY_ID)) {
                Object o = intent.getExtras().get(EXTRA_CATEGORY_ID);
                if (o instanceof Number) categoryId = ((Number) o).longValue();
                else {
                    try { categoryId = Long.parseLong(String.valueOf(o)); } catch (Exception ignored) { categoryId = -1; }
                }
            }
            categoryTitle = intent.getStringExtra(EXTRA_CATEGORY_TITLE);

            Bundle b = intent.getExtras();
            long tId = -1;
            String tName = null;
            if (b != null) {
                Object raw = b.get("table_id");
                if (raw instanceof Number) tId = ((Number) raw).longValue();
                else if (raw instanceof String) {
                    try { tId = Long.parseLong((String) raw); } catch (Exception ignored) { tId = -1; }
                }
                Object rawName = b.get("table_name");
                if (rawName != null) tName = String.valueOf(rawName);
            }
            tableId = tId;
            tableName = tName;
        }

        Log.i(TAG, "onCreate: received tableId=" + tableId + " tableName=" + tableName + " categoryId=" + categoryId);

        if (categoryTitle == null) categoryTitle = "Thực đơn";

        if (tableId != -1 && tableName != null) {
            tvTitle.setText((categoryTitle + " - " + tableName).toUpperCase());
        } else {
            tvTitle.setText(categoryTitle.toUpperCase());
        }

        adapter = new MenuItemAdapter(this, isCustomer);
        adapter.setOnItemClickListener((dish, pos, isCartIcon) -> {
            if (dish == null) return;
            if (isCustomer) {
                if (isCartIcon) {
                    showQuantityDialogAndAddToCart(dish);
                } else {
                    // Optionally show dish details or do nothing
                }
            } else if (tableId != -1) {
                showQuantityDialogAndAddToOrder(dish);
            } else {
                showItemOptions(dish);
            }
        });

        rv.setLayoutManager(new GridLayoutManager(this, 2));
        rv.setAdapter(adapter);

        fabAdd.setOnClickListener(v -> {
            Intent add = new Intent(MenuItemsActivity.this, AddMenuItemActivity.class);
            add.putExtra(AddMenuItemActivity.EXTRA_CATEGORY_ID, categoryId);
            add.putExtra(AddMenuItemActivity.EXTRA_CATEGORY_TITLE, categoryTitle);
            startActivityForResult(add, REQ_ADD_MENU_ITEM);
        });

        if (isCustomer) {
            fabAdd.setVisibility(View.GONE);
        }

        if (isCustomer) {
            loadAllMenuItems();
        } else {
            loadMenuItems();
        }
    }

    private void loadAllMenuItems() {
        new Thread(() -> {
            final List<MenuDish> dishes = db.getAllMenuDishes();
            Log.i(TAG, "[DEBUG] Số lượng món lấy được từ DB: " + (dishes == null ? 0 : dishes.size()));
            runOnUiThread(() -> {
                if (dishes == null || dishes.isEmpty()) {
                    if (isCustomer) {
                        // Ẩn cả emptyContainer và rv, không hiển thị chú thích nào cho khách hàng
                        emptyContainer.setVisibility(View.GONE);
                        rv.setVisibility(View.GONE);
                    } else {
                        emptyContainer.setVisibility(View.VISIBLE);
                        rv.setVisibility(View.GONE);
                        TextView tvEmpty = findViewById(R.id.tv_empty_menu_items);
                        if (tvEmpty != null) tvEmpty.setText(getString(R.string.empty_menu_items));
                    }
                    adapter.setItems(null);
                    return;
                }
                emptyContainer.setVisibility(View.GONE);
                rv.setVisibility(View.VISIBLE);
                adapter.setItems(dishes);
            });
        }).start();
    }

    private void showItemOptions(MenuDish dish) {
        final CharSequence[] items = { getString(R.string.edit), getString(R.string.delete) };
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle(dish.getTitle());
        builder.setItems(items, (dialog, which) -> {
            if (which == 0) {
                Intent edit = new Intent(MenuItemsActivity.this, AddMenuItemActivity.class);
                edit.putExtra(AddMenuItemActivity.EXTRA_MENU_DISH, dish);
                edit.putExtra(AddMenuItemActivity.EXTRA_CATEGORY_ID, categoryId);
                edit.putExtra(AddMenuItemActivity.EXTRA_CATEGORY_TITLE, categoryTitle);
                startActivityForResult(edit, REQ_EDIT_MENU_ITEM);
            } else if (which == 1) {
                confirmDelete(dish);
            }
        });
        builder.show();
    }

    private void confirmDelete(MenuDish dish) {
        AlertDialog.Builder b = new AlertDialog.Builder(this);
        b.setTitle(R.string.confirm_delete_title);
        b.setMessage(getString(R.string.confirm_delete_message, dish.getTitle() != null ? dish.getTitle() : ""));
        b.setPositiveButton(R.string.yes, (dialog, which) -> {
            new Thread(() -> {
                int rows = db.deleteMenuDishById(dish.getId());
                runOnUiThread(() -> {
                    if (rows > 0) {
                        loadMenuItems();
                        // notify parent that items changed
                        setResult(RESULT_OK);
                        Toast.makeText(MenuItemsActivity.this, R.string.toast_delete_success, Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(MenuItemsActivity.this, R.string.toast_delete_failed, Toast.LENGTH_SHORT).show();
                    }
                });
            }).start();
        });
        b.setNegativeButton(R.string.no, null);
        b.show();
    }

    private void loadMenuItems() {
        new Thread(() -> {
            final List<MenuDish> dishes = db.getMenuDishesByCategory(categoryId);
            runOnUiThread(() -> {
                if (dishes == null || dishes.isEmpty()) {
                    emptyContainer.setVisibility(View.VISIBLE);
                    rv.setVisibility(View.GONE);
                } else {
                    emptyContainer.setVisibility(View.GONE);
                    rv.setVisibility(View.VISIBLE);
                    adapter.setItems(dishes);
                }
            });
        }).start();
    }

    private void showQuantityDialogAndAddToOrder(MenuDish dish) {
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_quantity, null);
        final EditText etQuantity = view.findViewById(R.id.etQuantity);
        final TextView tvUnitPrice = view.findViewById(R.id.tvUnitPrice);
        final TextView tvTotalPrice = view.findViewById(R.id.tvTotalPrice);
        final TextView btnMinus = view.findViewById(R.id.btnMinus);
        final TextView btnPlus = view.findViewById(R.id.btnPlus);
        final TextView btnConfirm = view.findViewById(R.id.btnConfirm);
        final TextView btnCancel = view.findViewById(R.id.btnCancel);

        long unitPrice = dish.getPrice();
        final DecimalFormat df = new DecimalFormat("#,###");

        tvUnitPrice.setText(getString(R.string.label_unit_price, df.format(unitPrice) + " VNĐ"));
        etQuantity.setText("1");
        tvTotalPrice.setText(getString(R.string.label_total_price, df.format(unitPrice) + " VNĐ"));

        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setView(view);
        builder.setCancelable(false);
        final AlertDialog dialog = builder.create();
        dialog.show();

        Runnable updateTotal = () -> {
            String s = etQuantity.getText() != null ? etQuantity.getText().toString().trim() : "";
            int qty = 1;
            try { qty = Integer.parseInt(s); if (qty < 1) qty = 1; } catch (NumberFormatException ignored) { qty = 1; }
            final int finalQty = qty;
            runOnUiThread(() -> tvTotalPrice.setText(getString(R.string.label_total_price, df.format(unitPrice * finalQty) + " VNĐ")));
        };

        btnMinus.setOnClickListener(v -> {
            String s = etQuantity.getText() != null ? etQuantity.getText().toString().trim() : "";
            int qty = 1;
            try { qty = Integer.parseInt(s); } catch (NumberFormatException ignored) {}
            if (qty > 1) qty--;
            etQuantity.setText(String.valueOf(qty));
            updateTotal.run();
        });

        btnPlus.setOnClickListener(v -> {
            String s = etQuantity.getText() != null ? etQuantity.getText().toString().trim() : "";
            int qty = 1;
            try { qty = Integer.parseInt(s); } catch (NumberFormatException ignored) {}
            qty++;
            etQuantity.setText(String.valueOf(qty));
            updateTotal.run();
        });

        etQuantity.setOnFocusChangeListener((v, hasFocus) -> { if (!hasFocus) updateTotal.run(); });

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        btnConfirm.setOnClickListener(v -> {
            String s = etQuantity.getText() != null ? etQuantity.getText().toString().trim() : "";
            if (TextUtils.isEmpty(s)) {
                Toast.makeText(MenuItemsActivity.this, R.string.toast_enter_quantity, Toast.LENGTH_SHORT).show();
                return;
            }
            int qty;
            try { qty = Integer.parseInt(s); } catch (NumberFormatException e) { Toast.makeText(MenuItemsActivity.this, R.string.toast_invalid_quantity, Toast.LENGTH_SHORT).show(); return; }
            if (qty <= 0) { Toast.makeText(MenuItemsActivity.this, R.string.toast_invalid_quantity, Toast.LENGTH_SHORT).show(); return; }

            btnConfirm.setEnabled(false);
            new Thread(() -> {
                long insertedId = db.addOrderItemForTable(tableId, dish.getId(), dish.getTitle(), dish.getPrice(), qty, dish.getImageUri());
                if (insertedId > 0) {
                    try {
                        db.updateTableStatus((int) tableId, "occupied");
                    } catch (Exception ex) {
                        Log.w(TAG, "Failed to update table status to occupied", ex);
                    }
                }
                final long resultInsertedId = insertedId;
                runOnUiThread(() -> {
                    btnConfirm.setEnabled(true);
                    if (resultInsertedId > 0) {
                        Toast.makeText(MenuItemsActivity.this, getString(R.string.toast_added_to_order, qty, dish.getTitle()), Toast.LENGTH_SHORT).show();
                        dialog.dismiss();

                        Intent out = new Intent();
                        out.putExtra("table_id", tableId);
                        out.putExtra("order_updated", true);
                        setResult(RESULT_OK, out);

                        finish();
                    } else {
                        Toast.makeText(MenuItemsActivity.this, R.string.toast_add_to_order_failed, Toast.LENGTH_SHORT).show();
                    }
                });
            }).start();
        });
    }

    private void showQuantityDialogAndAddToCart(MenuDish dish) {
        // Tái sử dụng dialog chọn số lượng, sau khi xác nhận sẽ thêm vào giỏ hàng và chuyển sang CartActivity
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_quantity, null);
        final EditText etQuantity = view.findViewById(R.id.etQuantity);
        final TextView tvUnitPrice = view.findViewById(R.id.tvUnitPrice);
        final TextView tvTotalPrice = view.findViewById(R.id.tvTotalPrice);
        final TextView btnMinus = view.findViewById(R.id.btnMinus);
        final TextView btnPlus = view.findViewById(R.id.btnPlus);
        final TextView btnConfirm = view.findViewById(R.id.btnConfirm);
        final TextView btnCancel = view.findViewById(R.id.btnCancel);
        long unitPrice = dish.getPrice();
        final DecimalFormat df = new DecimalFormat("#,###");
        tvUnitPrice.setText(getString(R.string.label_unit_price, df.format(unitPrice) + " VNĐ"));
        etQuantity.setText("1");
        tvTotalPrice.setText(getString(R.string.label_total_price, df.format(unitPrice) + " VNĐ"));
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setView(view);
        builder.setCancelable(false);
        final AlertDialog dialog = builder.create();
        dialog.show();
        Runnable updateTotal = () -> {
            String s = etQuantity.getText() != null ? etQuantity.getText().toString().trim() : "";
            int qty = 1;
            try { qty = Integer.parseInt(s); if (qty < 1) qty = 1; } catch (NumberFormatException ignored) { qty = 1; }
            final int finalQty = qty;
            runOnUiThread(() -> tvTotalPrice.setText(getString(R.string.label_total_price, df.format(unitPrice * finalQty) + " VNĐ")));
        };
        btnMinus.setOnClickListener(v -> {
            String s = etQuantity.getText() != null ? etQuantity.getText().toString().trim() : "";
            int qty = 1;
            try { qty = Integer.parseInt(s); } catch (NumberFormatException ignored) {}
            if (qty > 1) qty--;
            etQuantity.setText(String.valueOf(qty));
            updateTotal.run();
        });
        btnPlus.setOnClickListener(v -> {
            String s = etQuantity.getText() != null ? etQuantity.getText().toString().trim() : "";
            int qty = 1;
            try { qty = Integer.parseInt(s); } catch (NumberFormatException ignored) {}
            qty++;
            etQuantity.setText(String.valueOf(qty));
            updateTotal.run();
        });
        etQuantity.setOnFocusChangeListener((v, hasFocus) -> { if (!hasFocus) updateTotal.run(); });
        btnCancel.setOnClickListener(v -> dialog.dismiss());
        btnConfirm.setOnClickListener(v -> {
            String s = etQuantity.getText() != null ? etQuantity.getText().toString().trim() : "";
            if (TextUtils.isEmpty(s)) {
                Toast.makeText(MenuItemsActivity.this, R.string.toast_enter_quantity, Toast.LENGTH_SHORT).show();
                return;
            }
            int qty;
            try { qty = Integer.parseInt(s); } catch (NumberFormatException e) { Toast.makeText(MenuItemsActivity.this, R.string.toast_invalid_quantity, Toast.LENGTH_SHORT).show(); return; }
            if (qty <= 0) { Toast.makeText(MenuItemsActivity.this, R.string.toast_invalid_quantity, Toast.LENGTH_SHORT).show(); return; }
            btnConfirm.setEnabled(false);
            new Thread(() -> {
                // Thêm vào giỏ hàng (order tạm thời cho khách hàng, ví dụ tableId = 0)
                long insertedId = db.addOrderItemForTable(0, dish.getId(), dish.getTitle(), dish.getPrice(), qty, dish.getImageUri());
                runOnUiThread(() -> {
                    btnConfirm.setEnabled(true);
                    if (insertedId > 0) {
                        Toast.makeText(MenuItemsActivity.this, getString(R.string.toast_added_to_order, qty, dish.getTitle()), Toast.LENGTH_SHORT).show();
                        dialog.dismiss();
                        // Chuyển sang CartActivity
                        Intent cart = new Intent(MenuItemsActivity.this, CartActivity.class);
                        startActivity(cart);
                    } else {
                        Toast.makeText(MenuItemsActivity.this, R.string.toast_add_to_order_failed, Toast.LENGTH_SHORT).show();
                    }
                });
            }).start();
        });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if ((requestCode == REQ_ADD_MENU_ITEM || requestCode == REQ_EDIT_MENU_ITEM) && resultCode == RESULT_OK) {
            loadMenuItems();
            // propagate change to parent (Home) so it can refresh its embedded list
            setResult(RESULT_OK);
        }
    }
}