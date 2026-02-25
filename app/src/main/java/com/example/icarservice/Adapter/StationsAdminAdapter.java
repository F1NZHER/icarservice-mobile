package com.example.icarservice.Adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import com.example.icarservice.Database.ServiceStation;
import com.example.icarservice.R;

import java.util.List;

public class StationsAdminAdapter extends RecyclerView.Adapter<StationsAdminAdapter.StationViewHolder> {

    private List<ServiceStation> stationList;
    private OnStationActionListener listener;

    public interface OnStationActionListener {
        void onEditStation(ServiceStation station);
        void onDeleteStation(ServiceStation station);
        void onToggleActive(ServiceStation station, boolean isActive);
    }

    public StationsAdminAdapter(List<ServiceStation> stationList, OnStationActionListener listener) {
        this.stationList = stationList;
        this.listener = listener;
    }

    public void updateData(List<ServiceStation> newList) {
        this.stationList = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public StationViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_station_admin, parent, false);
        return new StationViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull StationViewHolder holder, int position) {
        ServiceStation station = stationList.get(position);
        holder.bind(station);
    }

    @Override
    public int getItemCount() {
        return stationList.size();
    }

    class StationViewHolder extends RecyclerView.ViewHolder {
        private TextView tvAddress, tvCoordinates, tvStatus;
        private Button btnEdit, btnDelete, btnToggleActive;
        private CardView cardView;

        StationViewHolder(@NonNull View itemView) {
            super(itemView);
            tvAddress = itemView.findViewById(R.id.tvAddress);
            tvCoordinates = itemView.findViewById(R.id.tvCoordinates);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
            btnToggleActive = itemView.findViewById(R.id.btnToggleActive);
            cardView = itemView.findViewById(R.id.cardView);
        }

        void bind(ServiceStation station) {
            tvAddress.setText(station.address);
            tvCoordinates.setText(String.format("Широта: %.6f, Долгота: %.6f",
                    station.latitude, station.longitude));

            if (station.isActive) {
                tvStatus.setText("Активно");
                tvStatus.setTextColor(itemView.getContext().getColor(android.R.color.holo_green_dark));
                btnToggleActive.setText("Деактивировать");
                cardView.setCardBackgroundColor(itemView.getContext().getColor(android.R.color.white));
            } else {
                tvStatus.setText("Неактивно");
                tvStatus.setTextColor(itemView.getContext().getColor(android.R.color.holo_red_dark));
                btnToggleActive.setText("Активировать");
                cardView.setCardBackgroundColor(itemView.getContext().getColor(android.R.color.background_light));
            }

            btnEdit.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onEditStation(station);
                }
            });

            btnDelete.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onDeleteStation(station);
                }
            });

            btnToggleActive.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onToggleActive(station, !station.isActive);
                }
            });
        }
    }
}