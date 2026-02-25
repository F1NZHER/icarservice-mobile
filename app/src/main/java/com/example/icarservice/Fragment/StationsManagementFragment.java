package com.example.icarservice.Fragment;

import android.app.AlertDialog;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.icarservice.Adapter.StationsAdminAdapter;
import com.example.icarservice.Database.AppDatabase;
import com.example.icarservice.Database.ServiceStation;
import com.example.icarservice.Manager.SessionManager;
import com.example.icarservice.R;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

public class StationsManagementFragment extends Fragment {

    private static final String TAG = "StationsManagementFragment";

    private RecyclerView recyclerView;
    private StationsAdminAdapter adapter;
    private List<ServiceStation> stationsList;
    private ProgressBar progressBar;
    private TextView tvEmpty;
    private FloatingActionButton fabAdd;
    private Button btnBack;

    private AppDatabase database;
    private SessionManager sessionManager;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_stations_management, container, false);

        database = AppDatabase.getDatabase(requireContext());
        sessionManager = new SessionManager(requireContext());

        if (!sessionManager.isAdmin()) {
            Toast.makeText(requireContext(), "Доступ запрещен", Toast.LENGTH_LONG).show();
            return view;
        }

        initViews(view);
        setupRecyclerView();
        setupListeners();
        loadStations();

        return view;
    }

    private void initViews(View view) {
        recyclerView = view.findViewById(R.id.recyclerView);
        progressBar = view.findViewById(R.id.progressBar);
        tvEmpty = view.findViewById(R.id.tvEmpty);
        fabAdd = view.findViewById(R.id.fabAdd);
        btnBack = view.findViewById(R.id.btnBack);
    }

    private void setupRecyclerView() {
        stationsList = new ArrayList<>();
        adapter = new StationsAdminAdapter(stationsList, new StationsAdminAdapter.OnStationActionListener() {
            @Override
            public void onEditStation(ServiceStation station) {
                showEditStationDialog(station);
            }

            @Override
            public void onDeleteStation(ServiceStation station) {
                showDeleteStationDialog(station);
            }

            @Override
            public void onToggleActive(ServiceStation station, boolean isActive) {
                toggleStationActive(station, isActive);
            }
        });

        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerView.setAdapter(adapter);
    }

    private void setupListeners() {
        fabAdd.setOnClickListener(v -> showAddStationDialog());

        btnBack.setOnClickListener(v ->
                requireActivity().getSupportFragmentManager().popBackStack());
    }

    private void loadStations() {
        showLoading(true);

        new Thread(() -> {
            try {
                List<ServiceStation> stations = database.serviceStationDao().getAll();

                new Handler(Looper.getMainLooper()).post(() -> {
                    showLoading(false);
                    stationsList.clear();
                    stationsList.addAll(stations);
                    adapter.updateData(stationsList);

                    if (stationsList.isEmpty()) {
                        tvEmpty.setVisibility(View.VISIBLE);
                        recyclerView.setVisibility(View.GONE);
                    } else {
                        tvEmpty.setVisibility(View.GONE);
                        recyclerView.setVisibility(View.VISIBLE);
                    }
                });
            } catch (Exception e) {
                Log.e(TAG, "Error loading stations: " + e.getMessage(), e);
                new Handler(Looper.getMainLooper()).post(() -> {
                    showLoading(false);
                    Toast.makeText(getContext(), "Ошибка загрузки СТО", Toast.LENGTH_SHORT).show();
                });
            }
        }).start();
    }

    private void showAddStationDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        View dialogView = LayoutInflater.from(requireContext())
                .inflate(R.layout.dialog_station_edit, null);
        builder.setView(dialogView);

        TextView tvTitle = dialogView.findViewById(R.id.tvDialogTitle);
        EditText etAddress = dialogView.findViewById(R.id.etAddress);
        EditText etLatitude = dialogView.findViewById(R.id.etLatitude);
        EditText etLongitude = dialogView.findViewById(R.id.etLongitude);
        Button btnSave = dialogView.findViewById(R.id.btnSave);
        Button btnCancel = dialogView.findViewById(R.id.btnCancel);

        tvTitle.setText("Добавить СТО");

        AlertDialog dialog = builder.create();

        btnSave.setOnClickListener(v -> {
            String address = etAddress.getText().toString().trim();
            String latStr = etLatitude.getText().toString().trim();
            String lngStr = etLongitude.getText().toString().trim();

            if (validateStationInput(address, latStr, lngStr)) {
                double lat = Double.parseDouble(latStr);
                double lng = Double.parseDouble(lngStr);
                createStation(address, lat, lng);
                dialog.dismiss();
            }
        });

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        dialog.show();
    }

    private void showEditStationDialog(ServiceStation station) {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        View dialogView = LayoutInflater.from(requireContext())
                .inflate(R.layout.dialog_station_edit, null);
        builder.setView(dialogView);

        TextView tvTitle = dialogView.findViewById(R.id.tvDialogTitle);
        EditText etAddress = dialogView.findViewById(R.id.etAddress);
        EditText etLatitude = dialogView.findViewById(R.id.etLatitude);
        EditText etLongitude = dialogView.findViewById(R.id.etLongitude);
        Button btnSave = dialogView.findViewById(R.id.btnSave);
        Button btnCancel = dialogView.findViewById(R.id.btnCancel);

        tvTitle.setText("Редактировать СТО");
        etAddress.setText(station.address);
        etLatitude.setText(String.valueOf(station.latitude));
        etLongitude.setText(String.valueOf(station.longitude));

        AlertDialog dialog = builder.create();

        btnSave.setOnClickListener(v -> {
            String address = etAddress.getText().toString().trim();
            String latStr = etLatitude.getText().toString().trim();
            String lngStr = etLongitude.getText().toString().trim();

            if (validateStationInput(address, latStr, lngStr)) {
                double lat = Double.parseDouble(latStr);
                double lng = Double.parseDouble(lngStr);
                updateStation(station, address, lat, lng);
                dialog.dismiss();
            }
        });

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        dialog.show();
    }

    private void showDeleteStationDialog(ServiceStation station) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Удаление СТО")
                .setMessage("Вы уверены, что хотите удалить СТО по адресу \"" + station.address + "\"?")
                .setPositiveButton("Удалить", (dialog, which) -> deleteStation(station))
                .setNegativeButton("Отмена", null)
                .show();
    }

    private boolean validateStationInput(String address, String latitude, String longitude) {
        if (address.isEmpty()) {
            Toast.makeText(getContext(), "Введите адрес", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (latitude.isEmpty()) {
            Toast.makeText(getContext(), "Введите широту", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (longitude.isEmpty()) {
            Toast.makeText(getContext(), "Введите долготу", Toast.LENGTH_SHORT).show();
            return false;
        }
        try {
            double lat = Double.parseDouble(latitude);
            double lng = Double.parseDouble(longitude);
            if (lat < -90 || lat > 90) {
                Toast.makeText(getContext(), "Широта должна быть от -90 до 90", Toast.LENGTH_SHORT).show();
                return false;
            }
            if (lng < -180 || lng > 180) {
                Toast.makeText(getContext(), "Долгота должна быть от -180 до 180", Toast.LENGTH_SHORT).show();
                return false;
            }
        } catch (NumberFormatException e) {
            Toast.makeText(getContext(), "Координаты должны быть числами", Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }

    private void createStation(String address, double latitude, double longitude) {
        showLoading(true);

        new Thread(() -> {
            try {
                ServiceStation station = new ServiceStation(address, latitude, longitude);
                station.isActive = true;
                station.lastUpdated = System.currentTimeMillis();

                database.serviceStationDao().insert(station);

                new Handler(Looper.getMainLooper()).post(() -> {
                    showLoading(false);
                    Toast.makeText(getContext(), "СТО добавлено", Toast.LENGTH_SHORT).show();
                    loadStations();
                });
            } catch (Exception e) {
                Log.e(TAG, "Error creating station: " + e.getMessage(), e);
                new Handler(Looper.getMainLooper()).post(() -> {
                    showLoading(false);
                    Toast.makeText(getContext(), "Ошибка добавления СТО", Toast.LENGTH_SHORT).show();
                });
            }
        }).start();
    }

    private void updateStation(ServiceStation station, String address, double latitude, double longitude) {
        showLoading(true);

        new Thread(() -> {
            try {
                station.address = address;
                station.latitude = latitude;
                station.longitude = longitude;
                station.lastUpdated = System.currentTimeMillis();

                database.serviceStationDao().update(station);

                new Handler(Looper.getMainLooper()).post(() -> {
                    showLoading(false);
                    Toast.makeText(getContext(), "СТО обновлено", Toast.LENGTH_SHORT).show();
                    loadStations();
                });
            } catch (Exception e) {
                Log.e(TAG, "Error updating station: " + e.getMessage(), e);
                new Handler(Looper.getMainLooper()).post(() -> {
                    showLoading(false);
                    Toast.makeText(getContext(), "Ошибка обновления СТО", Toast.LENGTH_SHORT).show();
                });
            }
        }).start();
    }

    private void toggleStationActive(ServiceStation station, boolean isActive) {
        showLoading(true);

        new Thread(() -> {
            try {
                station.isActive = isActive;
                station.lastUpdated = System.currentTimeMillis();

                database.serviceStationDao().update(station);

                new Handler(Looper.getMainLooper()).post(() -> {
                    showLoading(false);
                    Toast.makeText(getContext(),
                            isActive ? "СТО активировано" : "СТО деактивировано",
                            Toast.LENGTH_SHORT).show();
                    loadStations();
                });
            } catch (Exception e) {
                Log.e(TAG, "Error toggling station: " + e.getMessage(), e);
                new Handler(Looper.getMainLooper()).post(() -> {
                    showLoading(false);
                    Toast.makeText(getContext(), "Ошибка", Toast.LENGTH_SHORT).show();
                });
            }
        }).start();
    }

    private void deleteStation(ServiceStation station) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Удаление СТО")
                .setMessage("Вы уверены, что хотите удалить СТО по адресу: " + station.address + "?")
                .setPositiveButton("Удалить", (dialog, which) -> {
                    showLoading(true);

                    new Thread(() -> {
                        try {
                            // Вариант 1: используем deleteById
                            database.serviceStationDao().deleteById(station.stationId);

                            // Вариант 2: используем delete с объектом
                            // database.serviceStationDao().delete(station);

                            new Handler(Looper.getMainLooper()).post(() -> {
                                showLoading(false);
                                Toast.makeText(requireContext(), "СТО удалено", Toast.LENGTH_SHORT).show();
                                loadStations(); // перезагружаем список
                            });
                        } catch (Exception e) {
                            Log.e(TAG, "Ошибка удаления СТО: " + e.getMessage());
                            new Handler(Looper.getMainLooper()).post(() -> {
                                showLoading(false);
                                Toast.makeText(requireContext(), "Ошибка удаления", Toast.LENGTH_SHORT).show();
                            });
                        }
                    }).start();
                })
                .setNegativeButton("Отмена", null)
                .show();
    }

    private void showLoading(boolean show) {
        if (progressBar != null) {
            progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        }
    }
}