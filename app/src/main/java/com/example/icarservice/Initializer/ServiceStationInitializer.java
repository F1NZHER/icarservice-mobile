package com.example.icarservice.Initializer;

import android.util.Log;

import com.example.icarservice.Database.ServiceStation;
import com.example.icarservice.DAO.ServiceStationDao;

import java.util.List;

public class ServiceStationInitializer {

    private static final String TAG = "ServiceStationInitializer";

    public static void initialize(ServiceStationDao dao) {
        try {
            List<ServiceStation> existingStations = dao.getAll();

            if (existingStations.isEmpty()) {
                Log.d(TAG, "Добавляем тестовые данные СТО...");

                ServiceStation[] stations = {
                        // Ангарск
                        new ServiceStation("Иркутская область, г.Ангарск, 32 микрорайон, дом 4", 52.5350, 103.8860),
                        new ServiceStation("Иркутская область, г.Ангарск, 30 микрорайон, дом 6", 52.5400, 103.8900),
                        new ServiceStation("Иркутская область, г.Ангарск, 18 микрорайон, дом 12", 52.5300, 103.8820),
                        new ServiceStation("Иркутская область, г.Ангарск, 8 микрорайон, дом 3", 52.5450, 103.8950),
                        new ServiceStation("Иркутская область, г.Ангарск, 12 микрорайон, дом 8", 52.5380, 103.8800),

                        // Иркутск
                        new ServiceStation("Иркутская область, г.Иркутск, ул. Ленина, 15", 52.2864, 104.2807),
                        new ServiceStation("Иркутская область, г.Иркутск, ул. Карла Маркса, 40", 52.2890, 104.2750),
                        new ServiceStation("Иркутская область, г.Иркутск, ул. Байкальская, 125", 52.2950, 104.2900),
                        new ServiceStation("Иркутская область, г.Иркутск, ул. Декабрьских Событий, 45", 52.2820, 104.2700),

                        // Шелехов
                        new ServiceStation("Иркутская область, г.Шелехов, 1-й микрорайон, 25", 52.2139, 104.0967),
                        new ServiceStation("Иркутская область, г.Шелехов, ул. Ленина, 12", 52.2100, 104.1000),

                        // Усолье-Сибирское
                        new ServiceStation("Иркутская область, г.Усолье-Сибирское, ул. Крупской, 8", 52.7561, 103.6389),
                        new ServiceStation("Иркутская область, г.Усолье-Сибирское, ул. Карла Маркса, 15", 52.7500, 103.6400),

                        // Братск
                        new ServiceStation("Иркутская область, г.Братск, ж/р Центральный, 15", 56.1322, 101.6140),
                        new ServiceStation("Иркутская область, г.Братск, ул. Мира, 35", 56.1300, 101.6100),

                        // Усть-Илимск
                        new ServiceStation("Иркутская область, г.Усть-Илимск, ул. Карла Маркса, 5", 58.0000, 102.6619),

                        // Усть-Кут
                        new ServiceStation("Иркутская область, г.Усть-Кут, ул. Кирова, 12", 56.7928, 105.7750),

                        // Черемхово
                        new ServiceStation("Иркутская область, г.Черемхово, ул. Ленина, 25", 53.1361, 103.0750),

                        // Саянск
                        new ServiceStation("Иркутская область, г.Саянск, мкр. Юбилейный, 15", 54.1500, 102.1667),

                        // Тайшет
                        new ServiceStation("Иркутская область, г.Тайшет, ул. Кирова, 45", 55.9333, 98.0167),

                        // Зима
                        new ServiceStation("Иркутская область, г.Зима, ул. Ленина, 8", 53.9167, 102.0500),

                        // Тулун
                        new ServiceStation("Иркутская область, г.Тулун, ул. Ленина, 32", 54.5667, 100.5667),

                        // Нижнеудинск
                        new ServiceStation("Иркутская область, г.Нижнеудинск, ул. Ленина, 18", 54.8833, 99.0333),

                        // Слюдянка
                        new ServiceStation("Иркутская область, г.Слюдянка, ул. Ленина, 55", 51.6667, 103.7167),

                        // Байкальск
                        new ServiceStation("Иркутская область, г.Байкальск, ул. Горького, 12", 51.5167, 104.1500)
                };

                dao.insertAll(stations);
                Log.d(TAG, "Добавлено СТО: " + stations.length);

                // Проверяем добавленные данные
                List<ServiceStation> addedStations = dao.getAll();
                Log.d(TAG, "Всего СТО в базе: " + addedStations.size());

            } else {
                Log.d(TAG, "В базе уже есть СТО: " + existingStations.size());
            }
        } catch (Exception e) {
            Log.e(TAG, "Ошибка инициализации СТО: " + e.getMessage());
            e.printStackTrace();
        }
    }
}