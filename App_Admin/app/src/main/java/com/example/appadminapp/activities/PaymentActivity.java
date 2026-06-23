package com.example.appadminapp.activities;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatButton;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.appadminapp.R;
import com.example.appadminapp.database.DatabaseHelper;
import com.example.appadminapp.models.OrderItem;

import java.text.NumberFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

/**
 * PaymentActivity - hiển thị danh sách order items của BÀN (open order).
 *
 * When payment confirmed: mark order PAID (but KEEP order_items), set table status = "free",
 * return RESULT_OK with extras "table_id" and "order_db_id".
 */
public class PaymentActivity extends AppCompatActivity {

    public static final String EXTRA_TABLE_ID = "table_id";

    private RecyclerView rv;
    private TextView tvTotal;
    private AppCompatButton btnPay;
    private DatabaseHelper db;
    private long tableId;
    private PaymentAdapter adapter;
    private TextView tvHeaderTable; // may be null if layout doesn't contain it
    private TextView tvDate;        // new: TextView reference for date/time
    private ImageView btnBack;
    private TextView tvEmpty;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Read extras FIRST (defensive) before inflating layout to avoid unnecessary inflate/crash
        Intent intent = getIntent();
        long tid = -1;
        if (intent != null) {
            // Always try getLongExtra first
            tid = intent.getLongExtra(EXTRA_TABLE_ID, -1);
            if (tid == -1) {
                // Fallback: try to get from extras as Number (handles both int and long)
                Object o = intent.getExtras() != null ? intent.getExtras().get(EXTRA_TABLE_ID) : null;
                if (o instanceof Number) {
                    tid = ((Number) o).longValue();
                } else if (o != null) {
                    try { tid = Long.parseLong(String.valueOf(o)); } catch (Exception ignored) { tid = -1; }
                }
            }
        }
        tableId = tid;

        if (tableId <= 0) {
            // invalid table -> show simple error then finish
            Toast.makeText(this, "Bàn không hợp lệ. Vui lòng chọn lại.", Toast.LENGTH_SHORT).show();
            Log.e("PaymentActivity", "Invalid tableId passed: " + tableId);
            finish();
            return;
        }

        // Now safe to inflate layout
        setContentView(R.layout.activity_payment);

        // find views
        rv = findViewById(R.id.rv_payment_items);
        tvTotal = findViewById(R.id.tv_payment_total);
        btnPay = findViewById(R.id.btn_payment);
        // optional views (header and back button may exist in layout)
        int headerId = getResources().getIdentifier("chip_table", "id", getPackageName());
        tvHeaderTable = headerId != 0 ? findViewById(headerId) : null;
        int dateId = getResources().getIdentifier("chip_date", "id", getPackageName());
        tvDate = dateId != 0 ? findViewById(dateId) : null;
        int backId = getResources().getIdentifier("btn_back_payment", "id", getPackageName());
        btnBack = backId != 0 ? findViewById(backId) : null;
        int emptyId = getResources().getIdentifier("tv_payment_empty", "id", getPackageName());
        tvEmpty = emptyId != 0 ? findViewById(emptyId) : null;

        db = DatabaseHelper.getInstance(this);

        String tableName = getTableName(tableId);
        // current date/time with hours:minutes (you can change pattern if you want seconds or another order)
        String dateStr = new SimpleDateFormat("dd-MM-yyyy HH:mm", Locale.getDefault()).format(new Date());

        if (tvHeaderTable != null) {
            tvHeaderTable.setText(tableName);
        }

        if (tvDate != null) {
            // show real current datetime
            tvDate.setText(dateStr);
        } else {
            // fallback: show in activity title if layout doesn't provide chip_date
            setTitle("Thanh toán - " + tableName + "    " + dateStr);
        }

        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new PaymentAdapter(new ArrayList<>());
        rv.setAdapter(adapter);

