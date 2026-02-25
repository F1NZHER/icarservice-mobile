package com.example.icarservice.Adapter;

import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.icarservice.Database.User;
import com.example.icarservice.R;

import java.util.List;

public class UsersAdapter extends RecyclerView.Adapter<UsersAdapter.UserViewHolder> {

    private List<User> userList;
    private OnUserActionListener listener;

    public interface OnUserActionListener {
        void onEditUser(User user);
        void onBlockUser(User user, boolean block);
        void onDeleteUser(User user);
        void onManageCars(User user);
    }
    public UsersAdapter(List<User> userList, OnUserActionListener listener) {
        this.userList = userList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public UserViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_user, parent, false);
        return new UserViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull UserViewHolder holder, int position) {
        User user = userList.get(position);
        holder.bind(user);

    }

    @Override
    public int getItemCount() {
        return userList.size();
    }

    class UserViewHolder extends RecyclerView.ViewHolder {
        private TextView tvUserName, tvUserPhone, tvUserRole;
        private Button btnEdit, btnDelete, btnBlock, btnUnblock, btnCars;

        UserViewHolder(@NonNull View itemView) {
            super(itemView);
            tvUserName = itemView.findViewById(R.id.tvUserName);
            tvUserPhone = itemView.findViewById(R.id.tvUserPhone);
            tvUserRole = itemView.findViewById(R.id.tvUserRole);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
            btnBlock = itemView.findViewById(R.id.btnBlock);
            btnUnblock = itemView.findViewById(R.id.btnUnblock);
            btnCars = itemView.findViewById(R.id.btnCars);

        }

        void bind(User user) {
            tvUserName.setText(user.name);
            tvUserPhone.setText(user.phoneNumber);
            tvUserRole.setText(user.role != null ? user.role : "CLIENT");
            btnCars.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onManageCars(user);
                }
            });
            // Настройка кнопок блокировки
            if (user.isActive) {
                btnBlock.setVisibility(View.VISIBLE);
                btnUnblock.setVisibility(View.GONE);
                btnBlock.setOnClickListener(v -> {
                    if (listener != null) {
                        listener.onBlockUser(user, true);
                    }
                });
            } else {
                btnBlock.setVisibility(View.GONE);
                btnUnblock.setVisibility(View.VISIBLE);
                btnUnblock.setOnClickListener(v -> {
                    if (listener != null) {
                        listener.onBlockUser(user, false);
                    }
                });
            }

            btnEdit.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onEditUser(user);
                }
            });

            btnDelete.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onDeleteUser(user);
                }
            });

            btnCars.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onManageCars(user);
                }
            });
        }
    }
}