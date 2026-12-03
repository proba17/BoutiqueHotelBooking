package com.example.boutiquehotelbooking.ui.admin;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.boutiquehotelbooking.R;
import com.example.boutiquehotelbooking.data.database.entity.User;

import java.util.ArrayList;
import java.util.List;

public class AdminUserAdapter
        extends RecyclerView.Adapter<AdminUserAdapter.UserViewHolder> {

    private final List<User> users = new ArrayList<>();
    private final OnUserActionListener listener;

    public interface OnUserActionListener {
        void onUserSelected(User user);
    }

    public AdminUserAdapter(OnUserActionListener listener) {
        this.listener = listener;
    }

    public void setUsers(List<User> newUsers) {
        users.clear();

        if (newUsers != null) {
            users.addAll(newUsers);
        }

        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public UserViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent,
            int viewType
    ) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_admin_user, parent, false);

        return new UserViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull UserViewHolder holder,
            int position
    ) {
        User user = users.get(position);

        holder.tvName.setText(user.getUsername());
        holder.tvEmail.setText(user.getEmail());

        String role = user.getRole();

        holder.tvRole.setText(
                "ADMIN".equals(role)
                        ? "Администратор"
                        : "Покупатель"
        );

        View.OnClickListener openRoleDialog = v -> {
            if (listener != null) {
                listener.onUserSelected(user);
            } else {
                Toast.makeText(
                        v.getContext(),
                        "Обработчик изменения роли не подключён",
                        Toast.LENGTH_SHORT
                ).show();
            }
        };

        holder.btnChangeRole.setOnClickListener(openRoleDialog);

        // Нажатие на карточку пользователя также открывает выбор роли.
        holder.itemView.setOnClickListener(openRoleDialog);
    }

    @Override
    public int getItemCount() {
        return users.size();
    }

    static class UserViewHolder extends RecyclerView.ViewHolder {

        final TextView tvName;
        final TextView tvEmail;
        final TextView tvRole;
        final Button btnChangeRole;

        UserViewHolder(@NonNull View itemView) {
            super(itemView);

            tvName = itemView.findViewById(R.id.tv_user_name);
            tvEmail = itemView.findViewById(R.id.tv_user_email);
            tvRole = itemView.findViewById(R.id.tv_user_role);
            btnChangeRole = itemView.findViewById(R.id.btn_change_role);
        }
    }
}
