package com.example.appadminapp.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.appadminapp.R;
import com.example.appadminapp.models.Order;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Adapter for stats list.
 * - Uses string resources for badge labels (no hardcoded "PAID")
 */
public class StatsAdapter extends RecyclerView.Adapter<StatsAdapter.VH> {

    public interface OnOrderClickListener { void onOrderClick(Order order); }

    private final OnOrderClickListener listener;
    private List<Order> items = new ArrayList<>();
    private Map<Long, Long> totalsByOrderId; // may be null

    public StatsAdapter(OnOrderClickListener l) {
        this.listener = l;
    }

    public void setOrders(List<Order> list) {
        this.items = list != null ? list : new ArrayList<>();
        this.totalsByOrderId = null;
        notifyDataSetChanged();
    }

    public void setOrders(List<Order> list, Map<Long, Long> totals) {
        this.items = list != null ? list : new ArrayList<>();
        this.totalsByOrderId = totals;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_paid_order, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        Order o = items.get(position);
        holder.tvCode.setText("Mã đơn: " + safeToString(o.getOrderId()));
        holder.tvDate.setText(safeToString(o.getDate()));
        holder.tvTable.setText(safeToString(o.getTable()));

        long total = 0;
        if (totalsByOrderId != null) {
            Number keyNum = toNumber(o.getId());
            if (keyNum != null) {
                Long key = keyNum.longValue();
                if (totalsByOrderId.containsKey(key)) {
                    Long t = totalsByOrderId.get(key);
                    total = t != null ? t : 0L;
                }
            }
        }
        NumberFormat nf = NumberFormat.getNumberInstance(Locale.getDefault());
        nf.setGroupingUsed(true);
        holder.tvTotal.setText(nf.format(total) + " VNĐ");

        // Map status to resource string (no hardcoded PAID)
        String status = o.getStatus() != null ? o.getStatus().trim().toUpperCase(Locale.ROOT) : "";
        if (!status.isEmpty()) {
            String label;
            int bgRes;
            switch (status) {
                case "PAID":
                case "ĐÃ THANH TOÁN":
                    label = holder.itemView.getContext().getString(R.string.order_status_paid); // use your strings.xml
                    bgRes = R.drawable.bg_badge_black;
                    break;
                case "PENDING":
                case "OPEN":
                    label = holder.itemView.getContext().getString(R.string.label_pending);
                    bgRes = R.drawable.bg_badge_pending;
                    break;
                case "CANCELLED":
                case "CANCELED":
                    label = holder.itemView.getContext().getString(R.string.label_cancelled);
                    bgRes = R.drawable.bg_badge_cancelled;
                    break;
                default:
                    label = status; // fallback show raw status
                    bgRes = R.drawable.bg_badge_black;
            }
            holder.tvBadge.setText(label);
            holder.tvBadge.setBackgroundResource(bgRes);
            holder.tvBadge.setVisibility(View.VISIBLE);
        } else {
            holder.tvBadge.setVisibility(View.GONE);
        }

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onOrderClick(o);
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView tvCode, tvTable, tvTotal, tvDate, tvBadge;
        VH(View itemView) {
            super(itemView);
            tvCode = itemView.findViewById(R.id.tv_order_code);
            tvTable = itemView.findViewById(R.id.tv_order_table);
            tvTotal = itemView.findViewById(R.id.tv_order_total);
            tvDate = itemView.findViewById(R.id.tv_order_date);
            tvBadge = itemView.findViewById(R.id.tv_order_status_badge);
        }
    }

    private String safeToString(Object obj) {
        return obj == null ? "" : String.valueOf(obj);
    }

    private Number toNumber(Object obj) {
        if (obj == null) return null;
        if (obj instanceof Number) return (Number) obj;
        try {
            return Long.parseLong(String.valueOf(obj));
        } catch (Exception e) {
            return null;
        }
    }
}