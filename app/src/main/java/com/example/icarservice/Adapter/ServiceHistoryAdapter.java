package com.example.icarservice.Adapter;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.icarservice.Database.Appointment;
import com.example.icarservice.R;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ServiceHistoryAdapter extends RecyclerView.Adapter<ServiceHistoryAdapter.AppointmentViewHolder> {
    private List<Appointment> appointments;

    public ServiceHistoryAdapter() {
        this.appointments = new ArrayList<>();
    }

    public void updateData(List<Appointment> newAppointments) {
        this.appointments = newAppointments;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public AppointmentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_service_history, parent, false);
        return new AppointmentViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull AppointmentViewHolder holder, int position) {
        Appointment appointment = appointments.get(position);
        holder.bind(appointment);
    }

    @Override
    public int getItemCount() {
        return appointments.size();
    }

    static class AppointmentViewHolder extends RecyclerView.ViewHolder {
        private TextView tvServiceType, tvDate, tvStation, tvStatus, tvComment;

        public AppointmentViewHolder(@NonNull View itemView) {
            super(itemView);
            tvServiceType = itemView.findViewById(R.id.tvServiceType);
            tvDate = itemView.findViewById(R.id.tvDate);
            tvStation = itemView.findViewById(R.id.tvStation);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            tvComment = itemView.findViewById(R.id.tvComment);
        }

        public void bind(Appointment appointment) {
            // Тип услуги
            tvServiceType.setText(appointment.serviceType != null ?
                    appointment.serviceType : "Обслуживание");

            // Дата записи
            String dateStr = new SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())
                    .format(new Date(appointment.appointmentDate));
            tvDate.setText(dateStr);

            // Статус (определяем по дате)
            String status = determineStatus(appointment.appointmentDate);
            tvStatus.setText(status);
            tvStatus.setTextColor(getStatusColor(status));

            // Комментарий
            if (appointment.comment != null && !appointment.comment.isEmpty()) {
                tvComment.setText(appointment.comment);
                tvComment.setVisibility(View.VISIBLE);
            } else {
                tvComment.setVisibility(View.GONE);
            }

            // Для СТО показываем ID, так как у нас нет доступа к базе здесь
            tvStation.setText("СТО #" + appointment.stationId);

            // Устанавливаем отступы для лучшего вида
            itemView.setPadding(
                    itemView.getContext().getResources().getDimensionPixelSize(R.dimen.history_item_padding),
                    itemView.getContext().getResources().getDimensionPixelSize(R.dimen.history_item_padding),
                    itemView.getContext().getResources().getDimensionPixelSize(R.dimen.history_item_padding),
                    itemView.getContext().getResources().getDimensionPixelSize(R.dimen.history_item_padding)
            );
        }

        private String determineStatus(long appointmentDate) {
            long now = System.currentTimeMillis();
            if (appointmentDate > now) {
                return "Запланировано";
            } else if (appointmentDate <= now && appointmentDate >= now - 86400000) {
                return "Сегодня";
            } else {
                return "Выполнено";
            }
        }

        private int getStatusColor(String status) {
            switch (status) {
                case "Запланировано":
                    return Color.parseColor("#FF9800");
                case "Сегодня":
                    return Color.parseColor("#4CAF50");
                case "Выполнено":
                    return Color.parseColor("#2196F3");
                default:
                    return Color.parseColor("#757575");
            }
        }
    }
}