package com.example.appadminapp.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.PopupMenu;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.example.appadminapp.R;
import com.example.appadminapp.models.User;

import java.util.ArrayList;
import java.util.List;

/**
 * UserAdapter: hiển thị danh sách User. Gọi listener.onEdit/onDelete khi chọn menu.
 */
public class UserAdapter extends RecyclerView.Adapter<UserAdapter.VH> {

    private final Context context;
    private final List<User> items = new ArrayList<>();
    private OnUserClickListener listener;

    public interface OnUserClickListener {
        void onUserClick(User user, int position);
        void onEdit(User user, int position);
        void onDelete(User user, int position);
    }

    public UserAdapter(Context context) {
        this.context = context;
    }

    public void setOnUserClickListener(OnUserClickListener l) { this.listener = l; }

    public void setUsers(List<User> users) {
        items.clear();
        if (users != null) items.addAll(users);
        notifyDataSetChanged();
    }

    public void addUser(User u) {
        items.add(u);
        notifyItemInserted(items.size() - 1);
    }

    public void removeAt(int pos) {
        if (pos < 0 || pos >= items.size()) return;
        items.remove(pos);
        notifyItemRemoved(pos);
    }

    public void updateAt(int pos, User u) {
        if (pos < 0 || pos >= items.size()) return;
        items.set(pos, u);
        notifyItemChanged(pos);
    }

    public User getAt(int pos) {
        if (pos < 0 || pos >= items.size()) return null;
        return items.get(pos);
    }

    @Override
    public VH onCreateViewHolder(ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.item_staff, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(VH holder, int position) {
        User u = items.get(position);
        holder.tvName.setText(u.getFullName() != null && !u.getFullName().isEmpty() ? u.getFullName() : u.getUsername());
        holder.tvRole.setText(u.getRole() != null ? u.getRole() : "Nhân viên");
        String contact = "";
        if (u.getPhone() != null && !u.getPhone().isEmpty()) contact += u.getPhone();
        if (u.getEmail() != null && !u.getEmail().isEmpty()) {
            if (!contact.isEmpty()) contact += " - ";
            contact += u.getEmail();
        }
        holder.tvPhoneEmail.setText(contact);

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onUserClick(u, holder.getAdapterPosition());
        });

        holder.ivMore.setOnClickListener(v -> {
            PopupMenu popup = new PopupMenu(context, holder.ivMore);
            popup.getMenu().add(0, 0, 0, "Sửa");
            popup.getMenu().add(0, 1, 1, "Xóa");
            popup.setOnMenuItemClickListener((MenuItem item) -> {
                if (listener == null) return false;
                int id = item.getItemId();
                if (id == 0) {
                    listener.onEdit(u, holder.getAdapterPosition());
                    return true;
                } else if (id == 1) {
                    listener.onDelete(u, holder.getAdapterPosition());
                    return true;
                }
                return false;
            });
            popup.show();
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        ImageView ivAvatar, ivMore;
        TextView tvName, tvRole, tvPhoneEmail;
        VH(View itemView) {
            super(itemView);
            ivAvatar = itemView.findViewById(R.id.iv_avatar);
            ivMore = itemView.findViewById(R.id.iv_more);
            tvName = itemView.findViewById(R.id.tv_name);
            tvRole = itemView.findViewById(R.id.tv_role);
            tvPhoneEmail = itemView.findViewById(R.id.tv_phone_email);
        }
    }
}