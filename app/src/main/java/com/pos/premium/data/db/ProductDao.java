package com.pos.premium.data.db;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.pos.premium.data.model.Product;

import java.util.List;

@Dao
public interface ProductDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(Product product);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<Product> products);

    @Update
    void update(Product product);

    @Delete
    void delete(Product product);

    @Query("SELECT * FROM products WHERE isAvailable = 1 ORDER BY name ASC")
    List<Product> getAllAvailableProducts();

    @Query("SELECT * FROM products ORDER BY name ASC")
    List<Product> getAllProducts();

    @Query("SELECT * FROM products WHERE id = :id LIMIT 1")
    Product getProductById(int id);

    @Query("SELECT * FROM products WHERE category = :category AND isAvailable = 1 ORDER BY name ASC")
    List<Product> getProductsByCategory(String category);

    @Query("SELECT * FROM products WHERE name LIKE '%' || :query || '%' AND isAvailable = 1 ORDER BY name ASC")
    List<Product> searchProducts(String query);

    @Query("SELECT DISTINCT category FROM products WHERE isAvailable = 1 ORDER BY category ASC")
    List<String> getAllCategories();

    @Query("SELECT COUNT(*) FROM products")
    int getProductCount();

    @Query("SELECT COUNT(*) FROM products WHERE category = :category")
    int getProductCountByCategory(String category);

    @Query("UPDATE products SET stock = stock - :quantity WHERE id = :productId AND stock >= :quantity")
    void decrementStock(int productId, int quantity);

    

    
    @Query("SELECT * FROM products WHERE expiryDate > 0 AND expiryDate < :currentTime AND isAvailable = 1 ORDER BY expiryDate ASC")
    List<Product> getExpiredProducts(long currentTime);

    
    @Query("SELECT * FROM products WHERE expiryDate > :currentTime AND expiryDate <= :thresholdTime AND isAvailable = 1 ORDER BY expiryDate ASC")
    List<Product> getNearExpiryProducts(long currentTime, long thresholdTime);

    
    @Query("SELECT * FROM products WHERE isAvailable = 1 AND stock > 0 AND (expiryDate = 0 OR expiryDate > :currentTime) ORDER BY name ASC")
    List<Product> getSellableProducts(long currentTime);

    
    @Query("SELECT * FROM products WHERE category = :category AND isAvailable = 1 AND stock > 0 AND (expiryDate = 0 OR expiryDate > :currentTime) ORDER BY name ASC")
    List<Product> getSellableProductsByCategory(String category, long currentTime);

    
    @Query("SELECT * FROM products WHERE name LIKE '%' || :query || '%' AND isAvailable = 1 AND stock > 0 AND (expiryDate = 0 OR expiryDate > :currentTime) ORDER BY name ASC")
    List<Product> searchSellableProducts(String query, long currentTime);

    
    @Query("SELECT COUNT(*) FROM products WHERE expiryDate > 0 AND expiryDate < :currentTime AND isAvailable = 1")
    int getExpiredProductCount(long currentTime);

    
    @Query("SELECT COUNT(*) FROM products WHERE expiryDate > :currentTime AND expiryDate <= :thresholdTime AND isAvailable = 1")
    int getNearExpiryProductCount(long currentTime, long thresholdTime);

    

    
    @Query("SELECT * FROM products WHERE stock <= lowStockThreshold AND stock > 0 AND isAvailable = 1 ORDER BY stock ASC")
    List<Product> getLowStockProducts();

    
    @Query("SELECT * FROM products WHERE stock <= 0 AND isAvailable = 1 ORDER BY name ASC")
    List<Product> getOutOfStockProducts();

    
    @Query("SELECT COUNT(*) FROM products WHERE stock <= lowStockThreshold AND stock > 0 AND isAvailable = 1")
    int getLowStockProductCount();

    
    @Query("SELECT COUNT(*) FROM products WHERE stock <= 0 AND isAvailable = 1")
    int getOutOfStockProductCount();

    

    
    @Query("SELECT * FROM products WHERE supplierId = :supplierId AND isAvailable = 1 ORDER BY name ASC")
    List<Product> getProductsBySupplierId(int supplierId);

    
    @Query("SELECT COUNT(*) FROM products WHERE supplierId = :supplierId AND isAvailable = 1")
    int getProductCountBySupplierId(int supplierId);

    

    
    @Query("SELECT SUM((price - purchasePrice) * stock) FROM products WHERE isAvailable = 1 AND stock > 0")
    Double getTotalPotentialProfit();
}
