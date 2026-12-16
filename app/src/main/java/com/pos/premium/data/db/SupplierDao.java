package com.pos.premium.data.db;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.pos.premium.data.model.Supplier;

import java.util.List;

@Dao
public interface SupplierDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(Supplier supplier);

    @Update
    void update(Supplier supplier);

    @Delete
    void delete(Supplier supplier);

    @Query("SELECT * FROM suppliers WHERE isActive = 1 ORDER BY name ASC")
    List<Supplier> getAllActiveSuppliers();

    @Query("SELECT * FROM suppliers ORDER BY name ASC")
    List<Supplier> getAllSuppliers();

    @Query("SELECT * FROM suppliers WHERE id = :id LIMIT 1")
    Supplier getSupplierById(int id);

    @Query("SELECT * FROM suppliers WHERE name LIKE '%' || :query || '%' AND isActive = 1")
    List<Supplier> searchSuppliers(String query);

    @Query("SELECT COUNT(*) FROM suppliers WHERE isActive = 1")
    int getActiveSupplierCount();

    @Query("SELECT SUM(outstandingBalance) FROM suppliers WHERE isActive = 1")
    Double getTotalOutstandingBalance();
}
