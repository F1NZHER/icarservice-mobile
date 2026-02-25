package com.example.icarservice.Adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.icarservice.Database.Car;
import com.example.icarservice.Database.User;
import com.example.icarservice.R;

import java.util.List;

public class CarsForUserAdapter extends RecyclerView.Adapter<CarsForUserAdapter.CarViewHolder> {

    private List<Car> carList;
    private OnCarActionListener listener;
    private User user;

    public interface OnCarActionListener {
        void onAddCar(User user);
        void onEditCar(Car car);
        void onDeleteCar(Car car);
    }

    public CarsForUserAdapter(List<Car> carList, OnCarActionListener listener, User user) {
        this.carList = carList;
        this.listener = listener;
        this.user = user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public void updateData(List<Car> newList) {
        this.carList = newList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public CarViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_car_admin, parent, false);
        return new CarViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CarViewHolder holder, int position) {
        Car car = carList.get(position);
        holder.bind(car);
    }

    @Override
    public int getItemCount() {
        return carList.size();
    }

    class CarViewHolder extends RecyclerView.ViewHolder {
        private TextView tvCarName, tvLicensePlate, tvVinNumber;
        private Button btnEdit, btnDelete, btnAdd;

        CarViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCarName = itemView.findViewById(R.id.tvCarName);
            tvLicensePlate = itemView.findViewById(R.id.tvLicensePlate);
            tvVinNumber = itemView.findViewById(R.id.tvVinNumber);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
            btnAdd = itemView.findViewById(R.id.btnAdd);
        }

        void bind(Car car) {
            btnAdd.setVisibility(View.GONE);
            tvCarName.setText(car.carName);
            tvLicensePlate.setText(car.licensePlate);
            tvVinNumber.setText("VIN: " + (car.vinNumber == null || car.vinNumber.isEmpty() ? "не указан" : car.vinNumber));

            btnEdit.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onEditCar(car);
                }
            });

            btnDelete.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onDeleteCar(car);
                }
            });

            btnAdd.setOnClickListener(v -> {
                if (listener != null && user != null) {
                    listener.onAddCar(user);
                }
            });

            // Показываем кнопку добавления только в последнем элементе
            btnAdd.setVisibility(getAdapterPosition() == carList.size() - 1 ? View.VISIBLE : View.GONE);
        }
    }
}