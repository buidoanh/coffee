package com.example.appadminapp.adapters;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.example.appadminapp.R;
import com.example.appadminapp.activities.MenuItemsActivity;
import com.example.appadminapp.activities.MenuListActivity;
import com.example.appadminapp.models.MenuCategory;

import java.util.ArrayList;
import java.util.List;

/**
 * MenuListAdapter - simple adapter for category list.
 * This is provided in case some parts of your project expect a MenuListAdapter file.
 * Functionality is same as MenuCategoryAdapter: it delegates click to listener if set,
 * otherwise opens MenuItemsActivity directly.
 */
public class MenuListAdapter extends RecyclerView.Adapter<MenuListAdapter.VH> {

    private static final String TAG = "MenuListAdapter";

    private final Context context;
    private final List<MenuCategory> items = new ArrayList<>();
    private OnCategoryClickListener listener;

    public interface OnCategoryClickListener {
        void onCategoryClick(MenuCategory c, int position);
    }

    public MenuListAdapter(Context context) {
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
        if (!set) {
            holder.ivBg.setImageResource(R.drawable.banner_coffee);
        }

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
                try {
                    Intent i = new Intent(context, MenuItemsActivity.class);
                    i.putExtra(MenuListActivity.EXTRA_CATEGORY_ID, clicked.getId());
                    i.putExtra(MenuListActivity.EXTRA_CATEGORY_TITLE, clicked.getTitle());
                    if (!(context instanceof Activity)) i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    context.startActivity(i);
                } catch (Exception ex) {
                    Log.e(TAG, "Failed to open MenuItemsActivity (fallback)", ex);
                }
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