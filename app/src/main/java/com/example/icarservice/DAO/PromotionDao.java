package com.example.icarservice.DAO;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;
import androidx.room.Delete;

import com.example.icarservice.Database.Promotion;
import java.util.List;

@Dao
public interface PromotionDao {
    @Insert
    void insert(Promotion promotion);

    @Insert
    void insertAll(List<Promotion> promotions);

    @Insert
    void insertAll(Promotion... promotions);

    @Update
    void update(Promotion promotion);

    @Delete
    void delete(Promotion promotion);

    // Добавляем метод deleteById
    @Query("DELETE FROM promotions WHERE id = :id")
    void deleteById(int id);

    @Query("DELETE FROM promotions WHERE promotionId = :promotionId")
    void deleteByPromotionId(int promotionId);

    @Query("SELECT * FROM promotions")
    List<Promotion> getAll();

    @Query("SELECT * FROM promotions WHERE isActive = 1")
    List<Promotion> getActivePromotions();

    @Query("SELECT * FROM promotions WHERE id = :id")
    Promotion getById(int id);

    @Query("SELECT * FROM promotions WHERE promotionId = :promotionId")
    Promotion getByPromotionId(int promotionId);

    @Query("DELETE FROM promotions")
    void deleteAll();

    @Query("SELECT COUNT(*) FROM promotions")
    int getCount();
}