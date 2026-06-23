package com.example.appadminapp.adapters;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.recyclerview.widget.RecyclerView;

import com.example.appadminapp.R;
import com.example.appadminapp.activities.AddMenuItemActivity;
import com.example.appadminapp.database.DatabaseHelper;
import com.example.appadminapp.models.MenuDish;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * MenuItemAdapter - updated
 *
 * Behavior:
 * - If an OnItemClickListener is set, a normal click will call listener.onItemClick(...) (order flow).
 * - Long-press always opens admin Edit/Delete options (so admin can still edit/delete even when listener exists).
 * - If no listener set, click falls back to admin options (legacy behavior).
 *
 * This keeps admin edit/delete functionality while allowing the "order quantity dialog" flow
 * when MenuItemsActivity sets a listener.
 */
public class MenuItemAdapter extends RecyclerView.Adapter<MenuItemAdapter.VH> {

    public interface OnItemClickListener {
        void onItemClick(MenuDish dish, int pos, boolean isCartIcon);
    }

    private final Context ctx;
    private final DatabaseHelper db;
    private List<MenuDish> items = new ArrayList<>();
    private OnItemClickListener listener;
    private boolean isCustomer;

    // Lưu vị trí item đang được chọn để hiện nút giỏ hàng
    private int selectedPosition = -1;

    public MenuItemAdapter(Context ctx, boolean isCustomer) {
        this.ctx = ctx;
        this.db = DatabaseHelper.getInstance(ctx);
        this.isCustomer = isCustomer;
    }

    public void setItems(List<MenuDish> list) {
        this.items = list != null ? list : new ArrayList<>();
        notifyDataSetChanged();
    }

    public void setOnItemClickListener(OnItemClickListener l) {
        this.listener = l;
    }

    static class VH extends RecyclerView.ViewHolder {
        ImageView imgDish;
        TextView tvDishName;
        TextView tvDishPrice;
        ImageButton btnAddToCart;
        public VH(View v) {
            super(v);
            imgDish = v.findViewById(R.id.imgDish);
            tvDishName = v.findViewById(R.id.tvDishName);
            tvDishPrice = v.findViewById(R.id.tvDishPrice);
            btnAddToCart = v.findViewById(R.id.btnAddToCart);
        }
    }

