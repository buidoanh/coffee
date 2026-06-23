package com.example.appadminapp.adapters;

import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.appadminapp.R;
import com.example.appadminapp.activities.OrderDetailActivity;
import com.example.appadminapp.models.Order;

import java.util.ArrayList;
import java.util.List;

/**
 * OrderAdapter - adapter cho danh sách đơn hàng.
 *
 * Cập nhật:
 * - Hỗ trợ Context trong constructor để có thể khởi chạy Activity nếu caller không cung cấp listener.
 * - Kiểm tra vị trí adapter an toàn (getAdapterPosition).
 * - Nếu listener != null => gọi listener.onClick(...) và KHÔNG tự mở OrderDetailActivity.
 *   Nếu listener == null => adapter sẽ tự mở OrderDetailActivity khi click.
 * - Thêm các helper: setItems, addOrder, removeOrderAt, getOrderAt để dễ quản lý từ Activity.
 * - Tránh NPE khi items null.
 */
public class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.VH> {

    public interface OnClick { void onClick(Order o); }

    private final Context context;
    private final List<Order> items;
    private final OnClick listener;

    public OrderAdapter(Context context, List<Order> items, OnClick listener) {
        this.context = context;
        this.items = items != null ? new ArrayList<>(items) : new ArrayList<>();
        this.listener = listener;
    }

    public OrderAdapter(Context context, List<Order> items) {
        this(context, items, null);
    }

    public OrderAdapter(Context context) {
        this(context, null, null);
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.item_order, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        // use holder.getAdapterPosition() to ensure valid position on animations
        int pos = holder.getAdapterPosition();
        if (pos == RecyclerView.NO_POSITION || pos < 0 || pos >= items.size()) return;

        Order o = items.get(pos);

        holder.code.setText("Mã đơn: " + o.getOrderId());
        holder.date.setText(o.getDate() != null ? o.getDate() : "");
        holder.status.setText(o.getStatus() != null ? o.getStatus() : "");

        // optional: change status background/textColor depending on status string
        String status = (o.getStatus() != null) ? o.getStatus().toLowerCase().trim() : "";
        if ("paid".equals(status) || "đã thanh toán".equals(status) || "paid".equalsIgnoreCase(status)) {
            holder.status.setBackgroundResource(R.drawable.pill_black);
            holder.status.setTextColor(context.getResources().getColor(R.color.white));
        } else if ("open".equals(status) || "mở".equals(status) || "open".equalsIgnoreCase(status)) {
            holder.status.setBackgroundResource(R.drawable.pill_yellow);
            holder.status.setTextColor(context.getResources().getColor(R.color.brandBlack));
        } else {
            // fallback
            holder.status.setBackgroundColor(Color.TRANSPARENT);
            holder.status.setTextColor(context.getResources().getColor(R.color.brandBlack));
        }

        holder.itemView.setOnClickListener(v -> {
            // get updated pos
            int adapterPos = holder.getAdapterPosition();
            if (adapterPos == RecyclerView.NO_POSITION) return;
            Order clicked = items.get(adapterPos);

            if (listener != null) {
                // let caller handle navigation / actions
                listener.onClick(clicked);
            } else {
                // default behavior: open OrderDetailActivity
                Intent i = new Intent(context, OrderDetailActivity.class);
                i.putExtra(OrderDetailActivity.EXTRA_ORDER_CODE, clicked.getOrderId());
                // if context is not an Activity ensure new task
                i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                context.startActivity(i);
            }
        });

        // long click: if caller wants to reuse, they can override by passing a listener that opens a dialog from Activity.
        holder.itemView.setOnLongClickListener(v -> {
            // default: do nothing special (could be extended)
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return items != null ? items.size() : 0;
    }

    // Helpers for external control
    public void setItems(List<Order> list) {
        items.clear();
        if (list != null) items.addAll(list);
        notifyDataSetChanged();
    }

    public void addOrder(Order o) {
        if (o == null) return;
        items.add(0, o); // insert at top by default
        notifyItemInserted(0);
    }

    public void removeOrderAt(int pos) {
        if (pos < 0 || pos >= items.size()) return;
        items.remove(pos);
        notifyItemRemoved(pos);
    }

    public void updateOrderAt(int pos, Order o) {
        if (o == null || pos < 0 || pos >= items.size()) return;
        items.set(pos, o);
        notifyItemChanged(pos);
    }

    public Order getOrderAt(int pos) {
        if (pos < 0 || pos >= items.size()) return null;
        return items.get(pos);
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView code, date, status;
        VH(View v) {
            super(v);
            code = v.findViewById(R.id.tv_order_code);
            date = v.findViewById(R.id.tv_order_date);
            status = v.findViewById(R.id.tv_status);
        }
    }
}