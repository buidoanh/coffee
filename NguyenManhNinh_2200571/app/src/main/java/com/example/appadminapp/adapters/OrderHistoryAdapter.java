package com.example.appadminapp.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.appadminapp.R;
import com.example.appadminapp.database.DatabaseHelper;
import com.example.appadminapp.models.Order;
import java.util.List;

public class OrderHistoryAdapter extends RecyclerView.Adapter<OrderHistoryAdapter.VH> {
    private final Context ctx;
    private final List<Order> items;
    public interface OnOrderClickListener {
        void onOrderClick(Order order, int pos);
    }
    private OnOrderClickListener listener;
    public OrderHistoryAdapter(Context ctx, List<Order> items) {
        this.ctx = ctx;
        this.items = items;
    }
    public void setOnOrderClickListener(OnOrderClickListener l) { this.listener = l; }
    @Override
    @NonNull
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(ctx).inflate(R.layout.item_order, parent, false);
        return new VH(v);
    }
    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        Order order = items.get(position);
        holder.tvOrderCode.setText("Mã đơn: #" + order.getOrderId());
        holder.tvOrderDate.setText("Ngày: " + order.getDate());
        holder.tvOrderStatus.setText("Trạng thái: " + order.getStatus());
        // Lấy tổng tiền từ database
        DatabaseHelper db = DatabaseHelper.getInstance(ctx);
        long total = 0;
        List<com.example.appadminapp.models.OrderItem> orderItems = db.getOrderItemsByOrderId(order.getId());
        for (com.example.appadminapp.models.OrderItem item : orderItems) {
            total += item.getUnitPrice() * item.getQty();
        }
        holder.tvOrderTotal.setText("Tổng tiền: " + String.format("%,d VND", total));
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onOrderClick(order, position);
        });
    }
    @Override
    public int getItemCount() { return items.size(); }
    static class VH extends RecyclerView.ViewHolder {
        TextView tvOrderCode, tvOrderDate, tvOrderStatus, tvOrderTotal;
        VH(View v) {
            super(v);
            tvOrderCode = v.findViewById(R.id.tv_order_code);
            tvOrderDate = v.findViewById(R.id.tv_order_date);
            tvOrderStatus = v.findViewById(R.id.tv_status);
            tvOrderTotal = v.findViewById(R.id.tv_order_total);
        }
    }
}
