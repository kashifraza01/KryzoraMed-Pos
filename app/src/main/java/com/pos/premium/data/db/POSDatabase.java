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

@Database(entities = {User.class, Product.class, Transaction.class, Supplier.class, Purchase.class}, version = 8, exportSchema = true)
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
                    seedAll(INSTANCE);
                }
            });
        }
    };

    public static void seedAll(POSDatabase db) {
        seedUsers(db.userDao());
        seedSuppliers(db.supplierDao());
        seedProducts(db.productDao());
        seedPurchases(db.purchaseDao());
        seedTransactions(db.transactionDao());
    }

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

    public static void seedUsers(UserDao userDao) {
        if (userDao.getUserCount() > 0) return;
        User admin = new User("admin", PasswordHasher.hashPassword("admin123"), "Dr. Tariq Mahmood", "ADMIN");
        admin.setPasswordHashed(true);
        User cashier = new User("cashier", PasswordHasher.hashPassword("cashier123"), "Ayesha Siddiqui", "CASHIER");
        cashier.setPasswordHashed(true);
        userDao.insert(admin);
        userDao.insert(cashier);
    }

    private static void seedSuppliers(SupplierDao supplierDao) {
        if (supplierDao.getActiveSupplierCount() > 0) return;
        Supplier s1 = new Supplier("Muller & Phipps (M&P)", "Kamran Siddiqui", "+92-21-35684210", "orders@mulphico.pk");
        s1.setCity("Karachi");
        s1.setLicenseNumber("DSL-KHI-1102");
        s1.setOutstandingBalance(14500.0);

        Supplier s2 = new Supplier("UDL Distribution (Pvt) Ltd", "Bilal Raza", "+92-21-34531900", "sales@udl.com.pk");
        s2.setCity("Karachi");
        s2.setLicenseNumber("DSL-KHI-2045");
        s2.setOutstandingBalance(8200.0);

        Supplier s3 = new Supplier("Getz Pharma Distributors", "Usman Ghani", "+92-300-8214490", "supply@getzpharma.com");
        s3.setCity("Karachi");
        s3.setLicenseNumber("DSL-KHI-3319");
        s3.setOutstandingBalance(0.0);

        supplierDao.insert(s1);
        supplierDao.insert(s2);
        supplierDao.insert(s3);
    }

    private static void seedProducts(ProductDao productDao) {
        if (productDao.getProductCount() > 0) return;
        long now = System.currentTimeMillis();
        long oneYear = now + (365L * 86400000L);
        long nearExp = now + (18L * 86400000L);

        Product p1 = new Product("Panadol 500mg (Box)", 680.0, 540.0, "Analgesics", 85, oneYear, 1);
        p1.setManufacturer("GSK Pakistan"); p1.setDosageForm("Tablet"); p1.setStrength("500mg"); p1.setBatchNumber("PND-402");

        Product p2 = new Product("Augmentin 625mg", 540.0, 430.0, "Antibiotics", 42, oneYear, 1);
        p2.setManufacturer("GSK Pakistan"); p2.setDosageForm("Tablet"); p2.setStrength("625mg"); p2.setBatchNumber("AUG-119"); p2.setRequiresPrescription(true);

        Product p3 = new Product("Risek 20mg Capsules", 390.0, 305.0, "Gastro", 60, oneYear, 3);
        p3.setManufacturer("Getz Pharma"); p3.setDosageForm("Capsule"); p3.setStrength("20mg"); p3.setBatchNumber("RSK-881");

        Product p4 = new Product("Brufen 400mg (Pack)", 210.0, 160.0, "Analgesics", 95, oneYear, 2);
        p4.setManufacturer("Abbott Pakistan"); p4.setDosageForm("Tablet"); p4.setStrength("400mg"); p4.setBatchNumber("BRF-215");

        Product p5 = new Product("Calpol 120mg Syrup", 145.0, 110.0, "Syrups", 38, oneYear, 1);
        p5.setManufacturer("GSK Pakistan"); p5.setDosageForm("Syrup"); p5.setStrength("60ml"); p5.setBatchNumber("CLP-610");

        Product p6 = new Product("Flagyl 400mg", 130.0, 98.0, "Antibiotics", 70, oneYear, 2);
        p6.setManufacturer("Sanofi Pakistan"); p6.setDosageForm("Tablet"); p6.setStrength("400mg"); p6.setBatchNumber("FLG-304");

        Product p7 = new Product("Disprin 300mg (Box)", 280.0, 215.0, "Analgesics", 7, nearExp, 2);
        p7.setManufacturer("Reckitt Pakistan"); p7.setDosageForm("Tablet"); p7.setStrength("300mg"); p7.setBatchNumber("DSP-092");

        Product p8 = new Product("Surbex Z Tablets", 620.0, 485.0, "Vitamins", 28, oneYear, 2);
        p8.setManufacturer("Abbott Pakistan"); p8.setDosageForm("Tablet"); p8.setStrength("30s"); p8.setBatchNumber("SBX-774");

        productDao.insertAll(Arrays.asList(p1, p2, p3, p4, p5, p6, p7, p8));
    }

    private static void seedPurchases(PurchaseDao purchaseDao) {
        if (purchaseDao.getTotalPurchaseCount() > 0) return;
        long oneYear = System.currentTimeMillis() + (365L * 86400000L);
        Purchase pur1 = new Purchase(1, "Muller & Phipps (M&P)", 1, "Panadol 500mg (Box)", 25, 540.0, 680.0, "PND-402", oneYear);
        pur1.setPurchaseId("PUR-2026-001");
        pur1.setPaymentStatus("PAID");
        pur1.setAmountPaid(13500.0);
        pur1.setReceivedBy("Dr. Tariq Mahmood");

        Purchase pur2 = new Purchase(3, "Getz Pharma Distributors", 3, "Risek 20mg Capsules", 30, 305.0, 390.0, "RSK-881", oneYear);
        pur2.setPurchaseId("PUR-2026-002");
        pur2.setPaymentStatus("PENDING");
        pur2.setAmountPaid(5000.0);
        pur2.setReceivedBy("Dr. Tariq Mahmood");

        purchaseDao.insert(pur1);
        purchaseDao.insert(pur2);
    }

    private static void seedTransactions(TransactionDao transactionDao) {
        if (transactionDao.getTotalCompletedTransactions() > 0) return;
        Transaction t1 = new Transaction();
        t1.setTransactionId("TXN-2026-1001");
        t1.setItemsSummary("Augmentin 625mg x2, Panadol 500mg x1");
        t1.setItemCount(3);
        t1.setSubtotal(1760.0);
        t1.setCostTotal(1400.0);
        t1.setProfitAmount(360.0);
        t1.setTotalAmount(1760.0);
        t1.setPaymentMethod("Cash");
        t1.setPatientName("Muhammad Zubair");
        t1.setCashierName("Dr. Tariq Mahmood");
        t1.setCashierId(1);

        Transaction t2 = new Transaction();
        t2.setTransactionId("TXN-2026-1002");
        t2.setItemsSummary("Risek 20mg x2, Surbex Z x1, Calpol Syrup x1");
        t2.setItemCount(4);
        t2.setSubtotal(1545.0);
        t2.setCostTotal(1205.0);
        t2.setProfitAmount(340.0);
        t2.setTotalAmount(1545.0);
        t2.setPaymentMethod("Easypaisa");
        t2.setPatientName("Saima Bibi");
        t2.setCashierName("Ayesha Siddiqui");
        t2.setCashierId(2);

        transactionDao.insert(t1);
        transactionDao.insert(t2);
    }
}