package com.example.icarservice.Fragment;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.icarservice.Adapter.AdminMenuAdapter;
import com.example.icarservice.Models.AdminMenuItem;
import com.example.icarservice.R;
import com.example.icarservice.Manager.SessionManager;

import java.util.ArrayList;
import java.util.List;

public class AdminFragment extends Fragment {

    private static final String TAG = "AdminFragment";

    private RecyclerView menuRecyclerView;
    private TextView tvAdminName, tvAdminStats;
    private Button btnRefresh;

    private AdminMenuAdapter menuAdapter;
    private SessionManager sessionManager;
    private List<AdminMenuItem> menuItems;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_admin, container, false);

        // Initialize session manager
        sessionManager = new SessionManager(requireContext());

        // Check if user is admin
        if (!sessionManager.isAdmin()) {
            Toast.makeText(requireContext(), "Доступ запрещен", Toast.LENGTH_LONG).show();
            // Redirect to home or just show error
            return view;
        }

        // Initialize views
        initViews(view);

        // Setup menu
        setupMenu();

        // Load admin info
        loadAdminInfo();

        return view;
    }

    private void initViews(View view) {
        menuRecyclerView = view.findViewById(R.id.menuRecyclerView);
        tvAdminName = view.findViewById(R.id.tvAdminName);
        tvAdminStats = view.findViewById(R.id.tvAdminStats);
        btnRefresh = view.findViewById(R.id.btnRefresh);

        menuRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
    }

    private void setupMenu() {
        menuItems = new ArrayList<>();

        // Users management
        menuItems.add(new AdminMenuItem(
                "users",
                "👥 Управление пользователями",
                "Просмотр, добавление, редактирование и блокировка пользователей",
                R.drawable.ic_users,
                v -> openUsersManagement()
        ));

        // Services management
        menuItems.add(new AdminMenuItem(
                "services",
                "🔧 Управление услугами",
                "Добавление, редактирование и удаление услуг СТО",
                R.drawable.ic_services,
                v -> openServicesManagement()
        ));

        // Promotions management
        menuItems.add(new AdminMenuItem(
                "promotions",
                "🎁 Управление акциями",
                "Создание и редактирование акций и спецпредложений",
                R.drawable.ic_promotions,
                v -> openPromotionsManagement()
        ));

        // Stations management
        menuItems.add(new AdminMenuItem(
                "stations",
                "📍 Управление СТО",
                "Добавление и редактирование станций технического обслуживания",
                R.drawable.ic_stations,
                v -> openStationsManagement()
        ));

        // Appointments management
        menuItems.add(new AdminMenuItem(
                "appointments",
                "📅 Все записи",
                "Просмотр всех записей на СТО",
                R.drawable.ic_appointments,
                v -> openAppointmentsManagement()
        ));

        // Statistics
        menuItems.add(new AdminMenuItem(
                "statistics",
                "📊 Статистика",
                "Аналитика и отчеты по работе СТО",
                R.drawable.ic_statistics,
                v -> openStatistics()
        ));

        // Settings
        menuItems.add(new AdminMenuItem(
                "settings",
                "⚙️ Настройки",
                "Настройки приложения и синхронизации",
                R.drawable.ic_settings,
                v -> openSettings()
        ));

        menuAdapter = new AdminMenuAdapter(menuItems);
        menuRecyclerView.setAdapter(menuAdapter);
    }

    private void loadAdminInfo() {
        String adminName = sessionManager.getUsername();
        tvAdminName.setText("Здравствуйте, " + adminName);

        // Load statistics (will be implemented later)
        tvAdminStats.setText("Загрузка статистики...");

        // Refresh button
        btnRefresh.setOnClickListener(v -> {
            Toast.makeText(getContext(), "Обновление данных...", Toast.LENGTH_SHORT).show();
            loadStatistics();
        });

        loadStatistics();
    }

    private void loadStatistics() {
        // TODO: Load real statistics from server
        tvAdminStats.setText("Всего пользователей: 0 | Услуг: 0 | Записей: 0");
    }

    private void openUsersManagement() {
        requireActivity().getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, new UsersManagementFragment())
                .addToBackStack("users_management")
                .commit();
    }


    private void openAppointmentsManagement() {
        Toast.makeText(getContext(), "Все записи (в разработке)", Toast.LENGTH_SHORT).show();
    }

    private void openStatistics() {
        Toast.makeText(getContext(), "Статистика (в разработке)", Toast.LENGTH_SHORT).show();
    }

    private void openSettings() {
        Toast.makeText(getContext(), "Настройки (в разработке)", Toast.LENGTH_SHORT).show();
    }
    private void openServicesManagement() {
        requireActivity().getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, new ServicesManagementFragment())
                .addToBackStack("services_management")
                .commit();
    }

    private void openPromotionsManagement() {
        requireActivity().getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, new PromotionsManagementFragment())
                .addToBackStack("promotions_management")
                .commit();
    }

    private void openStationsManagement() {
        requireActivity().getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragment_container, new StationsManagementFragment())
                .addToBackStack("stations_management")
                .commit();
    }
}