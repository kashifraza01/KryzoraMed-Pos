package com.pos.premium.data.db;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.pos.premium.data.model.Purchase;

import java.util.List;

@Dao
public interface PurchaseDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(Purchase purchase);

    @Update
    void update(Purchase purchase);

    @Delete
    void delete(Purchase purchase);

    @Query("SELECT * FROM purchases ORDER BY createdAt DESC")
    List<Purchase> getAllPurchases();

    @Query("SELECT * FROM purchases WHERE id = :id LIMIT 1")
    Purchase getPurchaseById(int id);

    @Query("SELECT * FROM purchases WHERE supplierId = :supplierId ORDER BY createdAt DESC")
    List<Purchase> getPurchasesBySupplierId(int supplierId);

    @Query("SELECT * FROM purchases WHERE productId = :productId ORDER BY createdAt DESC")
    List<Purchase> getPurchasesByProductId(int productId);

    @Query("SELECT * FROM purchases WHERE createdAt >= :startTime AND createdAt <= :endTime ORDER BY createdAt DESC")
    List<Purchase> getPurchasesByDateRange(long startTime, long endTime);

    @Query("SELECT * FROM purchases ORDER BY createdAt DESC LIMIT :limit")
    List<Purchase> getRecentPurchases(int limit);

    

    @Query("SELECT SUM(totalCost) FROM purchases WHERE createdAt >= :since")
    Double getTotalPurchaseCostSince(long since);

    @Query("SELECT SUM(totalCost) FROM purchases WHERE supplierId = :supplierId")
    Double getTotalPurchaseCostBySupplierId(int supplierId);

    @Query("SELECT SUM(quantity) FROM purchases WHERE productId = :productId")
    Integer getTotalQuantityPurchasedForProduct(int productId);

    @Query("SELECT COUNT(*) FROM purchases WHERE paymentStatus = 'PENDING'")
    int getPendingPaymentCount();

    @Query("SELECT SUM(totalCost - amountPaid) FROM purchases WHERE paymentStatus != 'PAID'")
    Double getTotalOutstandingPurchaseAmount();

    @Query("SELECT SUM(totalCost) FROM purchases WHERE createdAt >= :startTime AND createdAt <= :endTime")
    Double getTotalPurchaseCostByDateRange(long startTime, long endTime);

    @Query("SELECT COUNT(*) FROM purchases")
    int getTotalPurchaseCount();
}
