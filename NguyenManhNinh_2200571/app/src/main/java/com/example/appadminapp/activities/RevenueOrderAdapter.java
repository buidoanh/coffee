package com.example.appadminapp.activities;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.appadminapp.R;
import com.example.appadminapp.models.Order;
import java.util.ArrayList;
import java.util.List;

public class RevenueOrderAdapter extends RecyclerView.Adapter<RevenueOrderAdapter.OrderViewHolder> {
    private List<Order> orders = new ArrayList<>();

    public void setOrders(List<Order> orders) {
        this.orders = orders;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public OrderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_revenue_order, parent, false);
        return new OrderViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull OrderViewHolder holder, int position) {
        Order o = orders.get(position);
        holder.tvOrderCode.setText("Mã đơn: " + o.getOrderId());
        holder.tvTotal.setText("Tổng tiền: " + o.getTotalAmount() + " VNĐ");
        holder.tvPaidDate.setText("Ngày thanh toán: " + o.getPaidDate());
    }

    @Override
    public int getItemCount() {
        return orders.size();
    }

    static class OrderViewHolder extends RecyclerView.ViewHolder {
        TextView tvOrderCode, tvTotal, tvPaidDate;
        public OrderViewHolder(@NonNull View itemView) {
            super(itemView);
            tvOrderCode = itemView.findViewById(R.id.tvOrderCode);
            tvTotal = itemView.findViewById(R.id.tvTotal);
            tvPaidDate = itemView.findViewById(R.id.tvPaidDate);
        }
    }
}

