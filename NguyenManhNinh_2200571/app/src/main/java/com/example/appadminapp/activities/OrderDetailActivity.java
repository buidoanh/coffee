package com.example.appadminapp.activities;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.appadminapp.R;
import com.example.appadminapp.database.DatabaseHelper;
import com.example.appadminapp.models.Order;
import com.example.appadminapp.models.OrderItem;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

/**
 * OrderDetailActivity: loads order by DB id "order_db_id" and shows order_items
 */
public class OrderDetailActivity extends AppCompatActivity {

    public static final String EXTRA_ORDER_CODE = "order_code";

    TextView tvCode, tvDate, tvCustomer, tvTable, tvStatus;
    Button btnDelete;
    DatabaseHelper db;
    long orderDbId;
    private RecyclerView rvItems;
    private OrderItemsAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_detail);

        tvCode = findViewById(R.id.tv_detail_code);
        tvDate = findViewById(R.id.tv_detail_date);
        tvCustomer = findViewById(R.id.tv_detail_customer);
        tvTable = findViewById(R.id.tv_detail_table);
        tvStatus = findViewById(R.id.tv_detail_status);

        btnDelete = findViewById(R.id.btn_delete_order);

        rvItems = findViewById(R.id.rv_order_items);
        rvItems.setLayoutManager(new LinearLayoutManager(this));
        adapter = new OrderItemsAdapter();
        rvItems.setAdapter(adapter);

        db = DatabaseHelper.getInstance(this);

        orderDbId = getIntent().getLongExtra("order_db_id", -1);
        if (orderDbId == -1) {
            Toast.makeText(this, "Order không tồn tại", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        loadOrder();

        btnDelete.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Xóa đơn")
                    .setMessage("Bạn có chắc muốn xóa đơn này?")
                    .setPositiveButton("Xóa", (dialog, which) -> {
                        Order o = db.getOrderById(orderDbId);
                        if (o == null) {
                            Toast.makeText(this, "Không tìm thấy đơn để xóa", Toast.LENGTH_SHORT).show();
                            return;
                        }
                        // delete from orders by order_code
                        int rows = db.deleteOrderByCode(o.getOrderId());
                        // delete order_items for this order id
                        int deletedItems = 0;
                        try {
                            deletedItems = deleteOrderItemsByOrderId(orderDbId);
                        } catch (Exception ignored) {}
                        if (rows > 0) {
                            Toast.makeText(this, "Đã xóa đơn", Toast.LENGTH_SHORT).show();
                            finish();
                        } else {
                            Toast.makeText(this, "Xóa thất bại", Toast.LENGTH_SHORT).show();
                        }
                    })
                    .setNegativeButton("Hủy", null)
                    .show();
        });
    }

    private int deleteOrderItemsByOrderId(long orderId) {
        int rows = 0;
        try {
            android.database.sqlite.SQLiteDatabase wdb = db.getWritableDatabase();
            rows = wdb.delete(DatabaseHelper.TABLE_ORDER_ITEMS, DatabaseHelper.OI_COL_ORDER_ID + " = ?", new String[]{String.valueOf(orderId)});
            // Không được gọi wdb.close() ở đây để tránh đóng connection pool
        } catch (Exception e) {
            // ignore
        }
        return rows;
    }

    private void loadOrder() {
        Order o = db.getOrderById(orderDbId);
        if (o == null) {
            Toast.makeText(this, "Không tìm thấy đơn", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        tvCode.setText("Mã đơn: " + o.getOrderId());
        tvDate.setText(o.getDate());
        tvCustomer.setText(o.getCustomerName() != null ? o.getCustomerName() : "");
        tvTable.setText(o.getTable());
        // Use dynamic badge mapping instead of showing raw "PAID"
        updateStatusBadge(tvStatus, o.getStatus());

        // load items
        List<OrderItem> items = db.getOrderItemsByOrderId(orderDbId);
        adapter.setItems(items);
    }

    /**
     * Map order status to a localized label + background drawable.
     * Call this after loading the Order object.
     *
     * Requires drawables:
     *  - R.drawable.bg_badge_black        (for paid or default)
     *  - R.drawable.bg_badge_pending      (for pending/open)
     *  - R.drawable.bg_badge_cancelled    (for cancelled)
     *
     * And string resources (recommended):
     *  - R.string.order_status_paid
     *  - R.string.label_pending
     *  - R.string.label_cancelled
     */
    private void updateStatusBadge(TextView tvBadge, String status) {
        if (tvBadge == null) return;

        String s = status != null ? status.trim().toUpperCase(Locale.ROOT) : "";

        String label;
        int bgRes;

        switch (s) {
            case "PAID":
            case "ĐÃ THANH TOÁN":
                label = getString(R.string.order_status_paid); // default in your strings.xml
                bgRes = R.drawable.bg_badge_black;
                break;
            case "PENDING":
            case "OPEN":
                label = getString(R.string.label_pending);
                bgRes = R.drawable.bg_badge_pending;
                break;
            case "CANCELLED":
            case "CANCELED":
                label = getString(R.string.label_cancelled);
                bgRes = R.drawable.bg_badge_cancelled;
                break;
            default:
                // If unknown status, show the raw status (fallback) or hide
                if (s.isEmpty()) {
                    tvBadge.setVisibility(android.view.View.GONE);
                    return;
                } else {
                    label = status; // show raw
                    bgRes = R.drawable.bg_badge_black;
                }
        }

        tvBadge.setText(label);
        tvBadge.setBackgroundResource(bgRes);
        // ensure text color contrasts with background; here we set white for clarity
        tvBadge.setTextColor(ContextCompat.getColor(this, android.R.color.white));
        tvBadge.setVisibility(android.view.View.VISIBLE);
    }

    // small adapter for order items
    private static class OrderItemsAdapter extends RecyclerView.Adapter<OrderItemsAdapter.VH> {
        private List<OrderItem> items;

        void setItems(List<OrderItem> list) {
            this.items = list;
            notifyDataSetChanged();
        }

        @Override
        public VH onCreateViewHolder(android.view.ViewGroup parent, int viewType) {
            android.view.View v = android.view.LayoutInflater.from(parent.getContext()).inflate(R.layout.item_order_detail_row, parent, false);
            return new VH(v);
        }

        @Override
        public void onBindViewHolder(VH holder, int position) {
            OrderItem it = items.get(position);
            holder.tvTitle.setText(it.getTitle());
            long subtotal = it.getUnitPrice() * (long) it.getQty();
            NumberFormat nf = NumberFormat.getNumberInstance(Locale.getDefault());
            nf.setGroupingUsed(true);
            holder.tvQtyPrice.setText("Số lượng: " + it.getQty() + "   " + nf.format(subtotal) + " đ");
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
            android.widget.TextView tvTitle, tvQtyPrice;

            VH(android.view.View itemView) {
                super(itemView);
                iv = itemView.findViewById(R.id.iv_detail_item_img);
                tvTitle = itemView.findViewById(R.id.tv_detail_item_title);
                tvQtyPrice = itemView.findViewById(R.id.tv_detail_item_qty_price);
            }
        }
    }
}