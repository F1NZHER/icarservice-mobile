package com.example.icarservice.Fragment;

import android.os.AsyncTask;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.fragment.app.Fragment;

import com.example.icarservice.Database.AppDatabase;
import com.example.icarservice.R;
import com.example.icarservice.Database.ServiceStation;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.yandex.mapkit.Animation;
import com.yandex.mapkit.MapKitFactory;
import com.yandex.mapkit.geometry.Point;
import com.yandex.mapkit.map.CameraPosition;
import com.yandex.mapkit.map.IconStyle;
import com.yandex.mapkit.map.MapObjectTapListener;
import com.yandex.mapkit.map.PlacemarkMapObject;
import com.yandex.mapkit.mapview.MapView;
import com.yandex.runtime.image.ImageProvider;

import java.util.List;

public class MapFragment extends Fragment {

    private MapView mapView;
    private AppDatabase database;
    private List<ServiceStation> serviceStations;
    private boolean isFragmentDestroyed = false;
    private boolean dataLoaded = false;
    private TextView tvMapStatus;

    private ImageProvider markerIcon;

    public MapFragment() {
        // Required empty public constructor
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        database = AppDatabase.getDatabase(requireContext());

        // Инициализируем иконку маркера
        markerIcon = ImageProvider.fromResource(requireContext(), R.drawable.ic_service_station);

        Log.d("MapFragment", "onCreate: database initialized");
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_map, container, false);

        // Инициализируем MapView
        mapView = view.findViewById(R.id.yandex_mapview);
        tvMapStatus = view.findViewById(R.id.tv_map_status);

        try {
            String version = "4.30.0-lite"; // Указываем версию вручную
            Log.d("MapFragment", "MapKit version: " + version);
        } catch (Exception e) {
            Log.e("MapFragment", "Failed to get MapKit version", e);
        }

        // ДИАГНОСТИКА 2: Проверяем API ключ
        try {
            MapKitFactory.getInstance();
            Log.d("MapFragment", "MapKitFactory instance OK");
        } catch (Exception e) {
            Log.e("MapFragment", "MapKitFactory not initialized!", e);
            tvMapStatus.setVisibility(View.VISIBLE);
            tvMapStatus.setText("Ошибка: MapKit не инициализирован");
            tvMapStatus.setBackgroundColor(0xFFFF0000);
            tvMapStatus.setTextColor(0xFFFFFFFF);
        }

        // НАСТРОЙКА КАРТЫ - улучшенная версия
        try {
            // Включаем все жесты
            mapView.getMap().setZoomGesturesEnabled(true);
            mapView.getMap().setScrollGesturesEnabled(true);
            mapView.getMap().setRotateGesturesEnabled(true);
            mapView.getMap().setTiltGesturesEnabled(true);

            // Устанавливаем тип карты
            mapView.getMap().setMapType(com.yandex.mapkit.map.MapType.VECTOR_MAP);

            // Отключаем ночной режим
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.P) {
                mapView.getMap().setNightModeEnabled(false);
            }

            // Устанавливаем более контрастную тему
            mapView.getMap().set2DMode(false);

