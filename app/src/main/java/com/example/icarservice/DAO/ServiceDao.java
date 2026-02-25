package com.example.icarservice.DAO;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import androidx.room.Delete;

import com.example.icarservice.Database.Service;
import java.util.List;

@Dao
public interface ServiceDao {
    @Insert
    void insert(Service service);

    @Insert
    void insertAll(List<Service> services);

    @Insert
    void insertAll(Service... services);

    @Update
    void update(Service service);

    @Delete
    void delete(Service service);

    @Query("SELECT * FROM services") // Используем правильное имя таблицы
    List<Service> getAll();

    @Query("SELECT * FROM services WHERE isActive = 1")
    List<Service> getActiveServices();

    @Query("SELECT * FROM services WHERE category = :category")
    List<Service> getServicesByCategory(String category);

    @Query("SELECT * FROM services WHERE serviceId = :serviceId")
    Service getById(int serviceId);

    @Query("SELECT DISTINCT category FROM services WHERE category IS NOT NULL")
    List<String> getAllCategories();

    @Query("DELETE FROM services")
    void deleteAll();

    @Query("SELECT COUNT(*) FROM services")
    int getCount();
}