    @Override
    public VH onCreateViewHolder(ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(ctx).inflate(R.layout.item_menu_dish, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(VH holder, int position) {
        MenuDish d = items.get(position);
        holder.tvDishName.setText(d.getTitle() != null ? d.getTitle() : "");

        // price format
        NumberFormat nf = NumberFormat.getInstance(new Locale("vi", "VN"));
        String priceStr = nf.format(d.getPrice()) + " VND";
        holder.tvDishPrice.setText(priceStr);

        // Ảnh món
        if (d.getImageUri() != null && !d.getImageUri().isEmpty()) {
            try {
                holder.imgDish.setImageURI(Uri.parse(d.getImageUri()));
            } catch (Exception e) {
                holder.imgDish.setImageResource(R.drawable.ic_food_placeholder);
            }
        } else {
            holder.imgDish.setImageResource(R.drawable.ic_food_placeholder);
        }

        // Ẩn/hiện nút giỏ hàng theo selectedPosition
        if (isCustomer) {
            if (selectedPosition == position) {
                holder.btnAddToCart.setVisibility(View.VISIBLE);
            } else {
                holder.btnAddToCart.setVisibility(View.GONE);
            }
            holder.btnAddToCart.setEnabled(d.isAvailable());
            holder.btnAddToCart.setAlpha(d.isAvailable() ? 1.0f : 0.3f);
            holder.btnAddToCart.setOnClickListener(v -> {
                if (d.isAvailable() && listener != null) {
                    listener.onItemClick(d, position, true);
                }
            });
        } else {
            holder.btnAddToCart.setVisibility(View.GONE);
        }

        // Click vào ảnh món: hiện nút giỏ hàng cho item này, ẩn các item khác
        holder.imgDish.setOnClickListener(v -> {
            int oldPos = selectedPosition;
            selectedPosition = holder.getAdapterPosition();
            notifyItemChanged(oldPos);
            notifyItemChanged(selectedPosition);
        });

        // Click vào item chỉ mở chi tiết món
        holder.itemView.setOnClickListener(v -> {
            int pos = holder.getAdapterPosition();
            if (pos == RecyclerView.NO_POSITION) return;
            MenuDish clicked = items.get(pos);

            if (listener != null) {
                listener.onItemClick(clicked, pos, false);
            } else {
                showAdminOptions(clicked, pos);
            }
        });

        // Long click: always open admin options (so admin can edit/delete even when activity set listener)
        holder.itemView.setOnLongClickListener(v -> {
            int pos = holder.getAdapterPosition();
            if (pos == RecyclerView.NO_POSITION) return true;
            MenuDish clicked = items.get(pos);
            showAdminOptions(clicked, pos);
            return true;
        });
    }

    private void showAdminOptions(MenuDish dish, int pos) {
        final CharSequence[] opts = { ctx.getString(R.string.edit), ctx.getString(R.string.delete) };
        AlertDialog.Builder b = new AlertDialog.Builder(ctx);
        b.setTitle(dish.getTitle() != null ? dish.getTitle() : "");
        b.setItems(opts, (dialog, which) -> {
            if (which == 0) {
                // Edit
                Intent it = new Intent(ctx, AddMenuItemActivity.class);
                it.putExtra(AddMenuItemActivity.EXTRA_MENU_DISH, dish);
                it.putExtra(AddMenuItemActivity.EXTRA_CATEGORY_ID, dish.getCategoryId());
                // if ctx is not an Activity, need FLAG_ACTIVITY_NEW_TASK
                if (!(ctx instanceof Activity)) it.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                ctx.startActivity(it);
            } else if (which == 1) {
                // Delete with confirmation
                new AlertDialog.Builder(ctx)
                        .setTitle(ctx.getString(R.string.confirm_delete_title))
                        .setMessage(ctx.getString(R.string.confirm_delete_message, dish.getTitle() != null ? dish.getTitle() : ""))
                        .setPositiveButton(ctx.getString(R.string.yes), (dlg, w) -> {
                            // delete on background thread
                            new Thread(() -> {
                                int rows = db.deleteMenuDishById(dish.getId());
                                // update UI on main thread
                                if (ctx instanceof Activity) {
                                    ((Activity) ctx).runOnUiThread(() -> {
                                        if (rows > 0) {
                                            // remove from list and notify
                                            if (pos >= 0 && pos < items.size()) {
                                                items.remove(pos);
                                                notifyItemRemoved(pos);
                                            } else {
                                                notifyDataSetChanged();
                                            }
                                            Toast.makeText(ctx, R.string.toast_delete_success, Toast.LENGTH_SHORT).show();
                                        } else {
                                            Toast.makeText(ctx, R.string.toast_delete_failed, Toast.LENGTH_SHORT).show();
                                        }
                                    });
                                } else {
                                    // fallback: post Toast via UI thread using runOnUiThread of an Activity is not possible here,
                                    // so just rely on starting with application context (showing Toast from background thread may work but not ideal).
                                    if (rows > 0) {
                                        Toast.makeText(ctx, ctx.getString(R.string.toast_delete_success), Toast.LENGTH_SHORT).show();
                                    } else {
                                        Toast.makeText(ctx, ctx.getString(R.string.toast_delete_failed), Toast.LENGTH_SHORT).show();
                                    }
                                }
                            }).start();
                        })
                        .setNegativeButton(ctx.getString(R.string.no), null)
                        .show();
            }
        });
        b.show();
    }

    @Override
    public int getItemCount() {
        return items.size();
    }
}
