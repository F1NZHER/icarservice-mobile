package com.example.icarservice.DAO;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.icarservice.Database.Car;
import com.example.icarservice.Database.User;

import java.util.List;

@Dao
public interface UserDao {
    // ============= БАЗОВЫЕ ОПЕРАЦИИ =============

    @Query("SELECT * FROM users")
    List<User> getAll();

    @Query("SELECT * FROM users WHERE uid = :uid LIMIT 1")
    User getById(int uid);

    @Insert
    long insert(User user);

    @Update
    void update(User user);

    @Delete
    void delete(User user);

    @Query("DELETE FROM users")
    void deleteAll();

    @Query("SELECT COUNT(*) FROM users")
    int getCount();

    // ============= ПОИСК ПО ПОЛЯМ =============

    @Query("SELECT * FROM users WHERE phoneNumber = :phoneNumber AND password = :password LIMIT 1")
    User findByPhoneAndPassword(String phoneNumber, String password);

    @Query("SELECT * FROM users WHERE phoneNumber = :phoneNumber LIMIT 1")
    User findByPhone(String phoneNumber);

    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    User findByEmail(String email);

    @Query("SELECT * FROM users WHERE name = :name LIMIT 1")
    User findByName(String name);

    // ============= ПРОВЕРКА СУЩЕСТВОВАНИЯ =============

    @Query("SELECT COUNT(*) FROM users WHERE phoneNumber = :phoneNumber")
    int checkPhoneExists(String phoneNumber);

    @Query("SELECT COUNT(*) FROM users WHERE email = :email")
    int checkEmailExists(String email);

    @Query("SELECT COUNT(*) FROM users WHERE name = :name")
    int checkNameExists(String name);

    // ============= ОБНОВЛЕНИЕ СТАТУСОВ =============

    @Query("UPDATE users SET isEmailVerified = :isVerified WHERE email = :email")
    void updateEmailVerificationStatus(String email, boolean isVerified);

    @Query("UPDATE users SET isActive = :isActive WHERE uid = :uid")
    void setActiveStatus(int uid, boolean isActive);

    @Query("UPDATE users SET lastLoginAt = :lastLogin WHERE uid = :uid")
    void updateLastLogin(int uid, long lastLogin);

    // ============= РАБОТА С АВТОМОБИЛЯМИ =============

    @Query("SELECT * FROM cars WHERE userId = :userId ORDER BY createdAt DESC")
    List<Car> getCarsByUserId(int userId);

    @Query("SELECT COUNT(*) FROM cars WHERE userId = :userId")
    int getCarCountByUserId(int userId);

    @Query("SELECT COUNT(*) FROM cars WHERE licensePlate = :licensePlate AND userId != :userId")
    int checkLicensePlateExists(String licensePlate, int userId);

    @Query("SELECT COUNT(*) FROM cars WHERE vinNumber = :vinNumber AND userId != :userId")
    int checkVinNumberExists(String vinNumber, int userId);

    @Insert
    long insertCar(Car car);

    @Update
    void updateCar(Car car);

    @Delete
    void deleteCar(Car car);

    @Query("DELETE FROM cars WHERE userId = :userId")
    void deleteAllCarsForUser(int userId);

    // ============= ФИЛЬТРАЦИЯ ПО РОЛЯМ =============

    @Query("SELECT * FROM users WHERE role = :role")
    List<User> getUsersByRole(String role);

    @Query("SELECT * FROM users WHERE isActive = :isActive")
    List<User> getUsersByActiveStatus(boolean isActive);

    @Query("SELECT * FROM users WHERE isEmailVerified = :isVerified")
    List<User> getUsersByEmailVerification(boolean isVerified);
}