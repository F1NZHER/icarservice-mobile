package com.example.icarservice.Fragment;

import android.content.Intent;
import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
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

import com.example.icarservice.Activity.AppointmentActivity;
import com.example.icarservice.Adapter.PromotionsAdapter;
import com.example.icarservice.Adapter.ServicesHorizontalAdapter;
import com.example.icarservice.Database.AppDatabase;
import com.example.icarservice.Database.Promotion;
import com.example.icarservice.Database.Service;
import com.example.icarservice.Decoration.PromotionsItemDecoration;
import com.example.icarservice.Manager.SessionManager;
import com.example.icarservice.Manager.SyncManager;
import com.example.icarservice.R;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class HomeFragment extends Fragment implements SyncManager.SyncListener {

    private static final String TAG = "HomeFragment";

    // UI Elements
    private TextView welcomeTextView;
    private Button btnAppointment;
    private Spinner spinnerCategoryFilter;
    private RecyclerView promotionsRecyclerView;
    private RecyclerView servicesRecyclerView;
    private SwipeRefreshLayout swipeRefreshLayout;
    private LinearLayout syncStatusLayout;
    private ProgressBar syncProgressBar;
    private TextView syncStatusText;

    // Adapters
    private ServicesHorizontalAdapter servicesAdapter;
    private PromotionsAdapter promotionsAdapter;

    // Data lists
    private List<Service> allServicesList;
    private List<Service> filteredServicesList;
    private List<Promotion> promotionsList;

    // Database
    private AppDatabase database;

    // Managers
    private SessionManager sessionManager;
    private SyncManager syncManager;

    // Flags
    private boolean isSyncing = false;

    public HomeFragment() {
        // Required empty public constructor
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Initialize database
        database = AppDatabase.getDatabase(requireContext());

        // Initialize managers
        sessionManager = new SessionManager(requireContext());
        syncManager = new SyncManager(requireContext());
        syncManager.setSyncListener(this);

        // Initialize data lists
        allServicesList = new ArrayList<>();
        filteredServicesList = new ArrayList<>();
        promotionsList = new ArrayList<>();
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        // Initialize views
        initViews(view);

        // Setup UI components
        setupPromotions();
        setupServices();
        setupListeners();
        setupSwipeRefresh();

        // Update welcome message
        updateWelcomeMessage();

        // Load data from database
        loadServicesFromDatabase();
        loadPromotionsFromDatabase();

        // Perform auto-sync if needed
        performAutoSync();

        return view;
    }

    private void initViews(View view) {
        welcomeTextView = view.findViewById(R.id.welcomeTextView);
        btnAppointment = view.findViewById(R.id.btnAppointment);
        spinnerCategoryFilter = view.findViewById(R.id.spinnerCategoryFilter);
        promotionsRecyclerView = view.findViewById(R.id.promotionsRecyclerView);
        servicesRecyclerView = view.findViewById(R.id.servicesRecyclerView);
        swipeRefreshLayout = view.findViewById(R.id.swipeRefreshLayout);
        syncStatusLayout = view.findViewById(R.id.syncStatusLayout);
        syncProgressBar = view.findViewById(R.id.syncProgressBar);
        syncStatusText = view.findViewById(R.id.syncStatusText);

        // Hide sync status initially
        if (syncStatusLayout != null) {
            syncStatusLayout.setVisibility(View.GONE);
        }

        // Check if button was found
        if (btnAppointment == null) {
            Log.e(TAG, "btnAppointment not found in layout");
        }
    }

    private void updateWelcomeMessage() {
        if (welcomeTextView != null && sessionManager.isLoggedIn()) {
            String username = sessionManager.getUsername();
            String welcomeText = "Добро пожаловать, " + username + "!";

            // Добавляем роль для отладки (можно убрать в продакшене)
            if (sessionManager.isAdmin()) {
                welcomeText += " (Администратор)";
            }

            welcomeTextView.setText(welcomeText);
        }
    }

    private void setupPromotions() {
        promotionsAdapter = new PromotionsAdapter(promotionsList);

        // Setup horizontal LayoutManager with spacing
        LinearLayoutManager promotionsLayoutManager = new LinearLayoutManager(
                getContext(), LinearLayoutManager.HORIZONTAL, false);
        promotionsRecyclerView.setLayoutManager(promotionsLayoutManager);

        // Add spacing between items
        int spacing = getResources().getDimensionPixelSize(R.dimen.promotion_spacing);
        promotionsRecyclerView.addItemDecoration(new PromotionsItemDecoration(spacing));

        promotionsRecyclerView.setAdapter(promotionsAdapter);
        promotionsRecyclerView.setHasFixedSize(true);
    }

    private void setupServices() {
        servicesAdapter = new ServicesHorizontalAdapter(filteredServicesList);

        // Setup horizontal LayoutManager for services
        LinearLayoutManager servicesLayoutManager = new LinearLayoutManager(
                getContext(), LinearLayoutManager.HORIZONTAL, false);
        servicesRecyclerView.setLayoutManager(servicesLayoutManager);

        // Add spacing between service items
        int spacing = getResources().getDimensionPixelSize(R.dimen.promotion_spacing);
        servicesRecyclerView.addItemDecoration(new PromotionsItemDecoration(spacing));

        servicesRecyclerView.setAdapter(servicesAdapter);
        servicesRecyclerView.setHasFixedSize(true);
    }

    private void setupListeners() {
        // Appointment button
        if (btnAppointment != null) {
            btnAppointment.setOnClickListener(v -> openAppointmentActivity());
        }

        // Category filter spinner
        spinnerCategoryFilter.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selectedCategory = (String) parent.getItemAtPosition(position);
                filterServicesByCategory(selectedCategory);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                // Do nothing
            }
        });
    }

    private void setupSwipeRefresh() {
        swipeRefreshLayout.setOnRefreshListener(() -> {
            if (!isSyncing) {
                syncManager.syncAllData();
            } else {
                swipeRefreshLayout.setRefreshing(false);
                showToast("Синхронизация уже выполняется");
            }
        });

        swipeRefreshLayout.setColorSchemeResources(
                android.R.color.holo_blue_bright,
                android.R.color.holo_green_light,
                android.R.color.holo_orange_light,
                android.R.color.holo_red_light
        );
    }

    private void performAutoSync() {
        if (sessionManager.isLoggedIn()) {
            long lastSync = sessionManager.getLastSyncTime();
            long now = System.currentTimeMillis();

            // Если прошло больше часа (3600000 мс) - синхронизируем
            if (now - lastSync > 60 * 60 * 1000) {
                Log.d(TAG, "Auto-sync: last sync was " +
                        new SimpleDateFormat("dd.MM.yyyy HH:mm:ss", Locale.getDefault())
                                .format(new Date(lastSync)));
                syncManager.syncAllData();
            } else {
                Log.d(TAG, "Auto-sync: not needed, last sync was recent");
            }
        }
    }

    private void loadServicesFromDatabase() {
        new LoadServicesTask().execute();
    }

    private void loadPromotionsFromDatabase() {
        new LoadPromotionsTask().execute();
    }

    private void filterServicesByCategory(String category) {
        if (!isAdded()) return;

        filteredServicesList.clear();

        if (category.equals("Все категории")) {
            filteredServicesList.addAll(allServicesList);
        } else {
            for (Service service : allServicesList) {
                if (service.category != null && service.category.equals(category)) {
                    filteredServicesList.add(service);
                }
            }
        }

        servicesAdapter.updateData(filteredServicesList);

        if (filteredServicesList.isEmpty()) {
            showToast("Нет услуг в выбранной категории");
        }
    }

    private void openAppointmentActivity() {
        try {
            Intent intent = new Intent(getActivity(), AppointmentActivity.class);
            startActivity(intent);

            if (getActivity() != null) {
                getActivity().overridePendingTransition(
                        android.R.anim.fade_in, android.R.anim.fade_out);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error opening AppointmentActivity: " + e.getMessage());
            showToast("Ошибка открытия экрана записи");
        }
    }

    private void showToast(String message) {
        if (isAdded() && getContext() != null) {
            Toast.makeText(getContext(), message, Toast.LENGTH_SHORT).show();
        }
    }

    private void showSyncStatus(boolean show, String message) {
        if (syncStatusLayout != null && syncStatusText != null) {
            if (show) {
                syncStatusText.setText(message);
                syncStatusLayout.setVisibility(View.VISIBLE);
                if (syncProgressBar != null) {
                    syncProgressBar.setVisibility(View.VISIBLE);
                }
            } else {
                syncStatusLayout.setVisibility(View.GONE);
                if (syncProgressBar != null) {
                    syncProgressBar.setVisibility(View.GONE);
                }
            }
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        // Refresh data when returning to fragment
        if (isAdded()) {
            loadServicesFromDatabase();
            loadPromotionsFromDatabase();
            updateWelcomeMessage();
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        syncManager.setSyncListener(null);
    }

    // =========================================================================
    // SyncManager.SyncListener Implementation
    // =========================================================================

    @Override
    public void onSyncStarted() {
        isSyncing = true;
        if (getActivity() != null) {
            getActivity().runOnUiThread(() -> {
                showSyncStatus(true, "Синхронизация...");
                swipeRefreshLayout.setRefreshing(true);
            });
        }
    }

    @Override
    public void onSyncProgress(String message) {
        if (getActivity() != null) {
            getActivity().runOnUiThread(() -> {
                showSyncStatus(true, message);
            });
        }
    }

    @Override
    public void onSyncCompleted(boolean success, String message) {
        if (getActivity() != null) {
            getActivity().runOnUiThread(() -> {
                showSyncStatus(false, "");
                swipeRefreshLayout.setRefreshing(false);

                if (success) {
                    // Обновляем все данные
                    loadServicesFromDatabase();
                    loadPromotionsFromDatabase();

                    // Обновляем время последней синхронизации
                    sessionManager.setLastSyncTime(System.currentTimeMillis());

                    showToast("Данные обновлены");
                } else {
                    showToast("Ошибка синхронизации: " + message);
                }

                isSyncing = false;
            });
        }
    }

    // =========================================================================
    // AsyncTask Classes
    // =========================================================================

    private class LoadServicesTask extends AsyncTask<Void, Void, List<Service>> {

        @Override
        protected void onPreExecute() {
            super.onPreExecute();
            Log.d(TAG, "Loading services from database...");
        }

        @Override
        protected List<Service> doInBackground(Void... voids) {
            try {
                List<Service> services = database.serviceDao().getAll();
                Log.d(TAG, "Loaded " + (services != null ? services.size() : 0) + " services");
                return services != null ? services : new ArrayList<>();
            } catch (Exception e) {
                Log.e(TAG, "Error loading services: " + e.getMessage(), e);
                return new ArrayList<>();
            }
        }

        @Override
        protected void onPostExecute(List<Service> services) {
            if (!isAdded() || getActivity() == null) {
                Log.w(TAG, "Fragment not attached, skipping UI update");
                return;
            }

            try {
                if (services != null && !services.isEmpty()) {
                    allServicesList.clear();
                    allServicesList.addAll(services);

                    // Setup category filter spinner
                    setupCategorySpinner(services);

                    // Show all services by default
                    filterServicesByCategory("Все категории");

                } else {
                    allServicesList.clear();
                    filteredServicesList.clear();
                    servicesAdapter.updateData(new ArrayList<>());

                    // Setup empty spinner
                    setupEmptyCategorySpinner();
                }
            } catch (Exception e) {
                Log.e(TAG, "Error in onPostExecute: " + e.getMessage(), e);
            }
        }

        private void setupCategorySpinner(List<Service> services) {
            if (!isAdded() || getContext() == null) {
                return;
            }

            try {
                Set<String> categories = new HashSet<>();
                categories.add("Все категории");

                for (Service service : services) {
                    if (service.category != null && !service.category.isEmpty()) {
                        categories.add(service.category);
                    }
                }

                List<String> categoryList = new ArrayList<>(categories);
                java.util.Collections.sort(categoryList);

                ArrayAdapter<String> adapter = new ArrayAdapter<>(
                        getContext(),
                        android.R.layout.simple_spinner_item,
                        categoryList
                );
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                spinnerCategoryFilter.setAdapter(adapter);

                Log.d(TAG, "Category spinner setup with " + categoryList.size() + " categories");

            } catch (Exception e) {
                Log.e(TAG, "Error setting up category spinner: " + e.getMessage(), e);
            }
        }

        private void setupEmptyCategorySpinner() {
            if (!isAdded() || getContext() == null) {
                return;
            }

            try {
                List<String> categoryList = new ArrayList<>();
                categoryList.add("Все категории");

                ArrayAdapter<String> adapter = new ArrayAdapter<>(
                        getContext(),
                        android.R.layout.simple_spinner_item,
                        categoryList
                );
                adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                spinnerCategoryFilter.setAdapter(adapter);

            } catch (Exception e) {
                Log.e(TAG, "Error setting up empty spinner: " + e.getMessage(), e);
            }
        }
    }

    private class LoadPromotionsTask extends AsyncTask<Void, Void, List<Promotion>> {

        @Override
        protected List<Promotion> doInBackground(Void... voids) {
            try {
                // TODO: Заменить на реальный запрос из БД, когда будет создан PromotionDao
                // Пока возвращаем тестовые данные
                return createTestPromotions();
            } catch (Exception e) {
                Log.e(TAG, "Error loading promotions: " + e.getMessage(), e);
                return new ArrayList<>();
            }
        }

        @Override
        protected void onPostExecute(List<Promotion> promotions) {
            if (!isAdded() || getActivity() == null) {
                return;
            }

            try {
                if (promotions != null && !promotions.isEmpty()) {
                    promotionsList.clear();
                    promotionsList.addAll(promotions);
                    promotionsAdapter.notifyDataSetChanged();

                    Log.d(TAG, "Loaded " + promotions.size() + " promotions");
                }
            } catch (Exception e) {
                Log.e(TAG, "Error updating promotions: " + e.getMessage(), e);
            }
        }

        private List<Promotion> createTestPromotions() {
            List<Promotion> testPromotions = new ArrayList<>();

            testPromotions.add(new Promotion(
                    "Сезонное ТО со скидкой 20%",
                    "Полное ТО со скидкой",
                    "Комплексное техническое обслуживание включает:\n• Замена моторного масла и фильтра\n• Замена воздушного фильтра\n• Замена салонного фильтра\n• Проверка всех жидкостей\n• Компьютерная диагностика\n• Проверка тормозной системы",
                    "Акция действует при предварительной записи",
                    "🔧",
                    20,
                    "до 30 ноября"
            ));

            testPromotions.add(new Promotion(
                    "Бесплатная диагностика ходовой",
                    "Диагностика ходовой бесплатно",
                    "Полная диагностика подвески и ходовой части:\n• Проверка амортизаторов\n• Диагностика шаровых опор\n• Проверка сайлентблоков\n• Осмотр ШРУСов\n• Проверка стоек стабилизатора\n• Диагностика рулевых тяг",
                    "Бесплатно при любом ремонте в нашем сервисе",
                    "🛞",
                    100,
                    "постоянно"
            ));

            testPromotions.add(new Promotion(
                    "Зимняя подготовка авто",
                    "Комплекс услуг к зиме",
                    "Подготовка автомобиля к зимнему сезону:\n• Замена летней резины на зимнюю\n• Проверка системы отопления\n• Замена охлаждающей жидкости\n• Проверка аккумулятора\n• Обработка уплотнителей дверей\n• Проверка стеклоочистителей",
                    "При комплексной подготовке скидка 15%",
                    "❄️",
                    15,
                    "до 15 декабря"
            ));

            testPromotions.add(new Promotion(
                    "Чистка кондиционера в подарок",
                    "Чистка кондиционера бесплатно",
                    "При замене салонного фильтра получаете:\n• Полную чистку системы кондиционирования\n• Обработку антибактериальным составом\n• Устранение неприятных запахов\n• Проверку работы кондиционера\n• Заправку фреоном при необходимости",
                    "Только при замене оригинального фильтра",
                    "💨",
                    100,
                    "до 25 декабря"
            ));

            return testPromotions;
        }
    }
}