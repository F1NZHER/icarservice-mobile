package com.example.icarservice.Activity;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.TimePicker;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.icarservice.Database.AppDatabase;
import com.example.icarservice.Database.Appointment;
import com.example.icarservice.Database.Car;
import com.example.icarservice.R;
import com.example.icarservice.Database.Service;
import com.example.icarservice.Database.ServiceStation;
import com.example.icarservice.Manager.SessionManager;
import com.example.icarservice.Adapter.SimpleServicesAdapter;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import okhttp3.Call;
import okhttp3.Callback;
import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class AppointmentActivity extends AppCompatActivity {

    private Spinner spinnerCar, spinnerCity, spinnerAddress, spinnerCategoryFilter;
    private EditText etComment;
    private CheckBox cbNotMyCar;
    private Button btnSelectDate, btnSelectTime, btnBookAppointment;
    private TextView tvSelectedDateTime, tvSelectedServices, tvTotalPrice;
    private RecyclerView recyclerViewServices;

    private SimpleServicesAdapter servicesAdapter;
    private List<Service> allServices;
    private List<Service> filteredServices;
    private List<Service> selectedServices;
    private ArrayAdapter<Car> carAdapter;
    private ArrayAdapter<String> cityAdapter, addressAdapter, categoryAdapter;

    private AppDatabase database;
    private SessionManager sessionManager;

    private List<Car> userCars;
    private List<ServiceStation> allStations;

    private Calendar selectedDateTime;
    private SimpleDateFormat dateFormat = new SimpleDateFormat("dd.MM.yyyy", Locale.getDefault());
    private SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());

    // Время работы СТО
    private static final int WORK_START_HOUR = 9;
    private static final int WORK_END_HOUR = 21;
    private static final int TIME_SLOT_INTERVAL = 30; // интервал в минутах

    // Telegram Bot Configuration
    private static final String TELEGRAM_BOT_TOKEN = "8411429549:AAFkBlVpJ8Ls4oE_seXdInU-JNBNN9h4tic";
    private static final String TELEGRAM_CHAT_ID = "-4850720180";
    private static final String TELEGRAM_API_URL = "https://api.telegram.org/bot" + TELEGRAM_BOT_TOKEN + "/sendMessage";

    private OkHttpClient httpClient;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_appointment);

        database = AppDatabase.getDatabase(this);
        sessionManager = new SessionManager(this);
        httpClient = new OkHttpClient();
        selectedDateTime = Calendar.getInstance();

        selectedServices = new ArrayList<>();
        filteredServices = new ArrayList<>();

        initViews();
        setupAdapters();
        loadDataFromDatabase();
        setupListeners();
    }

    private void initViews() {
        spinnerCar = findViewById(R.id.spinnerCar);
        spinnerCity = findViewById(R.id.spinnerCity);
        spinnerAddress = findViewById(R.id.spinnerAddress);
        spinnerCategoryFilter = findViewById(R.id.spinnerCategoryFilter);
        etComment = findViewById(R.id.etComment);
        cbNotMyCar = findViewById(R.id.cbNotMyCar);
        btnSelectDate = findViewById(R.id.btnSelectDate);
        btnSelectTime = findViewById(R.id.btnSelectTime);
        btnBookAppointment = findViewById(R.id.btnBookAppointment);
        tvSelectedDateTime = findViewById(R.id.tvSelectedDateTime);
        tvSelectedServices = findViewById(R.id.tvSelectedServices);
        tvTotalPrice = findViewById(R.id.tvTotalPrice);
        recyclerViewServices = findViewById(R.id.recyclerViewServices);

        // Настройка RecyclerView
        recyclerViewServices.setLayoutManager(new LinearLayoutManager(this));

        tvSelectedDateTime.setText("Дата и время не выбраны");
        tvSelectedServices.setText("Услуги не выбраны");
        tvTotalPrice.setText("Общая стоимость: 0 руб");
    }

    private void setupAdapters() {
        // Car adapter
        carAdapter = new ArrayAdapter<Car>(this, android.R.layout.simple_spinner_item) {
            @Override
            public View getView(int position, View convertView, android.view.ViewGroup parent) {
                View view = super.getView(position, convertView, parent);
                Car car = getItem(position);
                if (car != null) {
                    ((TextView) view).setText(car.carName + " (" + car.licensePlate + ")");
                }
                return view;
            }

            @Override
            public View getDropDownView(int position, View convertView, android.view.ViewGroup parent) {
                View view = super.getDropDownView(position, convertView, parent);
                Car car = getItem(position);
                if (car != null) {
                    ((TextView) view).setText(car.carName + " (" + car.licensePlate + ")");
                }
                return view;
            }
        };
        carAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCar.setAdapter(carAdapter);

        // City adapter
        cityAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, new ArrayList<>());
        cityAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCity.setAdapter(cityAdapter);

        // Address adapter
        addressAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, new ArrayList<>());
        addressAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerAddress.setAdapter(addressAdapter);

        // Category filter adapter
        categoryAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, new ArrayList<>());
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCategoryFilter.setAdapter(categoryAdapter);

        // Services adapter
        servicesAdapter = new SimpleServicesAdapter(filteredServices);
        recyclerViewServices.setAdapter(servicesAdapter);
    }

    private void loadDataFromDatabase() {
        new Thread(() -> {
            try {
                // Load user cars
                int currentUserId = sessionManager.getUserId();
                if (currentUserId != -1) {
                    userCars = database.userDao().getCarsByUserId(currentUserId);
                } else {
                    userCars = new ArrayList<>();
                }

                // Load service stations
                allStations = database.serviceStationDao().getAll();

                // Load services
                allServices = database.serviceDao().getAll();

                runOnUiThread(() -> {
                    updateCarSpinner();
                    updateCitySpinner();
                    updateCategoryFilter();
                    updateServicesList();

                    if ((allStations == null || allStations.isEmpty()) && isAdded()) {
                        Toast.makeText(AppointmentActivity.this,
                                "Нет доступных СТО. Данные загружаются...",
                                Toast.LENGTH_LONG).show();
                    }
                });

            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() -> {
                    if (isAdded()) {
                        Toast.makeText(AppointmentActivity.this,
                                "Ошибка загрузки данных: " + e.getMessage(),
                                Toast.LENGTH_LONG).show();
                    }
                });
            }
        }).start();
    }

    private void updateCarSpinner() {
        carAdapter.clear();
        if (userCars != null && !userCars.isEmpty()) {
            carAdapter.addAll(userCars);
            carAdapter.notifyDataSetChanged();
        } else {
            // Добавляем заглушку если нет автомобилей
            Car placeholder = new Car();
            placeholder.carName = "Нет доступных автомобилей";
            placeholder.licensePlate = "";
            carAdapter.add(placeholder);
            carAdapter.notifyDataSetChanged();
        }
    }

    private void updateCitySpinner() {
        cityAdapter.clear();
        if (allStations != null && !allStations.isEmpty()) {
            Set<String> cities = new HashSet<>();

            for (ServiceStation station : allStations) {
                // Извлекаем город из адреса (формат: "Регион, Город, Адрес")
                String city = extractCityFromAddress(station.address);
                if (city != null && !city.isEmpty()) {
                    cities.add(city);
                }
            }

            if (!cities.isEmpty()) {
                List<String> sortedCities = new ArrayList<>(cities);
                java.util.Collections.sort(sortedCities);
                cityAdapter.addAll(sortedCities);
                cityAdapter.notifyDataSetChanged();

                // Автоматически выбираем первый город и обновляем адреса
                if (spinnerCity.getCount() > 0) {
                    spinnerCity.setSelection(0);
                    updateAddressSpinner((String) spinnerCity.getSelectedItem());
                }
            } else {
                cityAdapter.add("Нет доступных городов");
                cityAdapter.notifyDataSetChanged();
            }
        } else {
            cityAdapter.add("Нет доступных СТО");
            cityAdapter.notifyDataSetChanged();
        }
    }

    private String extractCityFromAddress(String address) {
        if (address == null || address.isEmpty()) {
            return null;
        }

        try {
            // Разделяем адрес по запятым
            String[] parts = address.split(",");
            if (parts.length >= 2) {
                // Город обычно находится во второй части (после региона)
                String city = parts[1].trim();

                // Убираем возможные префиксы типа "г."
                if (city.startsWith("г.")) {
                    city = city.substring(2).trim();
                }

                return city;
            }
        } catch (Exception e) {
            Log.e("AppointmentActivity", "Ошибка извлечения города: " + e.getMessage());
        }

        return null;
    }

    private void updateAddressSpinner(String selectedCity) {
        addressAdapter.clear();

        if (selectedCity != null && !selectedCity.equals("Нет доступных городов") &&
                !selectedCity.equals("Нет доступных СТО") && allStations != null) {

            List<String> addresses = new ArrayList<>();
            for (ServiceStation station : allStations) {
                String city = extractCityFromAddress(station.address);
                if (city != null && city.equals(selectedCity)) {
                    addresses.add(station.address);
                }
            }

            if (!addresses.isEmpty()) {
                addressAdapter.addAll(addresses);
                addressAdapter.notifyDataSetChanged();

                // Автоматически выбираем первый адрес
                if (spinnerAddress.getCount() > 0) {
                    spinnerAddress.setSelection(0);
                }
            } else {
                addressAdapter.add("Нет СТО в выбранном городе");
                addressAdapter.notifyDataSetChanged();
            }
        } else {
            addressAdapter.add("Сначала выберите город");
            addressAdapter.notifyDataSetChanged();
        }
    }

    private void updateCategoryFilter() {
        categoryAdapter.clear();

        if (allServices != null && !allServices.isEmpty()) {
            Set<String> categories = new HashSet<>();
            categories.add("Все категории");

            for (Service service : allServices) {
                if (service.category != null && !service.category.isEmpty()) {
                    categories.add(service.category);
                }
            }

            List<String> categoryList = new ArrayList<>(categories);
            java.util.Collections.sort(categoryList);

            categoryAdapter.addAll(categoryList);
            categoryAdapter.notifyDataSetChanged();
        } else {
            categoryAdapter.add("Нет доступных категорий");
            categoryAdapter.notifyDataSetChanged();
        }
    }

    private void updateServicesList() {
        filteredServices.clear();

        if (allServices != null && !allServices.isEmpty()) {
            String selectedCategory = (String) spinnerCategoryFilter.getSelectedItem();

            if (selectedCategory == null || selectedCategory.equals("Все категории")) {
                filteredServices.addAll(allServices);
            } else {
                for (Service service : allServices) {
                    if (service.category != null && service.category.equals(selectedCategory)) {
                        filteredServices.add(service);
                    }
                }
            }
        }

        servicesAdapter.updateData(filteredServices);
    }

    private void setupListeners() {
        // City selection listener
        spinnerCity.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                String selectedCity = (String) parent.getItemAtPosition(position);
                if (selectedCity != null && !selectedCity.equals("Нет доступных городов") &&
                        !selectedCity.equals("Нет доступных СТО")) {
                    updateAddressSpinner(selectedCity);
                }
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        // Category filter listener
        spinnerCategoryFilter.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                updateServicesList();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        // Services selection listener
        servicesAdapter.setOnServiceSelectionListener(new SimpleServicesAdapter.OnServiceSelectionListener() {
            @Override
            public void onServiceSelectionChanged(List<Service> selectedServicesList, double totalPrice) {
                selectedServices = selectedServicesList;
                updateSelectedServicesDisplay(totalPrice);
            }
        });

        // Date picker
        btnSelectDate.setOnClickListener(v -> showDatePicker());

        // Time picker
        btnSelectTime.setOnClickListener(v -> showTimePicker());

        // Book appointment
        btnBookAppointment.setOnClickListener(v -> {
            if (validateForm()) {
                bookAppointment();
            }
        });

        // Not my car checkbox
        cbNotMyCar.setOnCheckedChangeListener((buttonView, isChecked) -> {
            spinnerCar.setEnabled(!isChecked);
            if (isChecked) {
                // Если выбрано "Не мой авто", добавляем заглушку
                if (spinnerCar.getAdapter() != null && spinnerCar.getAdapter().getCount() == 0) {
                    Car placeholder = new Car();
                    placeholder.carName = "Не мой автомобиль";
                    placeholder.licensePlate = "";
                    carAdapter.add(placeholder);
                    spinnerCar.setSelection(0);
                }
            }
        });
    }

    private void updateSelectedServicesDisplay(double totalPrice) {
        if (selectedServices.isEmpty()) {
            tvSelectedServices.setText("Услуги не выбраны");
            tvTotalPrice.setText("Общая стоимость: 0 руб");
        } else {
            StringBuilder servicesText = new StringBuilder();
            for (int i = 0; i < selectedServices.size(); i++) {
                Service service = selectedServices.get(i);
                servicesText.append(service.serviceName);
                if (i < selectedServices.size() - 1) {
                    servicesText.append(", ");
                }
            }
            tvSelectedServices.setText(servicesText.toString());

            int total = (int) Math.round(totalPrice);
            tvTotalPrice.setText("Общая стоимость: " + total + " руб");
        }
    }

    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();
        DatePickerDialog datePickerDialog = new DatePickerDialog(
                this,
                (view, year, month, dayOfMonth) -> {
                    selectedDateTime.set(Calendar.YEAR, year);
                    selectedDateTime.set(Calendar.MONTH, month);
                    selectedDateTime.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                    updateDateTimeDisplay();
                },
                selectedDateTime.get(Calendar.YEAR),
                selectedDateTime.get(Calendar.MONTH),
                selectedDateTime.get(Calendar.DAY_OF_MONTH)
        );

        datePickerDialog.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);
        datePickerDialog.show();
    }

    private void showTimePicker() {
        // Получаем текущее время
        Calendar currentTime = Calendar.getInstance();
        int currentHour = currentTime.get(Calendar.HOUR_OF_DAY);
        int currentMinute = currentTime.get(Calendar.MINUTE);

        // Создаем кастомный TimePickerDialog с ограничением по времени
        TimePickerDialog timePickerDialog = new TimePickerDialog(
                this,
                (view, hourOfDay, minute) -> {
                    // Округляем минуты до ближайшего интервала 30 минут
                    minute = roundToNearestInterval(minute);

                    // Проверяем, что время в пределах рабочего дня
                    if (hourOfDay < WORK_START_HOUR || hourOfDay >= WORK_END_HOUR) {
                        Toast.makeText(AppointmentActivity.this,
                                "Время работы СТО: с 9:00 до 21:00",
                                Toast.LENGTH_LONG).show();
                        return;
                    }

                    // Если выбрана сегодняшняя дата, проверяем чтобы время не было в прошлом
                    Calendar selectedDate = (Calendar) selectedDateTime.clone();
                    if (isToday(selectedDate)) {
                        Calendar now = Calendar.getInstance();
                        if (hourOfDay < now.get(Calendar.HOUR_OF_DAY) ||
                                (hourOfDay == now.get(Calendar.HOUR_OF_DAY) && minute <= now.get(Calendar.MINUTE))) {
                            Toast.makeText(AppointmentActivity.this,
                                    "Нельзя выбрать прошедшее время",
                                    Toast.LENGTH_LONG).show();
                            return;
                        }
                    }

                    selectedDateTime.set(Calendar.HOUR_OF_DAY, hourOfDay);
                    selectedDateTime.set(Calendar.MINUTE, minute);
                    updateDateTimeDisplay();
                },
                currentHour,
                roundToNearestInterval(currentMinute),
                true
        ) {
            @Override
            public void onTimeChanged(TimePicker view, int hourOfDay, int minute) {
                super.onTimeChanged(view, hourOfDay, minute);

                // Округляем минуты в реальном времени при изменении
                minute = roundToNearestInterval(minute);

                // Обновляем время в пикере
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.M) {
                    view.setMinute(minute);
                }

                // Показываем подсказку о времени работы
                if (hourOfDay < WORK_START_HOUR || hourOfDay >= WORK_END_HOUR) {
                    view.setBackgroundColor(getResources().getColor(android.R.color.holo_red_light));
                } else {
                    view.setBackgroundColor(getResources().getColor(android.R.color.transparent));
                }
            }
        };

        // Устанавливаем заголовок с информацией о времени работы
        timePickerDialog.setTitle("Выберите время (9:00 - 21:00, интервал 30 мин)");
        timePickerDialog.show();
    }

    /**
     * Округляет минуты до ближайшего интервала 30 минут
     */
    private int roundToNearestInterval(int minute) {
        if (minute < 15) {
            return 0;
        } else if (minute < 45) {
            return 30;
        } else {
            return 0; // При 45+ минут переходим к следующему часу
        }
    }

    /**
     * Проверяет, является ли выбранная дата сегодняшним днем
     */
    private boolean isToday(Calendar date) {
        Calendar today = Calendar.getInstance();
        return date.get(Calendar.YEAR) == today.get(Calendar.YEAR) &&
                date.get(Calendar.MONTH) == today.get(Calendar.MONTH) &&
                date.get(Calendar.DAY_OF_MONTH) == today.get(Calendar.DAY_OF_MONTH);
    }

    private void updateDateTimeDisplay() {
        String date = dateFormat.format(selectedDateTime.getTime());
        String time = timeFormat.format(selectedDateTime.getTime());
        tvSelectedDateTime.setText(date + " " + time);

        // Показываем информацию о времени работы
        Toast.makeText(this, "Время работы СТО: 9:00 - 21:00", Toast.LENGTH_SHORT).show();
    }

    private boolean validateForm() {
        // Проверка автомобиля
        if (!cbNotMyCar.isChecked()) {
            if (userCars == null || userCars.isEmpty()) {
                Toast.makeText(this, "Нет доступных автомобилей", Toast.LENGTH_SHORT).show();
                return false;
            }

            Car selectedCar = (Car) spinnerCar.getSelectedItem();
            if (selectedCar == null || selectedCar.carName.equals("Нет доступных автомобилей")) {
                Toast.makeText(this, "Выберите автомобиль", Toast.LENGTH_SHORT).show();
                return false;
            }
        }

        // Проверка города
        if (spinnerCity.getSelectedItem() == null ||
                spinnerCity.getSelectedItem().toString().equals("Нет доступных городов") ||
                spinnerCity.getSelectedItem().toString().equals("Нет доступных СТО")) {
            Toast.makeText(this, "Выберите город", Toast.LENGTH_SHORT).show();
            return false;
        }

        // Проверка адреса
        if (spinnerAddress.getSelectedItem() == null ||
                spinnerAddress.getSelectedItem().toString().equals("Нет СТО в выбранном городе") ||
                spinnerAddress.getSelectedItem().toString().equals("Сначала выберите город")) {
            Toast.makeText(this, "Выберите адрес СТО", Toast.LENGTH_SHORT).show();
            return false;
        }

        // Проверка услуг
        if (selectedServices.isEmpty()) {
            Toast.makeText(this, "Выберите хотя бы одну услугу", Toast.LENGTH_SHORT).show();
            return false;
        }

        // Проверка даты и времени
        if (tvSelectedDateTime.getText().toString().equals("Дата и время не выбраны")) {
            Toast.makeText(this, "Выберите дату и время", Toast.LENGTH_SHORT).show();
            return false;
        }

        // Дополнительная проверка времени
        int selectedHour = selectedDateTime.get(Calendar.HOUR_OF_DAY);
        int selectedMinute = selectedDateTime.get(Calendar.MINUTE);

        if (selectedHour < WORK_START_HOUR || selectedHour >= WORK_END_HOUR) {
            Toast.makeText(this, "Время работы СТО: с 9:00 до 21:00", Toast.LENGTH_LONG).show();
            return false;
        }

        if (selectedMinute != 0 && selectedMinute != 30) {
            Toast.makeText(this, "Время должно быть кратно 30 минутам", Toast.LENGTH_LONG).show();
            return false;
        }

        return true;
    }

    private void bookAppointment() {
        new Thread(() -> {
            try {
                // Create appointment object
                Appointment appointment = createAppointment();

                // Save to database
                long appointmentId = database.appointmentDao().insert(appointment);

                // Send to Telegram
                sendToTelegram(appointment);

                runOnUiThread(() -> {
                    Toast.makeText(AppointmentActivity.this,
                            "Запись успешно создана и отправлена!", Toast.LENGTH_LONG).show();

                    // Return to main activity
                    Intent intent = new Intent(AppointmentActivity.this, MainActivity.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                    startActivity(intent);
                    finish();
                });

            } catch (Exception e) {
                e.printStackTrace();
                runOnUiThread(() ->
                        Toast.makeText(AppointmentActivity.this,
                                "Ошибка при создании записи: " + e.getMessage(), Toast.LENGTH_LONG).show());
            }
        }).start();
    }

    private Appointment createAppointment() {
        Appointment appointment = new Appointment();
        appointment.userId = sessionManager.getUserId();

        if (!cbNotMyCar.isChecked() && userCars != null && !userCars.isEmpty()) {
            Car selectedCar = (Car) spinnerCar.getSelectedItem();
            appointment.carId = selectedCar.carId;
        } else {
            appointment.carId = -1; // Indicates "not my car"
        }

        // Find station ID
        String selectedAddress = (String) spinnerAddress.getSelectedItem();
        for (ServiceStation station : allStations) {
            if (station.address.equals(selectedAddress)) {
                appointment.stationId = station.stationId;
                break;
            }
        }

        // Объединяем названия выбранных услуг
        StringBuilder servicesBuilder = new StringBuilder();
        for (Service service : selectedServices) {
            if (servicesBuilder.length() > 0) {
                servicesBuilder.append(", ");
            }
            servicesBuilder.append(service.serviceName);
        }
        appointment.serviceType = servicesBuilder.toString();

        appointment.comment = etComment.getText().toString();
        appointment.appointmentDate = selectedDateTime.getTimeInMillis();
        appointment.isNotMyCar = cbNotMyCar.isChecked();

        return appointment;
    }

    private void sendToTelegram(Appointment appointment) {
        try {
            String message = createTelegramMessage(appointment);

            // Create JSON payload
            String json = "{\"chat_id\": \"" + TELEGRAM_CHAT_ID + "\", \"text\": \"" + message + "\", \"parse_mode\": \"HTML\"}";

            RequestBody body = RequestBody.create(
                    MediaType.parse("application/json; charset=utf-8"),
                    json
            );

            Request request = new Request.Builder()
                    .url(TELEGRAM_API_URL)
                    .post(body)
                    .build();

            httpClient.newCall(request).enqueue(new Callback() {
                @Override
                public void onFailure(Call call, IOException e) {
                    runOnUiThread(() ->
                            Toast.makeText(AppointmentActivity.this,
                                    "Ошибка отправки в Telegram", Toast.LENGTH_SHORT).show());
                }

                @Override
                public void onResponse(Call call, Response response) throws IOException {
                    if (!response.isSuccessful()) {
                        runOnUiThread(() ->
                                Toast.makeText(AppointmentActivity.this,
                                        "Ошибка Telegram API", Toast.LENGTH_SHORT).show());
                    }
                }
            });

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private String createTelegramMessage(Appointment appointment) {
        StringBuilder message = new StringBuilder();
        message.append("🚗 <b>НОВАЯ ЗАПИСЬ НА СТО</b>\n\n");

        // Car information
        if (appointment.isNotMyCar) {
            message.append("🏎 <b>Автомобиль:</b> Не мой авто\n");
        } else {
            Car car = getCarById(appointment.carId);
            if (car != null) {
                message.append("🏎 <b>Автомобиль:</b> ").append(car.carName)
                        .append(" (").append(car.licensePlate).append(")\n");
            }
        }

        // Service information
        message.append("🔧 <b>Услуги:</b> ").append(appointment.serviceType).append("\n");

        // Station information
        ServiceStation station = getStationById(appointment.stationId);
        if (station != null) {
            message.append("📍 <b>СТО:</b> ").append(station.address).append("\n");
        }

        // Date and time
        String dateTime = dateFormat.format(appointment.appointmentDate) + " " +
                timeFormat.format(appointment.appointmentDate);
        message.append("📅 <b>Дата и время:</b> ").append(dateTime).append("\n");

        // Comment
        if (appointment.comment != null && !appointment.comment.isEmpty()) {
            message.append("💬 <b>Комментарий:</b> ").append(appointment.comment).append("\n");
        }

        // User info
        message.append("\n👤 <b>Пользователь:</b> ").append(sessionManager.getUsername());

        return message.toString();
    }

    private Car getCarById(int carId) {
        if (userCars != null) {
            for (Car car : userCars) {
                if (car.carId == carId) {
                    return car;
                }
            }
        }
        return null;
    }

    private ServiceStation getStationById(int stationId) {
        if (allStations != null) {
            for (ServiceStation station : allStations) {
                if (station.stationId == stationId) {
                    return station;
                }
            }
        }
        return null;
    }

    // Добавьте этот метод для проверки активности
    private boolean isAdded() {
        return !isFinishing() && !isDestroyed();
    }
}