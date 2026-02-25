package com.example.icarservice.Adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.example.icarservice.Database.Service;
import com.example.icarservice.R;

import java.util.List;

public class ServicesAdminAdapter extends RecyclerView.Adapter<ServicesAdminAdapter.ServiceViewHolder> {

    private List<Service> serviceList;
    private OnServiceActionListener listener;

    public interface OnServiceActionListener {
        void onEditService(Service service);
        void onDeleteService(Service service);
        void onToggleActive(Service service, boolean isActive);
    }

    public ServicesAdminAdapter(List<Service> serviceList, OnServiceActionListener listener) {
        this.serviceList = serviceList;
        this.listener = listener;
    }

    public void updateData(List<Service> newList) {
        this.serviceList = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ServiceViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_service_admin, parent, false);
        return new ServiceViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ServiceViewHolder holder, int position) {
        Service service = serviceList.get(position);
        holder.bind(service);
    }

    @Override
    public int getItemCount() {
        return serviceList.size();
    }

    class ServiceViewHolder extends RecyclerView.ViewHolder {
        private TextView tvServiceName, tvServiceCategory, tvServiceDescription,
                tvServiceDuration, tvServicePrice, tvServiceStatus;
        private Button btnEdit, btnDelete, btnToggleActive;
        private CardView cardView;

        ServiceViewHolder(@NonNull View itemView) {
            super(itemView);
            tvServiceName = itemView.findViewById(R.id.tvServiceName);
            tvServiceCategory = itemView.findViewById(R.id.tvServiceCategory);
            tvServiceDescription = itemView.findViewById(R.id.tvServiceDescription);
            tvServiceDuration = itemView.findViewById(R.id.tvServiceDuration);
            tvServicePrice = itemView.findViewById(R.id.tvServicePrice);
            tvServiceStatus = itemView.findViewById(R.id.tvServiceStatus);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
            btnToggleActive = itemView.findViewById(R.id.btnToggleActive);
            cardView = itemView.findViewById(R.id.cardView);
        }

        void bind(Service service) {
            if (service == null) return;

            tvServiceName.setText(service.serviceName != null ? service.serviceName : "");
            tvServiceCategory.setText(service.category != null ? service.category : "");
            tvServiceDescription.setText(service.description != null ? service.description : "");
            tvServiceDuration.setText(service.estimatedDuration + " мин");
            tvServicePrice.setText(String.format("%.0f руб", service.basePrice));

            // Статус услуги с проверкой на null
            if (tvServiceStatus != null) {
                if (service.isActive) {
                    tvServiceStatus.setText("Активна");
                    tvServiceStatus.setTextColor(itemView.getContext().getColor(android.R.color.holo_green_dark));
                    if (btnToggleActive != null) {
                        btnToggleActive.setText("Деактивировать");
                        btnToggleActive.setBackgroundTintList(
                                itemView.getContext().getColorStateList(android.R.color.holo_orange_dark));
                    }
                    if (cardView != null) {
                        cardView.setCardBackgroundColor(itemView.getContext().getColor(android.R.color.white));
                    }
                } else {
                    tvServiceStatus.setText("Неактивна");
                    tvServiceStatus.setTextColor(itemView.getContext().getColor(android.R.color.holo_red_dark));
                    if (btnToggleActive != null) {
                        btnToggleActive.setText("Активировать");
                        btnToggleActive.setBackgroundTintList(
                                itemView.getContext().getColorStateList(android.R.color.holo_green_dark));
                    }
                    if (cardView != null) {
                        cardView.setCardBackgroundColor(itemView.getContext().getColor(android.R.color.background_light));
                    }
                }
            }

            if (btnEdit != null) {
                btnEdit.setOnClickListener(v -> {
                    if (listener != null) {
                        listener.onEditService(service);
                    }
                });
            }

            if (btnDelete != null) {
                btnDelete.setOnClickListener(v -> {
                    if (listener != null) {
                        listener.onDeleteService(service);
                    }
                });
            }

            if (btnToggleActive != null) {
                btnToggleActive.setOnClickListener(v -> {
                    if (listener != null) {
                        listener.onToggleActive(service, !service.isActive);
                    }
                });
            }
        }
    }
}