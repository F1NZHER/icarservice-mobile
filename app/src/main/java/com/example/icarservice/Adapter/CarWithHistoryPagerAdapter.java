package com.example.icarservice.Adapter;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.icarservice.Database.AppDatabase;
import com.example.icarservice.Database.Appointment;
import com.example.icarservice.Activity.AppointmentActivity;
import com.example.icarservice.Database.Car;
import com.example.icarservice.Manager.SessionManager;
import com.example.icarservice.R;

import java.io.File;
import java.util.List;

public class CarWithHistoryPagerAdapter extends RecyclerView.Adapter<CarWithHistoryPagerAdapter.CarWithHistoryViewHolder> {

    private List<Car> carList;
    private OnCarActionListener onCarActionListener;
    private AppDatabase database;
    private Context context;
    private SessionManager sessionManager;

    public interface OnCarActionListener {
        void onEditCar(Car car);
        void onDeleteCar(Car car);
    }

    // Исправленный конструктор - добавляем Context
    public CarWithHistoryPagerAdapter(List<Car> carList, OnCarActionListener listener, AppDatabase database, Context context) {
        this.carList = carList;
        this.onCarActionListener = listener;
        this.database = database;
        this.context = context;
        this.sessionManager = new SessionManager(context);
    }

    @NonNull
    @Override
    public CarWithHistoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_car_with_history, parent, false);

        ViewGroup.LayoutParams layoutParams = new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        );
        view.setLayoutParams(layoutParams);

        return new CarWithHistoryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CarWithHistoryViewHolder holder, int position) {
        Car car = carList.get(position);
        holder.bind(car);
    }

    @Override
    public int getItemCount() {
        return carList.size();
    }

    public void updateData(List<Car> newCarList) {
        this.carList = newCarList;
        notifyDataSetChanged();
    }

    class CarWithHistoryViewHolder extends RecyclerView.ViewHolder {
        private TextView tvCarName, tvLicensePlate, tvVinNumber;
        private ImageView ivCarPhoto;
        private ImageView btnEdit, btnDelete;
        private RecyclerView rvServiceHistory;
        private TextView tvNoHistory;
        private Button btnAddAppointment;
        private ServiceHistoryAdapter historyAdapter;
        private View adminButtonsContainer;

        public CarWithHistoryViewHolder(@NonNull View itemView) {
            super(itemView);

            tvCarName = itemView.findViewById(R.id.tvCarName);
            tvLicensePlate = itemView.findViewById(R.id.tvLicensePlate);
            tvVinNumber = itemView.findViewById(R.id.tvVinNumber);
            ivCarPhoto = itemView.findViewById(R.id.ivCarPhoto);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
            adminButtonsContainer = itemView.findViewById(R.id.adminButtonsContainer);
            rvServiceHistory = itemView.findViewById(R.id.rvServiceHistory);
            tvNoHistory = itemView.findViewById(R.id.tvNoHistory);
            btnAddAppointment = itemView.findViewById(R.id.btnAddAppointment);

            historyAdapter = new ServiceHistoryAdapter();
            LinearLayoutManager layoutManager = new LinearLayoutManager(itemView.getContext());
            rvServiceHistory.setLayoutManager(layoutManager);
            rvServiceHistory.setAdapter(historyAdapter);

            setupListeners();
        }

        private void setupListeners() {
            // Кнопки редактирования/удаления видны только админу
            if (sessionManager != null && sessionManager.isAdmin()) {
                if (adminButtonsContainer != null) {
                    adminButtonsContainer.setVisibility(View.VISIBLE);
                }

                if (btnEdit != null) {
                    btnEdit.setOnClickListener(v -> {
                        int position = getBindingAdapterPosition();
                        if (onCarActionListener != null && position != RecyclerView.NO_POSITION) {
                            onCarActionListener.onEditCar(carList.get(position));
                        }
                    });
                }

                if (btnDelete != null) {
                    btnDelete.setOnClickListener(v -> {
                        int position = getBindingAdapterPosition();
                        if (onCarActionListener != null && position != RecyclerView.NO_POSITION) {
                            onCarActionListener.onDeleteCar(carList.get(position));
                        }
                    });
                }
            } else {
                // Для клиента скрываем админские кнопки
                if (adminButtonsContainer != null) {
                    adminButtonsContainer.setVisibility(View.GONE);
                }
            }

            // Кнопка записи доступна всем
            if (btnAddAppointment != null) {
                btnAddAppointment.setOnClickListener(v -> {
                    int position = getBindingAdapterPosition();
                    if (position != RecyclerView.NO_POSITION) {
                        Car car = carList.get(position);
                        openAppointmentActivity(car);
                    }
                });
            }
        }

        public void bind(Car car) {
            if (tvCarName != null) {
                tvCarName.setText(car.carName);
            }
            if (tvLicensePlate != null) {
                tvLicensePlate.setText(car.licensePlate);
            }
            if (tvVinNumber != null) {
                tvVinNumber.setText(car.vinNumber);
            }

            // Загрузка фото автомобиля
            if (ivCarPhoto != null) {
                if (car.photoPath != null && !car.photoPath.isEmpty()) {
                    File imgFile = new File(car.photoPath);
                    if (imgFile.exists()) {
                        ivCarPhoto.setImageURI(Uri.fromFile(imgFile));
                    } else {
                        ivCarPhoto.setImageResource(R.drawable.ic_car_placeholder);
                    }
                } else {
                    ivCarPhoto.setImageResource(R.drawable.ic_car_placeholder);
                }
            }

            // Загрузка истории обслуживания для этого автомобиля
            loadServiceHistory(car.carId);
        }

        private void loadServiceHistory(int carId) {
            new Thread(() -> {
                try {
                    List<Appointment> appointments = database.appointmentDao().getAppointmentsByCarId(carId);

                    ((Activity) itemView.getContext()).runOnUiThread(() -> {
                        if (appointments != null && !appointments.isEmpty()) {
                            if (historyAdapter != null) {
                                historyAdapter.updateData(appointments);
                            }
                            if (rvServiceHistory != null) {
                                rvServiceHistory.setVisibility(View.VISIBLE);
                            }
                            if (tvNoHistory != null) {
                                tvNoHistory.setVisibility(View.GONE);
                            }
                        } else {
                            if (rvServiceHistory != null) {
                                rvServiceHistory.setVisibility(View.GONE);
                            }
                            if (tvNoHistory != null) {
                                tvNoHistory.setVisibility(View.VISIBLE);
                            }
                        }
                    });
                } catch (Exception e) {
                    e.printStackTrace();
                    ((Activity) itemView.getContext()).runOnUiThread(() -> {
                        if (rvServiceHistory != null) {
                            rvServiceHistory.setVisibility(View.GONE);
                        }
                        if (tvNoHistory != null) {
                            tvNoHistory.setVisibility(View.VISIBLE);
                        }
                    });
                }
            }).start();
        }

        private void openAppointmentActivity(Car car) {
            try {
                Intent intent = new Intent(itemView.getContext(), AppointmentActivity.class);
                intent.putExtra("selected_car_id", car.carId);
                itemView.getContext().startActivity(intent);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}