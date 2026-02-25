package com.example.icarservice.Fragment;

import android.content.Intent;
import android.util.Log;
import android.app.AlertDialog;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.example.icarservice.Activity.LoginActivity;
import com.example.icarservice.Adapter.UsersAdapter;
import com.example.icarservice.Adapter.CarsForUserAdapter;
import com.example.icarservice.Database.AppDatabase;
import com.example.icarservice.Database.Car;
import com.example.icarservice.Database.User;
import com.example.icarservice.Manager.SessionManager;
import com.example.icarservice.Models.ApiResponseWrapper;
import com.example.icarservice.Models.BaseResponse;
import com.example.icarservice.Network.ApiService;
import com.example.icarservice.Network.RegisterRequest;
import com.example.icarservice.Models.RegisterResponse;
import com.example.icarservice.Network.RetrofitClient;
import com.example.icarservice.R;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.tabs.TabLayout;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class UsersManagementFragment extends Fragment {

    private static final String TAG = "UsersManagementFragment";
    private ApiService apiService;

    // UI Elements
    private RecyclerView recyclerView;
    private UsersAdapter adapter;
    private List<User> userList;
    private ProgressBar progressBar;
    private TextView tvEmpty;
    private FloatingActionButton fabAdd;
    private FloatingActionButton fabAddCar;
    private Button btnBack;
    private TabLayout tabLayout;
    private FrameLayout usersSection;
    private LinearLayout carsSection;
    private RecyclerView carsRecyclerView;
    private TextView tvSelectedUser;
    private SwipeRefreshLayout swipeRefreshLayout;

    private AppDatabase database;
    private SessionManager sessionManager;
    private User selectedUser;
    private CarsForUserAdapter carsAdapter;
    private List<Car> carsList;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_users_management, container, false);

        try {
            // 1. Сначала инициализируем менеджеры
            initializeManagers();

            // 2. Проверяем инициализацию
            if (!checkInitialization()) {
                return view;
            }

            // 3. Инициализируем view
            initViews(view);

            // 4. Проверяем права администратора
            if (!checkAdminAccess()) {
                return view;
            }

            // 5. Отладочная информация о токене
            debugToken();

            // 6. Настраиваем компоненты
            setupComponents();

            // 7. Загружаем данные
            loadUsersFromDatabase(); // Сначала загружаем из БД для быстрого отображения
            loadUsersFromServer();    // Потом пробуем загрузить с сервера

        } catch (Exception e) {
            Log.e(TAG, "Error in onCreateView: " + e.getMessage());
            e.printStackTrace();
            Toast.makeText(getContext(), "Ошибка загрузки", Toast.LENGTH_SHORT).show();
        }

        return view;
    }

    private void initializeManagers() {
        Log.d(TAG, "Initializing managers...");
        database = AppDatabase.getDatabase(requireContext());
        sessionManager = new SessionManager(requireContext());
        apiService = RetrofitClient.getInstance().getApiService();
        Log.d(TAG, "Managers initialized");
    }

    private boolean checkInitialization() {
        if (sessionManager == null) {
            Log.e(TAG, "sessionManager is null");
            Toast.makeText(getContext(), "Ошибка инициализации", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (database == null) {
            Log.e(TAG, "database is null");
            Toast.makeText(getContext(), "Ошибка базы данных", Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }

    private boolean checkAdminAccess() {
        try {
            if (!sessionManager.isLoggedIn()) {
                Log.e(TAG, "User not logged in");
                Toast.makeText(getContext(), "Необходимо войти в систему", Toast.LENGTH_LONG).show();
                redirectToLogin();
                return false;
            }

            if (!sessionManager.isAdmin()) {
                Log.e(TAG, "User is not admin. Role: " + sessionManager.getRole());
                Toast.makeText(getContext(), "Доступ запрещен. Требуются права администратора", Toast.LENGTH_LONG).show();
                return false;
            }

            Log.d(TAG, "Admin access confirmed. Role: " + sessionManager.getRole());
            return true;
        } catch (Exception e) {
            Log.e(TAG, "Error checking admin access: " + e.getMessage());
            return false;
        }
    }

    private void redirectToLogin() {
        Intent intent = new Intent(getActivity(), LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
    }

    private void setupComponents() {
        Log.d(TAG, "Setting up components...");
        setupRecyclerView();
        setupCarsRecyclerView();
        setupTabs();
        setupListeners();
        setupSwipeRefresh();
        Log.d(TAG, "Components setup complete");
    }

    private void initViews(View view) {
        try {
            recyclerView = view.findViewById(R.id.recyclerView);
            progressBar = view.findViewById(R.id.progressBar);
            tvEmpty = view.findViewById(R.id.tvEmpty);
            fabAdd = view.findViewById(R.id.fabAdd);
            fabAddCar = view.findViewById(R.id.fabAddCar);
            btnBack = view.findViewById(R.id.btnBack);
            tabLayout = view.findViewById(R.id.tabLayout);
            usersSection = view.findViewById(R.id.usersSection);
            carsSection = view.findViewById(R.id.carsSection);
            carsRecyclerView = view.findViewById(R.id.carsRecyclerView);
            tvSelectedUser = view.findViewById(R.id.tvSelectedUser);
            swipeRefreshLayout = view.findViewById(R.id.swipeRefreshLayout);

            // Инициализируем списки
            userList = new ArrayList<>();
            carsList = new ArrayList<>();

            Log.d(TAG, "Views initialized");
        } catch (Exception e) {
            Log.e(TAG, "Error in initViews: " + e.getMessage());
        }
    }

    private void setupSwipeRefresh() {
        if (swipeRefreshLayout != null) {
            swipeRefreshLayout.setOnRefreshListener(() -> {
                Log.d(TAG, "Swipe refresh triggered");
                loadUsersFromServer();
            });

            swipeRefreshLayout.setColorSchemeResources(
                    android.R.color.holo_blue_bright,
                    android.R.color.holo_green_light,
                    android.R.color.holo_orange_light,
                    android.R.color.holo_red_light
            );
        } else {
            Log.e(TAG, "swipeRefreshLayout is null in setupSwipeRefresh");
        }
    }

    private void showSafeToast(String message) {
        if (isAdded() && getContext() != null && !isRemoving() && !isDetached()) {
            try {
                Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
            } catch (Exception e) {
                Log.e(TAG, "Error showing toast: " + e.getMessage());
            }
        }
    }

    private void showCarsSection() {
        Log.d(TAG, "Showing cars section for user: " + (selectedUser != null ? selectedUser.name : "null"));
        if (selectedUser == null) {
            showSafeToast("Сначала выберите пользователя");
            if (tabLayout != null && tabLayout.getTabAt(0) != null) {
                tabLayout.selectTab(tabLayout.getTabAt(0));
            }
            return;
        }

        if (usersSection != null) usersSection.setVisibility(View.GONE);
        if (carsSection != null) carsSection.setVisibility(View.VISIBLE);
        if (fabAdd != null) fabAdd.setVisibility(View.GONE);
        if (fabAddCar != null) fabAddCar.setVisibility(View.VISIBLE);
    }

    private void setupRecyclerView() {
        if (recyclerView == null) {
            Log.e(TAG, "recyclerView is null in setupRecyclerView");
            return;
        }

        userList = new ArrayList<>();
        adapter = new UsersAdapter(userList, new UsersAdapter.OnUserActionListener() {
            @Override
            public void onEditUser(User user) {
                showEditUserDialog(user);
            }

            @Override
            public void onBlockUser(User user, boolean block) {
                toggleUserBlock(user, block);
            }

            @Override
            public void onDeleteUser(User user) {
                showDeleteUserDialog(user);
            }

            @Override
            public void onManageCars(User user) {
                showUserCars(user);
            }
        });

        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerView.setAdapter(adapter);
    }

    private void setupCarsRecyclerView() {
        if (carsRecyclerView == null) {
            Log.e(TAG, "carsRecyclerView is null in setupCarsRecyclerView");
            return;
        }

        carsList = new ArrayList<>();
        carsAdapter = new CarsForUserAdapter(carsList, new CarsForUserAdapter.OnCarActionListener() {
            @Override
            public void onAddCar(User user) {
                showAddCarDialog(user);
            }

            @Override
            public void onEditCar(Car car) {
                showEditCarDialog(car);
            }

            @Override
            public void onDeleteCar(Car car) {
                showDeleteCarDialog(car);
            }
        }, selectedUser);

        carsRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        carsRecyclerView.setAdapter(carsAdapter);
    }

    private void setupTabs() {
        if (tabLayout == null) {
            Log.e(TAG, "tabLayout is null in setupTabs");
            return;
        }

        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                Log.d(TAG, "Tab selected: " + tab.getPosition());
                if (tab.getPosition() == 0) {
                    showUsersSection();
                } else {
                    if (selectedUser != null) {
                        showCarsSection();
                        loadUserCars();
                    } else {
                        Toast.makeText(getContext(), "Сначала выберите пользователя", Toast.LENGTH_SHORT).show();
                        if (tabLayout.getTabAt(0) != null) {
                            tabLayout.selectTab(tabLayout.getTabAt(0));
                        }
                    }
                }
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {}

            @Override
            public void onTabReselected(TabLayout.Tab tab) {}
        });
    }

    private void setupListeners() {
        if (fabAdd != null) {
            fabAdd.setOnClickListener(v -> showAddUserDialog());
        }

        if (fabAddCar != null) {
            fabAddCar.setOnClickListener(v -> {
                if (selectedUser != null) {
                    showAddCarDialog(selectedUser);
                } else {
                    Toast.makeText(getContext(), "Сначала выберите пользователя", Toast.LENGTH_SHORT).show();
                }
            });
        }

        if (btnBack != null) {
            btnBack.setOnClickListener(v -> {
                if (carsSection != null && carsSection.getVisibility() == View.VISIBLE) {
                    showUsersSection();
                } else {
                    requireActivity().getSupportFragmentManager().popBackStack();
                }
            });
        }
    }

    private void showUsersSection() {
        Log.d(TAG, "Showing users section");
        if (usersSection != null) usersSection.setVisibility(View.VISIBLE);
        if (carsSection != null) carsSection.setVisibility(View.GONE);
        if (fabAdd != null) fabAdd.setVisibility(View.VISIBLE);
        if (fabAddCar != null) fabAddCar.setVisibility(View.GONE);

        selectedUser = null;
        if (tvSelectedUser != null) {
            tvSelectedUser.setVisibility(View.GONE);
        }
    }

    private void loadUsersFromServer() {
        if (sessionManager == null) {
            Log.e(TAG, "sessionManager is null in loadUsersFromServer");
            loadUsersFromDatabase();
            return;
        }

        showLoading(true);

        String token = sessionManager.getToken();
        if (token == null || token.isEmpty()) {
            Log.e(TAG, "Token is empty");
            showLoading(false);
            if (swipeRefreshLayout != null) swipeRefreshLayout.setRefreshing(false);
            Toast.makeText(getContext(), "Токен отсутствует", Toast.LENGTH_SHORT).show();
            loadUsersFromDatabase();
            return;
        }

        String authHeader = "Bearer " + token;
        Log.d(TAG, "Loading users from server with token: " + token.substring(0, Math.min(10, token.length())) + "...");

        if (apiService == null) {
            Log.e(TAG, "apiService is null");
            loadUsersFromDatabase();
            return;
        }

        apiService.getUsers(authHeader).enqueue(new Callback<ApiResponseWrapper<List<User>>>() {
            @Override
            public void onResponse(Call<ApiResponseWrapper<List<User>>> call, Response<ApiResponseWrapper<List<User>>> response) {
                if (swipeRefreshLayout != null) swipeRefreshLayout.setRefreshing(false);
                showLoading(false);

                Log.d(TAG, "Response code: " + response.code());

                if (response.code() == 401) {
                    Log.e(TAG, "Unauthorized 401. Token invalid.");
                    Toast.makeText(getContext(), "Сессия истекла. Войдите заново.", Toast.LENGTH_LONG).show();
                    if (sessionManager != null) {
                        sessionManager.logout();
                    }
                    redirectToLogin();
                    return;
                }

                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    List<User> serverUsers = response.body().getData();
                    if (serverUsers != null && !serverUsers.isEmpty()) {
                        Log.d(TAG, "Received " + serverUsers.size() + " users from server");
                        saveUsersToDatabase(serverUsers);
                        displayUsers(serverUsers);
                    } else {
                        Log.d(TAG, "Server returned empty user list");
                        loadUsersFromDatabase();
                    }
                } else {
                    Log.e(TAG, "Failed to load users from server");
                    loadUsersFromDatabase();
                }
            }

            @Override
            public void onFailure(Call<ApiResponseWrapper<List<User>>> call, Throwable t) {
                if (swipeRefreshLayout != null) swipeRefreshLayout.setRefreshing(false);
                showLoading(false);
                Log.e(TAG, "Network error: " + t.getMessage());
                Toast.makeText(getContext(), "Ошибка сети. Используются локальные данные.", Toast.LENGTH_SHORT).show();
                loadUsersFromDatabase();
            }
        });
    }

    private void loadUsersFromDatabase() {
        if (database == null || database.userDao() == null) {
            Log.e(TAG, "Database not initialized");
            return;
        }

        new Thread(() -> {
            try {
                List<User> users = database.userDao().getAll();
                Log.d(TAG, "Loaded " + users.size() + " users from database");

                new Handler(Looper.getMainLooper()).post(() -> {
                    displayUsers(users);
                });
            } catch (Exception e) {
                Log.e(TAG, "Error loading users from DB: " + e.getMessage());
            }
        }).start();
    }

    private void saveUsersToDatabase(List<User> users) {
        if (database == null || users == null || users.isEmpty()) return;

        new Thread(() -> {
            try {
                database.userDao().deleteAll();
                for (User user : users) {
                    database.userDao().insert(user);
                }
                Log.d(TAG, "Saved " + users.size() + " users to database");
            } catch (Exception e) {
                Log.e(TAG, "Error saving users to DB: " + e.getMessage());
            }
        }).start();
    }

    private void displayUsers(List<User> users) {
        if (userList == null || adapter == null) return;

        userList.clear();
        userList.addAll(users);
        adapter.notifyDataSetChanged();

        if (userList.isEmpty()) {
            if (tvEmpty != null) tvEmpty.setVisibility(View.VISIBLE);
            if (recyclerView != null) recyclerView.setVisibility(View.GONE);
        } else {
            if (tvEmpty != null) tvEmpty.setVisibility(View.GONE);
            if (recyclerView != null) recyclerView.setVisibility(View.VISIBLE);
        }
    }

    private void showUserCars(User user) {
        Log.d(TAG, "Showing cars for user: " + user.name);
        selectedUser = user;

        if (tvSelectedUser != null) {
            tvSelectedUser.setText("Автомобили: " + user.name);
            tvSelectedUser.setVisibility(View.VISIBLE);
        }

        loadUserCars();

        if (tabLayout != null && tabLayout.getTabAt(1) != null) {
            tabLayout.getTabAt(1).select();
        }
    }

    private void loadUserCars() {
        if (selectedUser == null || database == null) return;

        new Thread(() -> {
            try {
                List<Car> cars = database.userDao().getCarsByUserId(selectedUser.uid);

                new Handler(Looper.getMainLooper()).post(() -> {
                    if (carsList != null && carsAdapter != null) {
                        carsList.clear();
                        carsList.addAll(cars);
                        carsAdapter.updateData(carsList);
                        carsAdapter.setUser(selectedUser);
                        Log.d(TAG, "Loaded " + cars.size() + " cars for user " + selectedUser.name);
                    }
                });
            } catch (Exception e) {
                Log.e(TAG, "Error loading cars: " + e.getMessage(), e);
            }
        }).start();
    }

    private void showAddUserDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        View dialogView = LayoutInflater.from(requireContext())
                .inflate(R.layout.dialog_user_edit, null);
        builder.setView(dialogView);

        TextView tvTitle = dialogView.findViewById(R.id.tvDialogTitle);
        EditText etName = dialogView.findViewById(R.id.etName);
        EditText etEmail = dialogView.findViewById(R.id.etEmail);
        EditText etPhone = dialogView.findViewById(R.id.etPhone);
        EditText etPassword = dialogView.findViewById(R.id.etPassword);
        Spinner spinnerRole = dialogView.findViewById(R.id.spinnerRole);
        Button btnSave = dialogView.findViewById(R.id.btnSave);
        Button btnCancel = dialogView.findViewById(R.id.btnCancel);

        tvTitle.setText("Добавить пользователя");
        etEmail.setVisibility(View.VISIBLE);
        etPassword.setVisibility(View.VISIBLE);

        ArrayAdapter<String> roleAdapter = new ArrayAdapter<>(
                getContext(), android.R.layout.simple_spinner_item,
                new String[]{"CLIENT", "ADMIN"}
        );
        roleAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerRole.setAdapter(roleAdapter);

        AlertDialog dialog = builder.create();

        btnSave.setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            String email = etEmail.getText().toString().trim();
            String phone = etPhone.getText().toString().trim();
            String password = etPassword.getText().toString().trim();
            String role = spinnerRole.getSelectedItem().toString();

            if (validateUserInput(name, email, phone, password, true)) {
                createUser(name, email, phone, password, role);
                dialog.dismiss();
            }
        });

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        dialog.show();
    }

    private void showEditUserDialog(User user) {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        View dialogView = LayoutInflater.from(requireContext())
                .inflate(R.layout.dialog_user_edit, null);
        builder.setView(dialogView);

        TextView tvTitle = dialogView.findViewById(R.id.tvDialogTitle);
        EditText etName = dialogView.findViewById(R.id.etName);
        EditText etEmail = dialogView.findViewById(R.id.etEmail);
        EditText etPhone = dialogView.findViewById(R.id.etPhone);
        EditText etPassword = dialogView.findViewById(R.id.etPassword);
        Spinner spinnerRole = dialogView.findViewById(R.id.spinnerRole);
        Button btnSave = dialogView.findViewById(R.id.btnSave);
        Button btnCancel = dialogView.findViewById(R.id.btnCancel);

        tvTitle.setText("Редактировать пользователя");
        etEmail.setVisibility(View.VISIBLE);
        etPassword.setVisibility(View.GONE);

        etName.setText(user.name);
        etEmail.setText(user.email);
        etPhone.setText(user.phoneNumber);

        ArrayAdapter<String> roleAdapter = new ArrayAdapter<>(
                getContext(), android.R.layout.simple_spinner_item,
                new String[]{"CLIENT", "ADMIN"}
        );
        roleAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerRole.setAdapter(roleAdapter);

        if ("ADMIN".equals(user.role)) {
            spinnerRole.setSelection(1);
        } else {
            spinnerRole.setSelection(0);
        }

        AlertDialog dialog = builder.create();

        btnSave.setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            String email = etEmail.getText().toString().trim();
            String phone = etPhone.getText().toString().trim();
            String role = spinnerRole.getSelectedItem().toString();

            if (validateUserInput(name, email, phone, "", false)) {
                updateUser(user, name, email, phone, role);
                dialog.dismiss();
            }
        });

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        dialog.show();
    }

    private void showAddCarDialog(User user) {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        View dialogView = LayoutInflater.from(requireContext())
                .inflate(R.layout.dialog_add_car_simple, null);
        builder.setView(dialogView);

        TextView tvTitle = dialogView.findViewById(R.id.tvDialogTitle);
        EditText etCarName = dialogView.findViewById(R.id.etCarName);
        EditText etLicensePlate = dialogView.findViewById(R.id.etLicensePlate);
        EditText etVinNumber = dialogView.findViewById(R.id.etVinNumber);
        Button btnSave = dialogView.findViewById(R.id.btnSave);
        Button btnCancel = dialogView.findViewById(R.id.btnCancel);

        tvTitle.setText("Добавить автомобиль для " + user.name);

        AlertDialog dialog = builder.create();

        btnSave.setOnClickListener(v -> {
            String carName = etCarName.getText().toString().trim();
            String licensePlate = etLicensePlate.getText().toString().trim().toUpperCase();
            String vinNumber = etVinNumber.getText().toString().trim().toUpperCase();

            if (validateCarInput(carName, licensePlate, vinNumber)) {
                createCar(user, carName, licensePlate, vinNumber);
                dialog.dismiss();
            }
        });

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        dialog.show();
    }

    private void showEditCarDialog(Car car) {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        View dialogView = LayoutInflater.from(requireContext())
                .inflate(R.layout.dialog_add_car_simple, null);
        builder.setView(dialogView);

        TextView tvTitle = dialogView.findViewById(R.id.tvDialogTitle);
        EditText etCarName = dialogView.findViewById(R.id.etCarName);
        EditText etLicensePlate = dialogView.findViewById(R.id.etLicensePlate);
        EditText etVinNumber = dialogView.findViewById(R.id.etVinNumber);
        Button btnSave = dialogView.findViewById(R.id.btnSave);
        Button btnCancel = dialogView.findViewById(R.id.btnCancel);

        tvTitle.setText("Редактировать автомобиль");
        etCarName.setText(car.carName);
        etLicensePlate.setText(car.licensePlate);
        etVinNumber.setText(car.vinNumber);

        AlertDialog dialog = builder.create();

        btnSave.setOnClickListener(v -> {
            String carName = etCarName.getText().toString().trim();
            String licensePlate = etLicensePlate.getText().toString().trim().toUpperCase();
            String vinNumber = etVinNumber.getText().toString().trim().toUpperCase();

            if (validateCarInput(carName, licensePlate, vinNumber)) {
                updateCar(car, carName, licensePlate, vinNumber);
                dialog.dismiss();
            }
        });

        btnCancel.setOnClickListener(v -> dialog.dismiss());

        dialog.show();
    }

    private void showDeleteCarDialog(Car car) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Удаление автомобиля")
                .setMessage("Вы уверены, что хотите удалить автомобиль " + car.carName + "?")
                .setPositiveButton("Удалить", (dialog, which) -> deleteCar(car))
                .setNegativeButton("Отмена", null)
                .show();
    }

    private void showDeleteUserDialog(User user) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Удаление пользователя")
                .setMessage("Вы уверены, что хотите удалить пользователя " + user.name + "?")
                .setPositiveButton("Удалить", (dialog, which) -> deleteUser(user))
                .setNegativeButton("Отмена", null)
                .show();
    }

    private boolean validateUserInput(String name, String email, String phone, String password, boolean isNew) {
        if (name.isEmpty()) {
            Toast.makeText(getContext(), "Введите имя", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (email.isEmpty()) {
            Toast.makeText(getContext(), "Введите email", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (phone.isEmpty()) {
            Toast.makeText(getContext(), "Введите телефон", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (isNew && password.isEmpty()) {
            Toast.makeText(getContext(), "Введите пароль", Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }

    private boolean validateCarInput(String carName, String licensePlate, String vinNumber) {
        if (carName.isEmpty()) {
            Toast.makeText(getContext(), "Введите название автомобиля", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (licensePlate.isEmpty()) {
            Toast.makeText(getContext(), "Введите гос. номер", Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }

    private void createUser(String name, String email, String phone, String password, String role) {
        showLoading(true);

        new Thread(() -> {
            try {
                if (database.userDao().checkPhoneExists(phone) > 0) {
                    new Handler(Looper.getMainLooper()).post(() -> {
                        showLoading(false);
                        Toast.makeText(getContext(), "Пользователь с таким телефоном уже существует", Toast.LENGTH_SHORT).show();
                    });
                    return;
                }

                User user = new User(name, email, password, phone);
                user.role = role;
                user.isActive = true;
                user.isEmailVerified = false;

                long userId = database.userDao().insert(user);

                Log.d(TAG, "Создан пользователь ID: " + userId + ", роль: " + role);

                syncUserWithServer(name, email, phone, password, role);

                new Handler(Looper.getMainLooper()).post(() -> {
                    showLoading(false);
                    Toast.makeText(getContext(), "Пользователь создан. Логин: " + phone + ", Пароль: " + password, Toast.LENGTH_LONG).show();
                    loadUsersFromServer();
                });
            } catch (Exception e) {
                Log.e(TAG, "Error creating user: " + e.getMessage(), e);
                new Handler(Looper.getMainLooper()).post(() -> {
                    showLoading(false);
                    Toast.makeText(getContext(), "Ошибка создания пользователя", Toast.LENGTH_SHORT).show();
                });
            }
        }).start();
    }

    private void updateUser(User user, String name, String email, String phone, String role) {
        showLoading(true);

        new Thread(() -> {
            try {
                // Сохраняем старые значения для логирования
                String oldName = user.name;
                String oldEmail = user.email;
                String oldPhone = user.phoneNumber;
                String oldRole = user.role;

                // Обновляем данные в локальной БД
                user.name = name;
                user.email = email;
                user.phoneNumber = phone;
                user.role = role;

                database.userDao().update(user);
                Log.d(TAG, "Пользователь обновлен в локальной БД: " + user.uid);

                // Синхронизируем с сервером
                updateUserOnServer(user, oldName, oldEmail, oldPhone, oldRole);

                new Handler(Looper.getMainLooper()).post(() -> {
                    showLoading(false);
                    Toast.makeText(getContext(), "Пользователь обновлен", Toast.LENGTH_SHORT).show();
                    loadUsersFromServer(); // Обновляем список с сервера
                });
            } catch (Exception e) {
                Log.e(TAG, "Error updating user: " + e.getMessage(), e);
                new Handler(Looper.getMainLooper()).post(() -> {
                    showLoading(false);
                    Toast.makeText(getContext(), "Ошибка обновления пользователя", Toast.LENGTH_SHORT).show();
                });
            }
        }).start();
    }
    private void updateUserOnServer(User user, String oldName, String oldEmail, String oldPhone, String oldRole) {
        String token = sessionManager.getToken();
        String authHeader = "Bearer " + token;

        // Создаем объект с обновленными данными
        User updatedUser = new User();
        updatedUser.name = user.name;
        updatedUser.email = user.email;
        updatedUser.phoneNumber = user.phoneNumber;
        updatedUser.role = user.role;

        apiService.updateUser(authHeader, user.uid, updatedUser).enqueue(new Callback<BaseResponse>() {
            @Override
            public void onResponse(Call<BaseResponse> call, Response<BaseResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    Log.d(TAG, "Пользователь обновлен на сервере: " + user.uid);
                } else {
                    Log.e(TAG, "Ошибка обновления на сервере. Код: " + response.code());
                    // В случае ошибки можно откатить изменения в локальной БД
                    rollbackUserChanges(user, oldName, oldEmail, oldPhone, oldRole);
                }
            }

            @Override
            public void onFailure(Call<BaseResponse> call, Throwable t) {
                Log.e(TAG, "Ошибка сети при обновлении: " + t.getMessage());
                // При ошибке сети можно оставить локальные изменения или откатить
                rollbackUserChanges(user, oldName, oldEmail, oldPhone, oldRole);
            }
        });
    }
    private void rollbackUserChanges(User user, String oldName, String oldEmail, String oldPhone, String oldRole) {
        new Thread(() -> {
            try {
                user.name = oldName;
                user.email = oldEmail;
                user.phoneNumber = oldPhone;
                user.role = oldRole;
                database.userDao().update(user);
                Log.d(TAG, "Изменения откачены в локальной БД для пользователя: " + user.uid);

                new Handler(Looper.getMainLooper()).post(() -> {
                    Toast.makeText(getContext(), "Ошибка синхронизации с сервером. Изменения отменены.", Toast.LENGTH_LONG).show();
                    loadUsersFromDatabase(); // Перезагружаем из локальной БД
                });
            } catch (Exception e) {
                Log.e(TAG, "Ошибка при откате изменений: " + e.getMessage());
            }
        }).start();
    }
    private void toggleUserBlock(User user, boolean block) {
        showLoading(true);

        // Отправляем запрос на сервер
        String token = sessionManager.getToken();
        String authHeader = "Bearer " + token;

        Log.d(TAG, "Отправка запроса на " + (block ? "блокировку" : "разблокировку") + " пользователя: " + user.uid);

        apiService.toggleUserBlock(authHeader, user.uid).enqueue(new Callback<BaseResponse>() {
            @Override
            public void onResponse(Call<BaseResponse> call, Response<BaseResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    if (response.body().isSuccess()) {
                        Log.d(TAG, "Статус пользователя обновлен на сервере");

                        // После успешного обновления на сервере, обновляем локальную БД
                        new Thread(() -> {
                            try {
                                user.isActive = !block;
                                database.userDao().update(user);
                                Log.d(TAG, "Статус обновлен в локальной БД");

                                new Handler(Looper.getMainLooper()).post(() -> {
                                    showLoading(false);
                                    Toast.makeText(getContext(),
                                            block ? "Пользователь заблокирован" : "Пользователь разблокирован",
                                            Toast.LENGTH_SHORT).show();
                                    loadUsersFromServer(); // Перезагружаем список с сервера
                                });
                            } catch (Exception e) {
                                Log.e(TAG, "Ошибка обновления локальной БД: " + e.getMessage());
                            }
                        }).start();

                    } else {
                        showLoading(false);
                        Toast.makeText(getContext(), "Ошибка: " + response.body().getMessage(), Toast.LENGTH_SHORT).show();
                    }
                } else {
                    showLoading(false);
                    Log.e(TAG, "Ошибка сервера. Код: " + response.code());
                    Toast.makeText(getContext(), "Ошибка сервера: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<BaseResponse> call, Throwable t) {
                showLoading(false);
                Log.e(TAG, "Ошибка сети: " + t.getMessage());
                Toast.makeText(getContext(), "Ошибка сети: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
    private void deleteUser(User user) {
        showLoading(true);

        new Thread(() -> {
            try {
                // Удаляем из локальной БД
                database.userDao().delete(user);
                Log.d(TAG, "Пользователь удален из локальной БД: " + user.uid);

                // Синхронизируем с сервером
                deleteUserFromServer(user);

                new Handler(Looper.getMainLooper()).post(() -> {
                    showLoading(false);
                    Toast.makeText(getContext(), "Пользователь удален", Toast.LENGTH_SHORT).show();
                    loadUsersFromServer(); // Обновляем список с сервера
                });
            } catch (Exception e) {
                Log.e(TAG, "Error deleting user: " + e.getMessage(), e);
                new Handler(Looper.getMainLooper()).post(() -> {
                    showLoading(false);
                    Toast.makeText(getContext(), "Ошибка удаления", Toast.LENGTH_SHORT).show();
                });
            }
        }).start();
    }
    private void deleteUserFromServer(User user) {
        String token = sessionManager.getToken();
        String authHeader = "Bearer " + token;

        // Явно указываем тип Call<BaseResponse>
        Call<BaseResponse> call = apiService.deleteUser(authHeader, user.uid);

        call.enqueue(new Callback<BaseResponse>() {
            @Override
            public void onResponse(Call<BaseResponse> call, Response<BaseResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    if (response.body().isSuccess()) {
                        Log.d(TAG, "Пользователь удален с сервера: " + user.uid);
                    } else {
                        Log.e(TAG, "Ошибка от сервера: " + response.body().getMessage());
                    }
                } else {
                    Log.e(TAG, "Ошибка удаления с сервера. Код: " + response.code());
                    try {
                        String errorBody = response.errorBody() != null ? response.errorBody().string() : "null";
                        Log.e(TAG, "Error body: " + errorBody);
                    } catch (Exception e) {
                        Log.e(TAG, "Error reading error body: " + e.getMessage());
                    }
                }
            }

            @Override
            public void onFailure(Call<BaseResponse> call, Throwable t) {
                Log.e(TAG, "Ошибка сети при удалении: " + t.getMessage());
            }
        });
    }

    private void createCar(User user, String carName, String licensePlate, String vinNumber) {
        showLoading(true);

        new Thread(() -> {
            try {
                int licensePlateCount = database.userDao().checkLicensePlateExists(licensePlate, user.uid);
                if (licensePlateCount > 0) {
                    new Handler(Looper.getMainLooper()).post(() -> {
                        showLoading(false);
                        Toast.makeText(getContext(), "Автомобиль с таким гос. номером уже существует у этого пользователя", Toast.LENGTH_SHORT).show();
                    });
                    return;
                }

                Car car = new Car();
                car.userId = user.uid;
                car.carName = carName;
                car.licensePlate = licensePlate;
                car.vinNumber = vinNumber;
                car.createdAt = System.currentTimeMillis();

                long carId = database.userDao().insertCar(car);

                Log.d(TAG, "Автомобиль добавлен с ID: " + carId + " для пользователя: " + user.name);

                new Handler(Looper.getMainLooper()).post(() -> {
                    showLoading(false);
                    Toast.makeText(getContext(), "Автомобиль добавлен", Toast.LENGTH_SHORT).show();
                    loadUserCars();
                });
            } catch (Exception e) {
                Log.e(TAG, "Ошибка добавления автомобиля: " + e.getMessage(), e);
                new Handler(Looper.getMainLooper()).post(() -> {
                    showLoading(false);
                    Toast.makeText(getContext(), "Ошибка добавления автомобиля", Toast.LENGTH_SHORT).show();
                });
            }
        }).start();
    }

    private void syncUserWithServer(String name, String email, String phone, String password, String role) {
        RegisterRequest request = new RegisterRequest(name, email, phone, password);

        apiService.register(request).enqueue(new Callback<RegisterResponse>() {
            @Override
            public void onResponse(Call<RegisterResponse> call, Response<RegisterResponse> response) {
                if (response.isSuccessful() && response.body() != null && response.body().isSuccess()) {
                    Log.d(TAG, "Пользователь синхронизирован с сервером");
                } else {
                    Log.e(TAG, "Ошибка синхронизации с сервером: " +
                            (response.code() + " - " + (response.errorBody() != null ? response.errorBody().toString() : "unknown")));
                }
            }

            @Override
            public void onFailure(Call<RegisterResponse> call, Throwable t) {
                Log.e(TAG, "Ошибка сети при синхронизации: " + t.getMessage());
            }
        });
    }

    private void updateCar(Car car, String carName, String licensePlate, String vinNumber) {
        showLoading(true);

        new Thread(() -> {
            try {
                car.carName = carName;
                car.licensePlate = licensePlate;
                car.vinNumber = vinNumber;

                database.userDao().updateCar(car);

                new Handler(Looper.getMainLooper()).post(() -> {
                    showLoading(false);
                    Toast.makeText(getContext(), "Автомобиль обновлен", Toast.LENGTH_SHORT).show();
                    loadUserCars();
                });
            } catch (Exception e) {
                Log.e(TAG, "Error updating car: " + e.getMessage(), e);
                new Handler(Looper.getMainLooper()).post(() -> {
                    showLoading(false);
                    Toast.makeText(getContext(), "Ошибка обновления автомобиля", Toast.LENGTH_SHORT).show();
                });
            }
        }).start();
    }

    private void deleteCar(Car car) {
        showLoading(true);

        new Thread(() -> {
            try {
                database.userDao().deleteCar(car);

                new Handler(Looper.getMainLooper()).post(() -> {
                    showLoading(false);
                    Toast.makeText(getContext(), "Автомобиль удален", Toast.LENGTH_SHORT).show();
                    loadUserCars();
                });
            } catch (Exception e) {
                Log.e(TAG, "Error deleting car: " + e.getMessage(), e);
                new Handler(Looper.getMainLooper()).post(() -> {
                    showLoading(false);
                    Toast.makeText(getContext(), "Ошибка удаления автомобиля", Toast.LENGTH_SHORT).show();
                });
            }
        }).start();
    }

    private void showLoading(boolean show) {
        if (progressBar != null) {
            progressBar.setVisibility(show ? View.VISIBLE : View.GONE);
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        if (isAdded() && !isRemoving()) {
            showUsersSection();
            loadUsersFromServer();
        }
    }

    private void debugToken() {
        if (sessionManager == null) {
            Log.e(TAG, "sessionManager is null in debugToken");
            return;
        }

        try {
            String token = sessionManager.getToken();
            boolean isLoggedIn = sessionManager.isLoggedIn();
            boolean isAdmin = sessionManager.isAdmin();
            String role = sessionManager.getRole();
            String email = sessionManager.getEmail();

            Log.d(TAG, "========== DEBUG TOKEN ==========");
            Log.d(TAG, "isLoggedIn: " + isLoggedIn);
            Log.d(TAG, "isAdmin: " + isAdmin);
            Log.d(TAG, "Role: " + role);
            Log.d(TAG, "Email: " + email);
            Log.d(TAG, "Token exists: " + (token != null && !token.isEmpty()));
            if (token != null && !token.isEmpty()) {
                Log.d(TAG, "Token length: " + token.length());
                Log.d(TAG, "Token preview: " + token.substring(0, Math.min(20, token.length())));
            } else {
                Log.e(TAG, "TOKEN IS NULL OR EMPTY!");
            }
            Log.d(TAG, "=================================");
        } catch (Exception e) {
            Log.e(TAG, "Error in debugToken: " + e.getMessage());
        }
    }
}