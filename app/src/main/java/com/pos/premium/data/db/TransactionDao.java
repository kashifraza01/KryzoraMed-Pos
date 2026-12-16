package com.pos.premium.data.db;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.pos.premium.data.model.Transaction;

import java.util.List;

@Dao
public interface TransactionDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    long insert(Transaction transaction);

    @Update
    void update(Transaction transaction);

    @Delete
    void delete(Transaction transaction);

    @Query("SELECT * FROM transactions ORDER BY createdAt DESC")
    List<Transaction> getAllTransactions();

    @Query("SELECT * FROM transactions WHERE id = :id LIMIT 1")
    Transaction getTransactionById(int id);

    @Query("SELECT * FROM transactions WHERE createdAt >= :startTime AND createdAt <= :endTime ORDER BY createdAt DESC")
    List<Transaction> getTransactionsByDateRange(long startTime, long endTime);

    @Query("SELECT * FROM transactions WHERE createdAt >= :startOfDay ORDER BY createdAt DESC")
    List<Transaction> getTodayTransactions(long startOfDay);

    @Query("SELECT SUM(totalAmount) FROM transactions WHERE createdAt >= :startOfDay AND status = 'COMPLETED'")
    Double getTodayTotalSales(long startOfDay);

    @Query("SELECT COUNT(*) FROM transactions WHERE createdAt >= :startOfDay AND status = 'COMPLETED'")
    int getTodayOrderCount(long startOfDay);

    @Query("SELECT AVG(totalAmount) FROM transactions WHERE createdAt >= :startOfDay AND status = 'COMPLETED'")
    Double getTodayAverageOrder(long startOfDay);

    @Query("SELECT SUM(totalAmount) FROM transactions WHERE createdAt >= :startTime AND createdAt <= :endTime AND status = 'COMPLETED'")
    Double getTotalSalesByDateRange(long startTime, long endTime);

    @Query("SELECT COUNT(*) FROM transactions WHERE status = 'COMPLETED'")
    int getTotalCompletedTransactions();

    @Query("SELECT * FROM transactions ORDER BY createdAt DESC LIMIT :limit")
    List<Transaction> getRecentTransactions(int limit);

    

    
    @Query("SELECT SUM(profitAmount) FROM transactions WHERE createdAt >= :startOfDay AND status = 'COMPLETED'")
    Double getTodayTotalProfit(long startOfDay);

    
    @Query("SELECT SUM(costTotal) FROM transactions WHERE createdAt >= :startOfDay AND status = 'COMPLETED'")
    Double getTodayCostOfGoods(long startOfDay);

    
    @Query("SELECT SUM(profitAmount) FROM transactions WHERE createdAt >= :startTime AND createdAt <= :endTime AND status = 'COMPLETED'")
    Double getTotalProfitByDateRange(long startTime, long endTime);

    
    @Query("SELECT SUM(profitAmount) FROM transactions WHERE status = 'COMPLETED'")
    Double getOverallTotalProfit();

    
    @Query("SELECT SUM(totalAmount) FROM transactions WHERE status = 'COMPLETED'")
    Double getOverallTotalRevenue();

    
    @Query("SELECT AVG(CASE WHEN subtotal > 0 THEN (profitAmount / subtotal) * 100 ELSE 0 END) FROM transactions WHERE status = 'COMPLETED'")
    Double getAverageProfitMargin();

    

    
    @Query("SELECT SUM(totalAmount) FROM transactions WHERE createdAt >= :startOfDay AND createdAt < :endOfDay AND status = 'COMPLETED'")
    Double getDaySales(long startOfDay, long endOfDay);

    
    @Query("SELECT SUM(profitAmount) FROM transactions WHERE createdAt >= :startOfDay AND createdAt < :endOfDay AND status = 'COMPLETED'")
    Double getDayProfit(long startOfDay, long endOfDay);

    
    @Query("SELECT COUNT(*) FROM transactions WHERE createdAt >= :startOfDay AND createdAt < :endOfDay AND status = 'COMPLETED'")
    int getDayOrderCount(long startOfDay, long endOfDay);

    
    @Query("SELECT SUM(totalAmount) FROM transactions WHERE createdAt >= :weekStart AND status = 'COMPLETED'")
    Double getWeeklyRevenue(long weekStart);

    
    @Query("SELECT SUM(profitAmount) FROM transactions WHERE createdAt >= :weekStart AND status = 'COMPLETED'")
    Double getWeeklyProfit(long weekStart);

    
    @Query("SELECT SUM(totalAmount) FROM transactions WHERE createdAt >= :monthStart AND status = 'COMPLETED'")
    Double getMonthlyRevenue(long monthStart);

    
    @Query("SELECT SUM(profitAmount) FROM transactions WHERE createdAt >= :monthStart AND status = 'COMPLETED'")
    Double getMonthlyProfit(long monthStart);

    
    @Query("SELECT COUNT(*) FROM transactions WHERE createdAt >= :monthStart AND status = 'COMPLETED'")
    int getMonthlyOrderCount(long monthStart);

    
    @Query("SELECT SUM(discountAmount) FROM transactions WHERE createdAt >= :startTime AND createdAt <= :endTime AND status = 'COMPLETED'")
    Double getTotalDiscountByDateRange(long startTime, long endTime);

    
    @Query("SELECT COUNT(*) FROM transactions WHERE paymentMethod = :method AND createdAt >= :since AND status = 'COMPLETED'")
    int getTransactionCountByPaymentMethod(String method, long since);

    
    @Query("SELECT SUM(totalAmount) FROM transactions WHERE paymentMethod = :method AND createdAt >= :since AND status = 'COMPLETED'")
    Double getRevenueByPaymentMethod(String method, long since);
}
