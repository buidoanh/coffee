package com.example.appadminapp.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.example.appadminapp.R;
import com.example.appadminapp.models.MenuItem;

import java.util.List;

public class FeaturedAdapter extends RecyclerView.Adapter<FeaturedAdapter.VH> {

    public interface OnClick { void onClick(MenuItem m); }
    private final List<MenuItem> items;
    private final OnClick listener;

    public FeaturedAdapter(List<MenuItem> items, OnClick listener) {
        this.items = items;
        this.listener = listener;
    }

    @Override
    public VH onCreateViewHolder(ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_featured, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(VH holder, int position) {
        MenuItem m = items.get(position);
        holder.title.setText(m.getTitle());
        // imageRes might be 0 if loaded from DB; handle placeholder
        holder.img.setImageResource(m.getImageRes() == 0 ? R.drawable.ic_coffee_logo : m.getImageRes());
        holder.itemView.setOnClickListener(v -> listener.onClick(m));
    }

    @Override
    public int getItemCount() { return items.size(); }

    static class VH extends RecyclerView.ViewHolder {
        ImageView img;
        TextView title;
        VH(View v) {
            super(v);
            img = v.findViewById(R.id.img_featured);
            title = v.findViewById(R.id.tv_featured_title);
        }
    }
}