package com.example.icarservice.Fragment;

import android.app.AlertDialog;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.icarservice.Adapter.ServicesAdminAdapter;
import com.example.icarservice.Database.AppDatabase;
import com.example.icarservice.Database.Service;
import com.example.icarservice.Manager.SessionManager;
import com.example.icarservice.R;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class ServicesManagementFragment extends Fragment {

    private static final String TAG = "ServicesManagementFragment";

    private RecyclerView recyclerView;
    private ServicesAdminAdapter adapter;
    private List<Service> servicesList;
    private ProgressBar progressBar;
    private TextView tvEmpty;
    private FloatingActionButton fabAdd;
    private Button btnBack;
    private Spinner spinnerCategory;

    private AppDatabase database;
    private SessionManager sessionManager;
    private List<String> categories;
    private String selectedCategory = "Все категории";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_services_management, container, false);

        database = AppDatabase.getDatabase(requireContext());
        sessionManager = new SessionManager(requireContext());

        if (!sessionManager.isAdmin()) {
            Toast.makeText(requireContext(), "Доступ запрещен", Toast.LENGTH_LONG).show();
            return view;
        }

        initViews(view);
        setupRecyclerView();
        setupCategorySpinner();
        setupListeners();
        loadServices();

        return view;
    }

    private void initViews(View view) {
        recyclerView = view.findViewById(R.id.recyclerView);
        progressBar = view.findViewById(R.id.progressBar);
        tvEmpty = view.findViewById(R.id.tvEmpty);
        fabAdd = view.findViewById(R.id.fabAdd);
        btnBack = view.findViewById(R.id.btnBack);
        spinnerCategory = view.findViewById(R.id.spinnerCategory);
    }

    private void setupRecyclerView() {
        servicesList = new ArrayList<>();
        adapter = new ServicesAdminAdapter(servicesList, new ServicesAdminAdapter.OnServiceActionListener() {
            @Override
            public void onEditService(Service service) {
                showEditServiceDialog(service);
            }

            @Override
            public void onDeleteService(Service service) {
                showDeleteServiceDialog(service);
            }

            @Override
            public void onToggleActive(Service service, boolean isActive) {
                toggleServiceActive(service, isActive);
            }
        });

        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerView.setAdapter(adapter);
    }

    private void setupCategorySpinner() {
        categories = new ArrayList<>();
        categories.add("Все категории");

        ArrayAdapter<String> categoryAdapter = new ArrayAdapter<>(
                getContext(), android.R.layout.simple_spinner_item, categories);
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategory.setAdapter(categoryAdapter);

        spinnerCategory.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedCategory = categories.get(position);
                filterServices();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void setupListeners() {
        fabAdd.setOnClickListener(v -> showAddServiceDialog());

        btnBack.setOnClickListener(v ->
                requireActivity().getSupportFragmentManager().popBackStack());
    }

    private void loadServices() {
        showLoading(true);

        new Thread(() -> {
            try {
                List<Service> services = database.serviceDao().getAll();

                // Собираем уникальные категории
                Set<String> categorySet = new HashSet<>();
                for (Service s : services) {
                    if (s.category != null && !s.category.isEmpty()) {
                        categorySet.add(s.category);
                    }
                }

                List<String> newCategories = new ArrayList<>();
                newCategories.add("Все категории");
                newCategories.addAll(categorySet);

                new Handler(Looper.getMainLooper()).post(() -> {
                    showLoading(false);

                    // Обновляем категории
                    categories.clear();
                    categories.addAll(newCategories);
                    ((ArrayAdapter) spinnerCategory.getAdapter()).notifyDataSetChanged();

                    // Обновляем список услуг
                    servicesList.clear();
                    servicesList.addAll(services);
                    adapter.updateData(servicesList);

                    if (servicesList.isEmpty()) {
                        tvEmpty.setVisibility(View.VISIBLE);
                        recyclerView.setVisibility(View.GONE);
                    } else {
                        tvEmpty.setVisibility(View.GONE);
                        recyclerView.setVisibility(View.VISIBLE);
                    }
                });
            } catch (Exception e) {
                Log.e(TAG, "Error loading services: " + e.getMessage(), e);
                new Handler(Looper.getMainLooper()).post(() -> {
                    showLoading(false);
                    Toast.makeText(getContext(), "Ошибка загрузки услуг", Toast.LENGTH_SHORT).show();
                });
            }
        }).start();
    }

    private void filterServices() {
        new Thread(() -> {
            try {
                List<Service> allServices = database.serviceDao().getAll();
                List<Service> filtered = new ArrayList<>();

                if ("Все категории".equals(selectedCategory)) {
                    filtered.addAll(allServices);
                } else {
                    for (Service s : allServices) {
                        if (selectedCategory.equals(s.category)) {
                            filtered.add(s);
                        }
                    }
                }

                new Handler(Looper.getMainLooper()).post(() -> {
                    servicesList.clear();
                    servicesList.addAll(filtered);
                    adapter.updateData(servicesList);
                });
            } catch (Exception e) {
                Log.e(TAG, "Error filtering services: " + e.getMessage(), e);
            }
        }).start();
    }

    private void showAddServiceDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        View dialogView = LayoutInflater.from(requireContext())
                .inflate(R.layout.dialog_service_edit, null);
        builder.setView(dialogView);

        TextView tvTitle = dialogView.findViewById(R.id.tvDialogTitle);
        EditText etServiceName = dialogView.findViewById(R.id.etServiceName);
        EditText etCategory = dialogView.findViewById(R.id.etCategory);
        EditText etDescription = dialogView.findViewById(R.id.etDescription);
        EditText etDuration = dialogView.findViewById(R.id.etDuration);
        EditText etPrice = dialogView.findViewById(R.id.etPrice);
        Button btnSave = dialogView.findViewById(R.id.btnSave);
        Button btnCancel = dialogView.findViewById(R.id.btnCancel);

        tvTitle.setText("Добавить услугу");

        AlertDialog dialog = builder.create();

        btnSave.setOnClickListener(v -> {
            String name = etServiceName.getText().toString().trim();
            String category = etCategory.getText().toString().trim();
            String description = etDescription.getText().toString().trim();
            String durationStr = etDuration.getText().toString().trim();
            String priceStr = etPrice.getText().toString().trim();

            if (validateServiceInput(name, category, durationStr, priceStr)) {
                int duration = Integer.parseInt(durationStr);
                double price = Double.parseDouble(priceStr);
                createService(name, category, description, duration, price);
                dialog.dismiss();
            }
        });

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        dialog.show();
    }

    private void showEditServiceDialog(Service service) {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        View dialogView = LayoutInflater.from(requireContext())
                .inflate(R.layout.dialog_service_edit, null);
        builder.setView(dialogView);

        TextView tvTitle = dialogView.findViewById(R.id.tvDialogTitle);
        EditText etServiceName = dialogView.findViewById(R.id.etServiceName);
        EditText etCategory = dialogView.findViewById(R.id.etCategory);
        EditText etDescription = dialogView.findViewById(R.id.etDescription);
        EditText etDuration = dialogView.findViewById(R.id.etDuration);
        EditText etPrice = dialogView.findViewById(R.id.etPrice);
        Button btnSave = dialogView.findViewById(R.id.btnSave);
        Button btnCancel = dialogView.findViewById(R.id.btnCancel);

        tvTitle.setText("Редактировать услугу");
        etServiceName.setText(service.serviceName);
        etCategory.setText(service.category);
        etDescription.setText(service.description);
        etDuration.setText(String.valueOf(service.estimatedDuration));
        etPrice.setText(String.valueOf(service.basePrice));

        AlertDialog dialog = builder.create();

        btnSave.setOnClickListener(v -> {
            String name = etServiceName.getText().toString().trim();
            String category = etCategory.getText().toString().trim();
            String description = etDescription.getText().toString().trim();
            String durationStr = etDuration.getText().toString().trim();
            String priceStr = etPrice.getText().toString().trim();

            if (validateServiceInput(name, category, durationStr, priceStr)) {
                int duration = Integer.parseInt(durationStr);
                double price = Double.parseDouble(priceStr);
                updateService(service, name, category, description, duration, price);
                dialog.dismiss();
            }
        });

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        dialog.show();
    }

    private void showDeleteServiceDialog(Service service) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Удаление услуги")
                .setMessage("Вы уверены, что хотите удалить услугу \"" + service.serviceName + "\"?")
                .setPositiveButton("Удалить", (dialog, which) -> deleteService(service))
                .setNegativeButton("Отмена", null)
                .show();
    }

    private boolean validateServiceInput(String name, String category, String duration, String price) {
        if (name.isEmpty()) {
            Toast.makeText(getContext(), "Введите название услуги", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (category.isEmpty()) {
            Toast.makeText(getContext(), "Введите категорию", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (duration.isEmpty()) {
            Toast.makeText(getContext(), "Введите длительность", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (price.isEmpty()) {
            Toast.makeText(getContext(), "Введите цену", Toast.LENGTH_SHORT).show();
            return false;
        }
        try {
            Integer.parseInt(duration);
        } catch (NumberFormatException e) {
            Toast.makeText(getContext(), "Длительность должна быть числом", Toast.LENGTH_SHORT).show();
            return false;
        }
        try {
            Double.parseDouble(price);
        } catch (NumberFormatException e) {
            Toast.makeText(getContext(), "Цена должна быть числом", Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }

    private void createService(String name, String category, String description, int duration, double price) {
        showLoading(true);

        new Thread(() -> {
            try {
                Service service = new Service(name, category, description, duration, price);
                service.isActive = true;
                service.lastUpdated = System.currentTimeMillis();

                database.serviceDao().insert(service);

                new Handler(Looper.getMainLooper()).post(() -> {
                    showLoading(false);
                    Toast.makeText(getContext(), "Услуга создана", Toast.LENGTH_SHORT).show();
                    loadServices();
                });
            } catch (Exception e) {
                Log.e(TAG, "Error creating service: " + e.getMessage(), e);
                new Handler(Looper.getMainLooper()).post(() -> {
                    showLoading(false);
                    Toast.makeText(getContext(), "Ошибка создания услуги", Toast.LENGTH_SHORT).show();
                });
            }
        }).start();
    }

    private void updateService(Service service, String name, String category,
                               String description, int duration, double price) {
        showLoading(true);

        new Thread(() -> {
            try {
                service.serviceName = name;
                service.category = category;
                service.description = description;
                service.estimatedDuration = duration;
                service.basePrice = price;
                service.lastUpdated = System.currentTimeMillis();

                database.serviceDao().update(service);

                new Handler(Looper.getMainLooper()).post(() -> {
                    showLoading(false);
                    Toast.makeText(getContext(), "Услуга обновлена", Toast.LENGTH_SHORT).show();
                    loadServices();
                });
            } catch (Exception e) {
                Log.e(TAG, "Error updating service: " + e.getMessage(), e);
                new Handler(Looper.getMainLooper()).post(() -> {
                    showLoading(false);
                    Toast.makeText(getContext(), "Ошибка обновления услуги", Toast.LENGTH_SHORT).show();
                });
            }
        }).start();
    }

    private void toggleServiceActive(Service service, boolean isActive) {
        showLoading(true);

        new Thread(() -> {
            try {
                service.isActive = isActive;
                service.lastUpdated = System.currentTimeMillis();

                database.serviceDao().update(service);

                new Handler(Looper.getMainLooper()).post(() -> {
                    showLoading(false);
                    Toast.makeText(getContext(),
                            isActive ? "Услуга активирована" : "Услуга деактивирована",
                            Toast.LENGTH_SHORT).show();
                    loadServices();
                });
            } catch (Exception e) {
                Log.e(TAG, "Error toggling service: " + e.getMessage(), e);
                new Handler(Looper.getMainLooper()).post(() -> {
                    showLoading(false);
                    Toast.makeText(getContext(), "Ошибка", Toast.LENGTH_SHORT).show();
                });
            }
        }).start();
    }

    private void deleteService(Service service) {
        showLoading(true);

        new Thread(() -> {
            try {
                database.serviceDao().delete(service);

                new Handler(Looper.getMainLooper()).post(() -> {
                    showLoading(false);
                    Toast.makeText(getContext(), "Услуга удалена", Toast.LENGTH_SHORT).show();
                    loadServices();
                });
            } catch (Exception e) {
                Log.e(TAG, "Error deleting service: " + e.getMessage(), e);
                new Handler(Looper.getMainLooper()).post(() -> {
                    showLoading(false);
                    Toast.makeText(getContext(), "Ошибка удаления", Toast.LENGTH_SHORT).show();
                });
            }
        }).start();
    }

    private void showLoading(boolean show) {
        if (progressBar != null) {
            progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        }
    }
}