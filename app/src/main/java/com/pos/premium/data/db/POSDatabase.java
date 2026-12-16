package com.pos.premium.data.db;

import android.content.Context;
import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.sqlite.db.SupportSQLiteDatabase;
import com.pos.premium.data.model.*;
import com.pos.premium.utils.PasswordHasher;
import java.util.Arrays;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Database(entities = {User.class, Product.class, Transaction.class, Supplier.class, Purchase.class}, version = 7, exportSchema = true)
public abstract class POSDatabase extends RoomDatabase {
    private static volatile POSDatabase INSTANCE;
    public static final ExecutorService databaseWriteExecutor = Executors.newFixedThreadPool(4);

    public abstract UserDao userDao();
    public abstract ProductDao productDao();
    public abstract TransactionDao transactionDao();
    public abstract SupplierDao supplierDao();
    public abstract PurchaseDao purchaseDao();
    public abstract BillingDao billingDao();

    private static final RoomDatabase.Callback seedCallback = new RoomDatabase.Callback() {
        @Override
        public void onCreate(@NonNull SupportSQLiteDatabase db) {
            super.onCreate(db);
            databaseWriteExecutor.execute(() -> {
                if (INSTANCE != null) {
                    seedUsers(INSTANCE.userDao());
                    seedSuppliers(INSTANCE.supplierDao());
                    seedProducts(INSTANCE.productDao());
                }
            });
        }
    };

    public static POSDatabase getDatabase(final Context context) {
        if (INSTANCE == null) {
            synchronized (POSDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(context.getApplicationContext(), POSDatabase.class, "premium_pos_db")
                            .fallbackToDestructiveMigration()
                            .addCallback(seedCallback)
                            .build();
                }
            }
        }
        return INSTANCE;
    }

    public static void resetInstance() {
        synchronized (POSDatabase.class) {
            if (INSTANCE != null) {
                if (INSTANCE.isOpen()) INSTANCE.close();
                INSTANCE = null;
            }
        }
    }

    private static void seedUsers(UserDao userDao) {
        if (userDao.getUserCount() > 0) return;
        userDao.insert(new User("admin", PasswordHasher.hashPassword("admin123"), "Dr. Tariq Mahmood", "ADMIN"));
        userDao.insert(new User("cashier", PasswordHasher.hashPassword("cashier123"), "Ayesha Siddiqui", "CASHIER"));
    }

    private static void seedSuppliers(SupplierDao supplierDao) {
        if (supplierDao.getActiveSupplierCount() > 0) return;
        Supplier s = new Supplier();
        s.setName("Getz Pharma Distributors");
        s.setContactPerson("Kamran Ahmed");
        s.setPhone("+92-300-8214490");
        s.setActive(true);
        supplierDao.insert(s);
    }

    private static void seedProducts(ProductDao productDao) {
        if (productDao.getProductCount() > 0) return;
        long exp = System.currentTimeMillis() + (365L * 86400000L);
        productDao.insertAll(Arrays.asList(
            new Product("Paracetamol 500mg", 120.0, 85.0, "Tablets", 140, exp, 1),
            new Product("Amoxicillin 250mg", 340.0, 245.0, "Capsules", 65, exp, 1),
            new Product("Omeprazole 20mg", 280.0, 195.0, "Capsules", 90, exp, 1),
            new Product("Cetirizine 10mg", 150.0, 95.0, "Tablets", 110, exp, 1),
            new Product("Cough Relief Syrup 120ml", 260.0, 180.0, "Syrups", 45, exp, 1),
            new Product("Surgical Face Masks (Box)", 450.0, 310.0, "Surgical", 30, exp, 1)
        ));
    }
}