package com.example.appadminapp.activities;

import android.app.AlertDialog;
import android.content.ContentValues;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.appadminapp.R;
import com.example.appadminapp.adapters.CartAdapter;
import com.example.appadminapp.database.DatabaseHelper;
import com.example.appadminapp.models.OrderItem;

import java.util.List;

public class CustomerCartActivity extends AppCompatActivity {
    private CartAdapter adapter;
    private List<OrderItem> cartItems;
    private DatabaseHelper db;
    private long userId; // lấy userId từ SharedPreferences
    private long orderId;
    private TextView tvCartTotal;
    private RecyclerView rvCartItems;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_customer_cart);

        // Lấy userId từ SharedPreferences
        android.content.SharedPreferences prefs = getSharedPreferences("user_prefs", MODE_PRIVATE);
        userId = prefs.getLong("user_id", -1);
        if (userId == -1) {
            Toast.makeText(this, "Phiên đăng nhập không hợp lệ. Vui lòng đăng nhập lại!", Toast.LENGTH_LONG).show();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }
        rvCartItems = findViewById(R.id.rvCartItems);
        rvCartItems.setLayoutManager(new LinearLayoutManager(this));
        db = DatabaseHelper.getInstance(this);
        orderId = db.getOrCreateCartOrderId(userId);
        cartItems = db.getOrderItemsByOrderId(orderId);
        adapter = new CartAdapter(this, cartItems);
        rvCartItems.setAdapter(adapter);

        tvCartTotal = findViewById(R.id.tvCartTotal);
        Button btnCheckout = findViewById(R.id.btnCheckout);
        updateCartTotal();

        btnCheckout.setOnClickListener(v -> {
            Intent intent = new Intent(this, CustomerPaymentActivity.class);
            intent.putExtra("order_id", orderId);
            startActivity(intent);
        });

        adapter.setOnCartItemActionListener(new CartAdapter.OnCartItemActionListener() {
            @Override
            public void onEditQty(OrderItem item, int pos) {
                showEditQuantityDialog(item, pos);
            }

            @Override
            public void onDelete(OrderItem item, int pos) {
                db.getWritableDatabase().delete("order_items", "id=?", new String[]{String.valueOf(item.getId())});
                refreshCart();
                Toast.makeText(CustomerCartActivity.this, "Đã xóa món khỏi giỏ hàng", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void showEditQuantityDialog(OrderItem item, int pos) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        LayoutInflater inflater = LayoutInflater.from(this);
        View dialogView = inflater.inflate(R.layout.dialog_quantity, null);
        EditText etQuantity = dialogView.findViewById(R.id.etQuantity);
        etQuantity.setText(String.valueOf(item.getQty()));
        dialogView.findViewById(R.id.btnMinus).setOnClickListener(v -> {
            int qty = Integer.parseInt(etQuantity.getText().toString());
            if (qty > 1) etQuantity.setText(String.valueOf(qty - 1));
        });
        dialogView.findViewById(R.id.btnPlus).setOnClickListener(v -> {
            int qty = Integer.parseInt(etQuantity.getText().toString());
            etQuantity.setText(String.valueOf(qty + 1));
        });
        AlertDialog dialog = builder.setView(dialogView)
                .setTitle("Chỉnh số lượng")
                .setPositiveButton("Cập nhật", (d, which) -> {
                    int newQty = Integer.parseInt(etQuantity.getText().toString());
                    if (newQty > 0) {
                        ContentValues cv = new ContentValues();
                        cv.put("qty", newQty);
                        db.getWritableDatabase().update("order_items", cv, "id=?", new String[]{String.valueOf(item.getId())});
                        refreshCart();
                    }
                })
                .setNegativeButton("Hủy", null)
                .create();
        dialog.show();
    }

    private void refreshCart() {
        cartItems.clear();
        cartItems.addAll(db.getOrderItemsByOrderId(orderId));
        adapter.notifyDataSetChanged();
        updateCartTotal();
    }

    private void updateCartTotal() {
        long total = 0;
        for (OrderItem item : cartItems) {
            total += item.getUnitPrice() * item.getQty();
        }
        tvCartTotal.setText(String.format("%,d VND", total));
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Luôn cập nhật lại dữ liệu giỏ hàng khi quay lại màn hình này
        orderId = db.getOrCreateCartOrderId(userId);
        cartItems.clear();
        cartItems.addAll(db.getOrderItemsByOrderId(orderId));
        adapter.notifyDataSetChanged();
        updateCartTotal();
        TextView tvCartEmpty = findViewById(R.id.tvCartEmpty);
        if (cartItems.isEmpty()) {
            tvCartEmpty.setVisibility(View.VISIBLE);
            rvCartItems.setVisibility(View.GONE);
        } else {
            tvCartEmpty.setVisibility(View.GONE);
            rvCartItems.setVisibility(View.VISIBLE);
        }
    }
}
