package com.pos.premium.data.db;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Transaction;

import com.pos.premium.data.model.Purchase;

@Dao
public abstract class BillingDao {

    

    
    @Transaction
    public long processAtomicSale(com.pos.premium.data.model.Transaction transaction,
                                  int[] productIds, int[] quantities) {
        
        for (int i = 0; i < productIds.length; i++) {
            int currentStock = getProductStock(productIds[i]);
            if (currentStock < quantities[i]) {
                String productName = getProductName(productIds[i]);
                throw new IllegalStateException(
                        "Insufficient stock for " + productName +
                        ": available=" + currentStock + ", requested=" + quantities[i]);
            }

            
            long expiryDate = getProductExpiryDate(productIds[i]);
            if (expiryDate > 0 && System.currentTimeMillis() > expiryDate) {
                String productName = getProductName(productIds[i]);
                throw new IllegalStateException(
                        "Cannot sell expired medicine: " + productName);
            }
        }

        
        long txnId = insertTransaction(transaction);

        
        for (int i = 0; i < productIds.length; i++) {
            decrementProductStock(productIds[i], quantities[i]);
        }

        return txnId;
    }

    

    
    @Transaction
    public long processAtomicPurchase(Purchase purchase) {
        
        long purchaseId = insertPurchase(purchase);

        
        incrementProductStock(purchase.getProductId(), purchase.getQuantity());

        
        if (purchase.getUnitCost() > 0) {
            updateProductPurchasePrice(purchase.getProductId(), purchase.getUnitCost());
        }
        if (purchase.getSellingPrice() > 0) {
            updateProductSellingPrice(purchase.getProductId(), purchase.getSellingPrice());
        }
        if (purchase.getBatchNumber() != null && !purchase.getBatchNumber().isEmpty()) {
            updateProductBatch(purchase.getProductId(), purchase.getBatchNumber());
        }
        if (purchase.getExpiryDate() > 0) {
            updateProductExpiry(purchase.getProductId(), purchase.getExpiryDate());
        }

        
        if (!purchase.isFullyPaid()) {
            addToSupplierBalance(purchase.getSupplierId(), purchase.getOutstandingAmount());
        }

        return purchaseId;
    }

    

    @Query("SELECT stock FROM products WHERE id = :productId")
    protected abstract int getProductStock(int productId);

    @Query("SELECT name FROM products WHERE id = :productId")
    protected abstract String getProductName(int productId);

    @Query("SELECT expiryDate FROM products WHERE id = :productId")
    protected abstract long getProductExpiryDate(int productId);

    @Insert(onConflict = OnConflictStrategy.ABORT)
    protected abstract long insertTransaction(com.pos.premium.data.model.Transaction transaction);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    protected abstract long insertPurchase(Purchase purchase);

    @Query("UPDATE products SET stock = stock - :quantity WHERE id = :productId AND stock >= :quantity")
    protected abstract void decrementProductStock(int productId, int quantity);

    @Query("UPDATE products SET stock = stock + :quantity WHERE id = :productId")
    protected abstract void incrementProductStock(int productId, int quantity);

    @Query("UPDATE products SET purchasePrice = :price, updatedAt = :now WHERE id = :productId")
    protected abstract void updateProductPurchasePriceInternal(int productId, double price, long now);

    @Query("UPDATE products SET price = :price, updatedAt = :now WHERE id = :productId")
    protected abstract void updateProductSellingPriceInternal(int productId, double price, long now);

    @Query("UPDATE products SET batchNumber = :batch, updatedAt = :now WHERE id = :productId")
    protected abstract void updateProductBatchInternal(int productId, String batch, long now);

    @Query("UPDATE products SET expiryDate = :expiryDate, updatedAt = :now WHERE id = :productId")
    protected abstract void updateProductExpiryInternal(int productId, long expiryDate, long now);

    @Query("UPDATE suppliers SET outstandingBalance = outstandingBalance + :amount, updatedAt = :now WHERE id = :supplierId")
    protected abstract void addToSupplierBalanceInternal(int supplierId, double amount, long now);

    
    protected void updateProductPurchasePrice(int productId, double price) {
        updateProductPurchasePriceInternal(productId, price, System.currentTimeMillis());
    }

    protected void updateProductSellingPrice(int productId, double price) {
        updateProductSellingPriceInternal(productId, price, System.currentTimeMillis());
    }

    protected void updateProductBatch(int productId, String batch) {
        updateProductBatchInternal(productId, batch, System.currentTimeMillis());
    }

    protected void updateProductExpiry(int productId, long expiryDate) {
        updateProductExpiryInternal(productId, expiryDate, System.currentTimeMillis());
    }

    protected void addToSupplierBalance(int supplierId, double amount) {
        addToSupplierBalanceInternal(supplierId, amount, System.currentTimeMillis());
    }
}