            Log.d("MapFragment", "Map configured successfully");
            tvMapStatus.setVisibility(View.GONE);

        } catch (Exception e) {
            Log.e("MapFragment", "Error configuring map", e);
            tvMapStatus.setVisibility(View.VISIBLE);
            tvMapStatus.setText("Ошибка настройки карты: " + e.getMessage());
            tvMapStatus.setBackgroundColor(0xFFFF0000);
        }

        Point startPoint = new Point(52.5361, 103.8865); // Ангарск
        try {
            mapView.getMap().move(
                    new CameraPosition(startPoint, 10.0f, 0.0f, 0.0f), // Зум 10 для обзора области
                    new Animation(Animation.Type.SMOOTH, 1f),
                    null
            );
            Log.d("MapFragment", "Camera moved to Angarsk");
        } catch (Exception e) {
            Log.e("MapFragment", "Error moving camera", e);
        }

        // Настройка FAB
        FloatingActionButton fabMyLocation = view.findViewById(R.id.fab_my_location);
        fabMyLocation.setOnClickListener(v -> moveToCurrentLocation());

        FloatingActionButton fabReload = view.findViewById(R.id.fab_reload);
        if (fabReload != null) {
            fabReload.setOnClickListener(v -> reloadServiceStations());
        }

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        if (!dataLoaded) {
            loadServiceStations();
        }
    }

    @Override
    public void onStart() {
        super.onStart();
        isFragmentDestroyed = false;

        try {
            if (mapView != null) {
                mapView.onStart();
                Log.d("MapFragment", "mapView.onStart() called");

                // Проверяем, загружена ли карта
                MapKitFactory.getInstance().onStart();
                Log.d("MapFragment", "MapKitFactory.onStart() called");


                // Проверяем видимость
                Log.d("MapFragment", "Map is visible: " + mapView.isShown());
                Log.d("MapFragment", "Map width/height: " + mapView.getWidth() + "x" + mapView.getHeight());
            }
        } catch (Exception e) {
            Log.e("MapFragment", "Error in onStart", e);
        }
    }

    @Override
    public void onStop() {
        super.onStop();
        try {
            if (mapView != null) {
                mapView.onStop();
            }
            MapKitFactory.getInstance().onStop();
        } catch (Exception e) {
            Log.e("MapFragment", "Error in onStop", e);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        isFragmentDestroyed = true;
        dataLoaded = false;
        if (mapView != null) {
            mapView.onStop();
            mapView = null;
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        isFragmentDestroyed = true;
    }

    private void addServiceStationMarkers() {
        if (!isAdded() || getContext() == null || isFragmentDestroyed || mapView == null) {
            return;
        }

        if (serviceStations == null || serviceStations.isEmpty()) {
            if (isAdded()) {
                Toast.makeText(requireContext(), "Нет данных о СТО для отображения", Toast.LENGTH_SHORT).show();
            }
            return;
        }

        try {
            // Очищаем старые маркеры
            mapView.getMap().getMapObjects().clear();

            // Создаем новую коллекцию
            com.yandex.mapkit.map.MapObjectCollection mapObjects =
                    mapView.getMap().getMapObjects().addCollection();

            int markersAdded = 0;
            for (ServiceStation station : serviceStations) {
                if (isValidCoordinates(station.latitude, station.longitude)) {
                    Point position = new Point(station.latitude, station.longitude);

                    PlacemarkMapObject placemark = mapObjects.addPlacemark(position, markerIcon);

                    IconStyle iconStyle = new IconStyle();
                    iconStyle.setAnchor(new android.graphics.PointF(0.5f, 1.0f));
                    iconStyle.setZIndex(1.0f);
                    iconStyle.setScale(1.0f);
                    placemark.setIconStyle(iconStyle);

                    placemark.setUserData(station);
                    placemark.addTapListener(createStationTapListener());

                    markersAdded++;
                    Log.d("MapFragment", "Added marker: " + station.address);
                }
            }

            if (isAdded()) {
                String message = markersAdded > 0 ?
                        "Загружено СТО: " + markersAdded :
                        "Нет СТО с корректными координатами";
                Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();

                if (markersAdded > 0) {
                    adjustCameraToShowAllMarkers();
                }
            }

            dataLoaded = true;

        } catch (Exception e) {
            Log.e("MapFragment", "Error adding markers: " + e.getMessage(), e);
            if (isAdded()) {
                Toast.makeText(requireContext(), "Ошибка отображения СТО", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private boolean isValidCoordinates(double latitude, double longitude) {
        return latitude != 0.0 && longitude != 0.0 &&
                latitude >= 50.0 && latitude <= 60.0 &&
                longitude >= 95.0 && longitude <= 120.0 &&
                Math.abs(latitude) <= 90 && Math.abs(longitude) <= 180;
    }

    private MapObjectTapListener createStationTapListener() {
        return (mapObject, point) -> {
            ServiceStation tappedStation = (ServiceStation) mapObject.getUserData();
            if (tappedStation != null && isAdded()) {
                showStationInfo(tappedStation);
                moveCameraToStation(tappedStation);
            }
            return true;
        };
    }

    private void showStationInfo(ServiceStation station) {
        if (station != null && isAdded()) {
            String message = "🚗 СТО\n📍 " + station.address;

            new android.app.AlertDialog.Builder(requireContext())
                    .setTitle("Информация о СТО")
                    .setMessage(message)
                    .setPositiveButton("OK", null)
                    .show();
        }
    }

    private void moveCameraToStation(ServiceStation station) {
        if (isValidCoordinates(station.latitude, station.longitude)) {
            Point stationPoint = new Point(station.latitude, station.longitude);
            mapView.getMap().move(
                    new CameraPosition(stationPoint, 15.0f, 0.0f, 0.0f),
                    new Animation(Animation.Type.SMOOTH, 0.3f),
                    null
            );
        }
    }

    private void adjustCameraToShowAllMarkers() {
        if (serviceStations == null || serviceStations.isEmpty()) return;

        try {
            double minLat = 90.0, maxLat = -90.0;
            double minLon = 180.0, maxLon = -180.0;
            int validStations = 0;

            for (ServiceStation station : serviceStations) {
                // Используйте ту же проверку, что и выше
                if (station.latitude != 0.0 && station.longitude != 0.0) {
                    minLat = Math.min(minLat, station.latitude);
                    maxLat = Math.max(maxLat, station.latitude);
                    minLon = Math.min(minLon, station.longitude);
                    maxLon = Math.max(maxLon, station.longitude);
                    validStations++;
                }
            }

            if (validStations > 0) {
                Point center = new Point((minLat + maxLat) / 2, (minLon + maxLon) / 2);
                float zoom = calculateZoomLevel(minLat, maxLat, minLon, maxLon);

                mapView.getMap().move(
                        new CameraPosition(center, zoom, 0.0f, 0.0f),
                        new Animation(Animation.Type.SMOOTH, 0.5f),
                        null
                );

                Log.d("MapFragment", "Camera adjusted to show " + validStations + " stations");
            }
        } catch (Exception e) {
            Log.e("MapFragment", "Error adjusting camera: " + e.getMessage());
        }
    }

    private float calculateZoomLevel(double minLat, double maxLat, double minLon, double maxLon) {
        double latDelta = maxLat - minLat;
        double lonDelta = maxLon - minLon;
        double maxDelta = Math.max(latDelta, lonDelta);

        if (maxDelta < 0.1) return 14.0f;
        if (maxDelta < 0.5) return 12.0f;
        if (maxDelta < 1.0) return 10.0f;
        if (maxDelta < 2.0) return 9.0f;
        if (maxDelta < 5.0) return 8.0f;
        return 7.0f;
    }

    private void moveToCurrentLocation() {
        // Перемещаем камеру в центр Ангарска
        Point angarsk = new Point(52.5361, 103.8865);
        mapView.getMap().move(
                new CameraPosition(angarsk, 12.0f, 0.0f, 0.0f),
                new Animation(Animation.Type.SMOOTH, 0.5f),
                null
        );
        Toast.makeText(requireContext(), "Ангарск", Toast.LENGTH_SHORT).show();
    }

    private void reloadServiceStations() {
        dataLoaded = false;
        loadServiceStations();
        Toast.makeText(requireContext(), "Обновление данных...", Toast.LENGTH_SHORT).show();
    }

    private void loadServiceStations() {
        if (!isAdded() || isFragmentDestroyed) {
            return;
        }

        new LoadStationsTask().execute();
    }

    private class LoadStationsTask extends AsyncTask<Void, Void, List<ServiceStation>> {
        @Override
        protected List<ServiceStation> doInBackground(Void... voids) {
            try {
                return database.serviceStationDao().getAll();
            } catch (Exception e) {
                Log.e("LoadStationsTask", "Error loading stations: " + e.getMessage());
                return null;
            }
        }

        @Override
        protected void onPostExecute(List<ServiceStation> stations) {
            if (!isAdded() || isFragmentDestroyed || getActivity() == null) {
                return;
            }

            if (stations != null && !stations.isEmpty()) {
                serviceStations = stations;
                addServiceStationMarkers();
            } else {
                Toast.makeText(requireContext(),
                        "База данных СТО пуста", Toast.LENGTH_LONG).show();
            }
        }
    }
}