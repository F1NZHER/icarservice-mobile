package com.example.icarservice.Adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.icarservice.R;
import com.example.icarservice.Database.Service;

import java.util.List;

public class ServicesHorizontalAdapter extends RecyclerView.Adapter<ServicesHorizontalAdapter.ServiceViewHolder> {

    private List<Service> servicesList;

    public ServicesHorizontalAdapter(List<Service> servicesList) {
        this.servicesList = servicesList;
    }

    @NonNull
    @Override
    public ServiceViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_service_card, parent, false);
        return new ServiceViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ServiceViewHolder holder, int position) {
        Service service = servicesList.get(position);
        holder.bind(service);
    }

    @Override
    public int getItemCount() {
        return servicesList != null ? servicesList.size() : 0;
    }

    public void updateData(List<Service> newServicesList) {
        this.servicesList = newServicesList;
        notifyDataSetChanged();
    }

    static class ServiceViewHolder extends RecyclerView.ViewHolder {
        private TextView tvServiceEmoji, tvServiceName, tvServiceCategory,
                tvServiceDescription, tvServiceDuration, tvServicePrice;

        public ServiceViewHolder(@NonNull View itemView) {
            super(itemView);
            tvServiceEmoji = itemView.findViewById(R.id.tvServiceEmoji);
            tvServiceName = itemView.findViewById(R.id.tvServiceName);
            tvServiceCategory = itemView.findViewById(R.id.tvServiceCategory);
            tvServiceDescription = itemView.findViewById(R.id.tvServiceDescription);
            tvServiceDuration = itemView.findViewById(R.id.tvServiceDuration);
            tvServicePrice = itemView.findViewById(R.id.tvServicePrice);
        }

        public void bind(Service service) {
            if (service != null) {
                tvServiceName.setText(service.serviceName != null ? service.serviceName : "");
                tvServiceCategory.setText(service.category != null ? service.category : "");
                tvServiceDescription.setText(service.description != null ? service.description : "");

                int duration = (int) Math.round(service.estimatedDuration);
                int price = (int) Math.round(service.basePrice);

                tvServiceDuration.setText(duration + " мин");
                tvServicePrice.setText(price + " руб");

                // Set appropriate emoji based on service category
                String emoji = getEmojiForCategory(service.category);
                tvServiceEmoji.setText(emoji);
            }
        }

        private String getEmojiForCategory(String category) {
            if (category == null) return "🔧";

            switch (category) {
                case "Техническое обслуживание":
                    return "🔧";
                case "Замена жидкостей":
                    return "⚗️";
                case "Ремонт двигателя":
                    return "🚗";
                case "Тормозная система":
                    return "🛑";
                case "Ходовая часть":
                    return "🛞";
                case "Шины и колеса":
                    return "🌀";
                case "Электрика":
                    return "🔌";
                case "Кузовной ремонт":
                    return "🎨";
                case "Кондиционер":
                    return "❄️";
                default:
                    return "🔧";
            }
        }
    }
}