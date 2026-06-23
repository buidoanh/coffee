package com.example.appadminapp.adapters;

import android.content.Context;
import android.net.Uri;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.example.appadminapp.R;
import com.example.appadminapp.models.MenuCategory;

import java.util.ArrayList;
import java.util.List;

/**
 * MenuCategoryAdapter: chỉ thông báo click về Activity (không tự start Activity).
 * Activity phải set listener và chịu trách nhiệm forward table_id/table_name.
 */
public class MenuCategoryAdapter extends RecyclerView.Adapter<MenuCategoryAdapter.VH> {

    private static final String TAG = "MenuCategoryAdapter";

    private final Context context;
    private final List<MenuCategory> items = new ArrayList<>();
    private OnCategoryClickListener listener;

    public interface OnCategoryClickListener {
        void onCategoryClick(MenuCategory c, int position);
    }

    public MenuCategoryAdapter(Context context) {
        this.context = context;
    }

    public void setOnCategoryClickListener(OnCategoryClickListener l) {
        this.listener = l;
    }

    public void setCategories(List<MenuCategory> cats) {
        items.clear();
        if (cats != null) items.addAll(cats);
        notifyDataSetChanged();
    }

    public void addCategory(MenuCategory c) {
        if (c == null) return;
        items.add(c);
        notifyItemInserted(items.size() - 1);
    }

    @Override
    public VH onCreateViewHolder(ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.item_menu_category, parent, false);
        v.setClickable(true);
        v.setFocusable(true);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(VH holder, int position) {
        MenuCategory c = items.get(position);
        holder.tvTitle.setText(c.getTitle() != null ? c.getTitle() : "");

        boolean set = false;
        String uri = c.getImageUri();
        if (uri != null && !uri.isEmpty()) {
            try {
                holder.ivBg.setImageURI(Uri.parse(uri));
                set = true;
            } catch (Exception ex) {
                Log.w(TAG, "Invalid image uri for category: " + uri, ex);
            }
        }
        if (!set) holder.ivBg.setImageResource(R.drawable.banner_coffee);

        holder.itemView.setOnClickListener(v -> {
            int pos = holder.getAdapterPosition();
            if (pos == RecyclerView.NO_POSITION) pos = position;
            MenuCategory clicked = items.get(pos);

            if (listener != null) {
                try {
                    listener.onCategoryClick(clicked, pos);
                } catch (Exception ex) {
                    Log.e(TAG, "onCategoryClick listener crashed", ex);
                }
            } else {
                // Không tự start activity ở đây — activity phải set listener.
                Log.w(TAG, "No listener set; not starting MenuItemsActivity to avoid losing table extras.");
            }
        });

        holder.itemView.setOnLongClickListener(v -> true);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        ImageView ivBg;
        TextView tvTitle;

        VH(View itemView) {
            super(itemView);
            ivBg = itemView.findViewById(R.id.iv_category_bg);
            tvTitle = itemView.findViewById(R.id.tv_category_title);
        }
    }
}