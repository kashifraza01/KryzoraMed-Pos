package com.pos.premium;

import android.app.Application;

import com.pos.premium.data.db.POSDatabase;
import com.pos.premium.data.model.Product;
import com.pos.premium.data.repository.POSRepository;
import com.pos.premium.utils.CrashLogger;
import com.pos.premium.utils.POSNotificationManager;

import java.util.List;

public class POSApplication extends Application {

    private POSNotificationManager notificationManager;

    @Override
    public void onCreate() {
        super.onCreate();

        
        CrashLogger.init(this);

        
        createKryzoraMedPosFolder();

        
        notificationManager = new POSNotificationManager(this);

        
        POSDatabase.databaseWriteExecutor.execute(() -> {
            POSDatabase.getDatabase(this);
            POSRepository repository = new POSRepository(this);
            
            repository.ensureDefaultUsers();
            
            repository.migratePasswordsToHash();
            
            checkForInventoryAlerts(repository);
        });
    }

    private void checkForInventoryAlerts(POSRepository repository) {
        try {
            
            int lowStockCount = repository.getLowStockProductCount();
            if (lowStockCount > 0) {
                List<Product> lowStockProducts = repository.getLowStockProducts();
                for (Product product : lowStockProducts) {
                    if (product.getStock() <= product.getLowStockThreshold()) {
                        notificationManager.showLowStockNotification(
                                product.getName(), product.getStock());
                    }
                }
            }

            
            int expiredCount = repository.getExpiredProductCount();
            if (expiredCount > 0) {
                List<Product> expiredProducts = repository.getExpiredProducts();
                for (Product product : expiredProducts) {
                    notificationManager.showExpiryNotification(product.getName(), -1);
                }
            }

            
            int nearExpiryCount = repository.getNearExpiryProductCount();
            if (nearExpiryCount > 0) {
                List<Product> nearExpiryProducts = repository.getNearExpiryProducts();
                for (Product product : nearExpiryProducts) {
                    long daysUntilExpiry = calculateDaysUntilExpiry(product.getExpiryDate());
                    if (daysUntilExpiry >= 0 && daysUntilExpiry <= 30) {
                        notificationManager.showExpiryNotification(
                                product.getName(), (int) daysUntilExpiry);
                    }
                }
            }
        } catch (Exception e) {
            android.util.Log.e("POSApplication", "Error checking inventory alerts", e);
        }
    }

    private long calculateDaysUntilExpiry(long expiryDateMillis) {
        long currentTime = System.currentTimeMillis();
        long diffMillis = expiryDateMillis - currentTime;
        return diffMillis / (1000 * 60 * 60 * 24);
    }

    private void createKryzoraMedPosFolder() {
        try {
            java.io.File documentsDir = new java.io.File(
                    android.os.Environment.getExternalStoragePublicDirectory(
                            android.os.Environment.DIRECTORY_DOCUMENTS),
                    "KryzoraMedPos");
            if (!documentsDir.exists()) {
                boolean created = documentsDir.mkdirs();
                if (created) {
                    android.util.Log.i("POSApplication", "KryzoraMedPos folder created: " + documentsDir.getAbsolutePath());
                }
            }
        } catch (Exception e) {
            android.util.Log.e("POSApplication", "Failed to create KryzoraMedPos folder", e);
        }
    }
}
