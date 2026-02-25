package com.example.icarservice.Adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.icarservice.R;
import com.example.icarservice.Database.Service;

import java.util.ArrayList;
import java.util.List;

public class SimpleServicesAdapter extends RecyclerView.Adapter<SimpleServicesAdapter.ServiceViewHolder> {

    private List<Service> servicesList;
    private List<Service> selectedServices;
    private OnServiceSelectionListener selectionListener;

    public interface OnServiceSelectionListener {
        void onServiceSelectionChanged(List<Service> selectedServices, double totalPrice);
    }

    public SimpleServicesAdapter(List<Service> servicesList) {
        this.servicesList = servicesList != null ? servicesList : new ArrayList<>();
        this.selectedServices = new ArrayList<>();
    }

    public void setOnServiceSelectionListener(OnServiceSelectionListener listener) {
        this.selectionListener = listener;
    }

    public void updateData(List<Service> newServicesList) {
        this.servicesList = newServicesList != null ? newServicesList : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ServiceViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_service_simple, parent, false);
        return new ServiceViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ServiceViewHolder holder, int position) {
        Service service = servicesList.get(position);
        holder.bind(service);
    }

    @Override
    public int getItemCount() {
        return servicesList.size();
    }

    private boolean isServiceSelected(Service service) {
        for (Service selected : selectedServices) {
            if (selected.serviceId == service.serviceId) {
                return true;
            }
        }
        return false;
    }

    private double calculateTotalPrice() {
        double total = 0;
        for (Service service : selectedServices) {
            total += service.basePrice;
        }
        return total;
    }

    public List<Service> getSelectedServices() {
        return new ArrayList<>(selectedServices);
    }

    public void clearSelection() {
        selectedServices.clear();
        notifyDataSetChanged();
    }

    class ServiceViewHolder extends RecyclerView.ViewHolder {
        private TextView tvServiceName, tvServiceCategory, tvServicePrice, tvServiceDuration;
        private Button btnAddService;

        public ServiceViewHolder(@NonNull View itemView) {
            super(itemView);
            tvServiceName = itemView.findViewById(R.id.tvServiceName);
            tvServiceCategory = itemView.findViewById(R.id.tvServiceCategory);
            tvServicePrice = itemView.findViewById(R.id.tvServicePrice);
            tvServiceDuration = itemView.findViewById(R.id.tvServiceDuration);
            btnAddService = itemView.findViewById(R.id.btnAddService);
        }

        public void bind(Service service) {
            if (service == null) return;

            tvServiceName.setText(service.serviceName != null ? service.serviceName : "Неизвестная услуга");
            tvServiceCategory.setText(service.category != null ? service.category : "Без категории");

            int price = (int) Math.round(service.basePrice);
            int duration = (int) Math.round(service.estimatedDuration);

            tvServicePrice.setText(price + " руб");
            tvServiceDuration.setText(duration + " мин");

            // Проверяем, выбрана ли услуга
            boolean isSelected = isServiceSelected(service);
            btnAddService.setEnabled(!isSelected);
            btnAddService.setText(isSelected ? "Добавлено" : "Добавить");

            btnAddService.setOnClickListener(v -> {
                if (!isServiceSelected(service)) {
                    selectedServices.add(service);
                    notifyDataSetChanged();

                    if (selectionListener != null) {
                        double totalPrice = calculateTotalPrice();
                        selectionListener.onServiceSelectionChanged(selectedServices, totalPrice);
                    }
                }
            });
        }
    }
}