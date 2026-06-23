package com.example.appadminapp.adapters;

import android.content.Context;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;
import com.example.appadminapp.R;
import com.example.appadminapp.models.OrderItem;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.VH> {
    private final Context ctx;
    private final List<OrderItem> items;
    public interface OnCartItemClickListener {
        void onCartItemClick(OrderItem item, int pos);
    }
    private OnCartItemClickListener listener;
    public void setOnCartItemClickListener(OnCartItemClickListener l) { this.listener = l; }

    public interface OnCartItemActionListener {
        void onEditQty(OrderItem item, int pos);
        void onDelete(OrderItem item, int pos);
    }
    private OnCartItemActionListener actionListener;
    public void setOnCartItemActionListener(OnCartItemActionListener l) { this.actionListener = l; }

    public CartAdapter(Context ctx, List<OrderItem> items) {
        this.ctx = ctx;
        this.items = items;
    }
    @Override
    public VH onCreateViewHolder(ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(ctx).inflate(R.layout.item_cart, parent, false);
        return new VH(v);
    }
    static class VH extends RecyclerView.ViewHolder {
        ImageView iv;
        TextView tvTitle, tvPrice, tvQty;
        View btnEditQty, btnDelete;
        VH(View v) {
            super(v);
            iv = v.findViewById(R.id.imgCartDish);
            tvTitle = v.findViewById(R.id.tvCartDishName);
            tvPrice = v.findViewById(R.id.tvCartDishPrice);
            tvQty = v.findViewById(R.id.tvCartDishQty);
            btnEditQty = v.findViewById(R.id.btnEditQty);
            btnDelete = v.findViewById(R.id.btnDelete);
        }
    }
    @Override
    public void onBindViewHolder(VH holder, int position) {
        OrderItem item = items.get(position);
        holder.tvTitle.setText(item.getTitle());
        String priceStr = NumberFormat.getInstance(new Locale("vi", "VN")).format(item.getUnitPrice()) + " đ";
        holder.tvPrice.setText("Giá: " + priceStr);
        holder.tvQty.setText("Số lượng: " + item.getQty());
        if (item.getImageUri() != null && !item.getImageUri().isEmpty()) {
            holder.iv.setImageURI(Uri.parse(item.getImageUri()));
        } else {
            holder.iv.setImageResource(R.drawable.ic_food_placeholder);
        }
        holder.btnEditQty.setOnClickListener(v -> {
            if (actionListener != null) actionListener.onEditQty(item, position);
        });
        holder.btnDelete.setOnClickListener(v -> {
            if (actionListener != null) actionListener.onDelete(item, position);
        });
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onCartItemClick(item, position);
        });
    }
    @Override
    public int getItemCount() { return items.size(); }
}