        loadPaymentData();

        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        if (btnPay != null) {
            btnPay.setOnClickListener(v -> {
                // Lấy orderId của hóa đơn OPEN trước khi đổi trạng thái
                long dbOrderId = db.getOpenOrderIdForTable(tableId);
                if (dbOrderId <= 0) {
                    Toast.makeText(PaymentActivity.this, "Không có hóa đơn để thanh toán", Toast.LENGTH_SHORT).show();
                    return;
                }
                // Tính tổng tiền từ order_items với orderId này
                long totalAmount = db.getOrderTotalByOrderId(dbOrderId);
                if (totalAmount <= 0) {
                    Toast.makeText(PaymentActivity.this, "Không có món để thanh toán", Toast.LENGTH_SHORT).show();
                    return;
                }
                new AlertDialog.Builder(PaymentActivity.this)
                        .setTitle("Xác nhận thanh toán")
                        .setMessage("Tổng: " + formatCurrency(totalAmount) + " VNĐ\nBạn có chắc muốn thanh toán?")
                        .setPositiveButton("Thanh toán", (dialog, which) -> {
                            new Thread(() -> {
                                // Cập nhật status = PAID và paid_date cho đơn hàng
                                String paidDate = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.getDefault()).format(new java.util.Date());
                                db.updateOrderStatusAndTime(dbOrderId, "PAID", paidDate);
                                // Cập nhật tổng tiền cho hóa đơn
                                db.updateOrderTotalAmount(dbOrderId, totalAmount);
                                // mark table free (DB expects int id)
                                try {
                                    db.updateTableStatus((int) tableId, "free");
                                } catch (Exception ex) {
                                    // ignore
                                }
                                runOnUiThread(() -> {
                                    Toast.makeText(PaymentActivity.this, "Thanh toán thành công (" + formatCurrency(totalAmount) + " VNĐ)", Toast.LENGTH_SHORT).show();
                                    Intent out = new Intent();
                                    out.putExtra("table_id", tableId);
                                    out.putExtra("paid", true);
                                    out.putExtra("order_db_id", dbOrderId);
                                    setResult(RESULT_OK, out);
                                    finish();
                                });
                            }).start();
                        })
                        .setNegativeButton("Hủy", null)
                        .show();
            });
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadPaymentData();
    }

    private void loadPaymentData() {
        if (db == null) return;
        List<OrderItem> items = db.getOrderItemsByTable(tableId);
        adapter.setItems(items);
        long total = db.getOrderTotalByTable(tableId);
        if (tvTotal != null) {
            tvTotal.setText(formatCurrency(total) + " VNĐ");
        }
        if (tvEmpty != null) {
            tvEmpty.setVisibility((items == null || items.isEmpty()) ? View.VISIBLE : View.GONE);
        }
    }

    private String getTableName(long tableId) {
        if (db == null) return "Bàn " + tableId;
        List<com.example.appadminapp.models.TableModel> tables = db.getAllTables();
        if (tables == null) return "Bàn " + tableId;
        for (com.example.appadminapp.models.TableModel t : tables) {
            if (t != null && t.getId() == tableId) {
                return t.getName() != null ? t.getName() : ("Bàn " + tableId);
            }
        }
        return "Bàn " + tableId;
    }

    private String formatCurrency(long amount) {
        NumberFormat nf = NumberFormat.getNumberInstance(Locale.getDefault());
        nf.setGroupingUsed(true);
        return nf.format(amount);
    }

    // Inner adapter (kept small, using existing layout ids)
    private static class PaymentAdapter extends RecyclerView.Adapter<PaymentAdapter.VH> {

        private List<OrderItem> items;

        PaymentAdapter(List<OrderItem> items) {
            this.items = items;
        }

        void setItems(List<OrderItem> list) {
            this.items = list != null ? list : new ArrayList<>();
            notifyDataSetChanged();
        }

        @Override
        public VH onCreateViewHolder(android.view.ViewGroup parent, int viewType) {
            android.view.View v = android.view.LayoutInflater.from(parent.getContext()).inflate(R.layout.item_payment_row, parent, false);
            return new VH(v);
        }

        @Override
        public void onBindViewHolder(VH holder, int position) {
            OrderItem it = items.get(position);
            holder.tvTitle.setText(it.getTitle());
            holder.tvQty.setText("Số lượng: " + it.getQty());
            long subtotal = it.getUnitPrice() * (long) it.getQty();
            NumberFormat nf = NumberFormat.getNumberInstance(Locale.getDefault());
            nf.setGroupingUsed(true);
            holder.tvPrice.setText(nf.format(subtotal) + " đ");
            if (it.getImageUri() != null && !it.getImageUri().isEmpty()) {
                try {
                    holder.iv.setImageURI(android.net.Uri.parse(it.getImageUri()));
                } catch (Exception e) {
                    holder.iv.setImageResource(R.drawable.banner_placeholder);
                }
            } else {
                holder.iv.setImageResource(R.drawable.banner_placeholder);
            }
        }

        @Override
        public int getItemCount() {
            return items != null ? items.size() : 0;
        }

        static class VH extends RecyclerView.ViewHolder {
            android.widget.ImageView iv;
            android.widget.TextView tvTitle, tvQty, tvPrice;

            VH(android.view.View itemView) {
                super(itemView);
                iv = itemView.findViewById(R.id.iv_pay_item_img);
                tvTitle = itemView.findViewById(R.id.tv_pay_item_title);
                tvQty = itemView.findViewById(R.id.tv_pay_item_qty);
                tvPrice = itemView.findViewById(R.id.tv_pay_item_price);
            }
        }
    }
}