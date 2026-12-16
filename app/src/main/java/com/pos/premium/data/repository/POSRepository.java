package com.pos.premium.data.repository;

import android.app.Application;
import android.content.Context;
import com.pos.premium.data.db.*;
import com.pos.premium.data.model.*;
import com.pos.premium.utils.PasswordHasher;
import java.util.Calendar;
import java.util.List;

public class POSRepository {
    private final POSDatabase db;
    private final UserDao userDao;
    private final ProductDao productDao;
    private final TransactionDao transactionDao;
    private final SupplierDao supplierDao;
    private final PurchaseDao purchaseDao;
    private final BillingDao billingDao;

    public POSRepository(Application application) { this(application.getApplicationContext()); }

    public POSRepository(Context context) {
        this.db = POSDatabase.getDatabase(context);
        this.userDao = db.userDao();
        this.productDao = db.productDao();
        this.transactionDao = db.transactionDao();
        this.supplierDao = db.supplierDao();
        this.purchaseDao = db.purchaseDao();
        this.billingDao = db.billingDao();
    }

    public void ensureDefaultUsers() {
        POSDatabase.seedAll(db);
    }

    public void migratePasswordsToHash() {
        List<User> users = userDao.getAllActiveUsers();
        if (users == null) return;
        for (User u : users) {
            String pw = u.getPassword();
            if (pw != null && !u.isPasswordHashed() && pw.length() != 64) {
                u.setPassword(PasswordHasher.hashPassword(pw));
                u.setPasswordHashed(true);
                userDao.update(u);
            }
        }
    }

    public User authenticate(String username, String password) {
        ensureDefaultUsers();
        if (username == null || password == null) return null;
        String cleanUser = username.trim();
        String cleanPass = password.trim();
        User u = userDao.authenticate(cleanUser, PasswordHasher.hashPassword(cleanPass));
        if (u == null) {
            u = userDao.authenticate(cleanUser, cleanPass);
        }
        return u;
    }

    public User getUserById(int id) { return userDao.getUserById(id); }
    public List<User> getAllActiveUsers() { return userDao.getAllActiveUsers(); }
    public void insertUser(User user) { POSDatabase.databaseWriteExecutor.execute(() -> userDao.insert(user)); }

    public List<Product> getAllAvailableProducts() { return productDao.getAllAvailableProducts(); }
    public List<Product> getAllProducts() { return productDao.getAllProducts(); }
    public List<Product> getProductsByCategory(String category) { return productDao.getProductsByCategory(category); }
    public List<Product> searchProducts(String query) { return productDao.searchProducts(query); }
    public List<String> getAllCategories() { return productDao.getAllCategories(); }
    public Product getProductById(int id) { return productDao.getProductById(id); }
    public void insertProduct(Product product) { POSDatabase.databaseWriteExecutor.execute(() -> productDao.insert(product)); }
    public void updateProduct(Product product) { POSDatabase.databaseWriteExecutor.execute(() -> productDao.update(product)); }
    public void deleteProduct(Product product) { POSDatabase.databaseWriteExecutor.execute(() -> productDao.delete(product)); }
    public void decrementStock(int productId, int quantity) { POSDatabase.databaseWriteExecutor.execute(() -> productDao.decrementStock(productId, quantity)); }

    public List<Product> getExpiredProducts() { return productDao.getExpiredProducts(System.currentTimeMillis()); }
    public List<Product> getNearExpiryProducts() { long now = System.currentTimeMillis(); return productDao.getNearExpiryProducts(now, now + 2592000000L); }
    public List<Product> getSellableProducts() { return productDao.getSellableProducts(System.currentTimeMillis()); }
    public List<Product> getSellableProductsByCategory(String category) { return productDao.getSellableProductsByCategory(category, System.currentTimeMillis()); }
    public List<Product> searchSellableProducts(String query) { return productDao.searchSellableProducts(query, System.currentTimeMillis()); }
    public int getExpiredProductCount() { return productDao.getExpiredProductCount(System.currentTimeMillis()); }
    public int getNearExpiryProductCount() { long now = System.currentTimeMillis(); return productDao.getNearExpiryProductCount(now, now + 2592000000L); }
    public List<Product> getLowStockProducts() { return productDao.getLowStockProducts(); }
    public List<Product> getOutOfStockProducts() { return productDao.getOutOfStockProducts(); }
    public int getLowStockProductCount() { return productDao.getLowStockProductCount(); }
    public int getOutOfStockProductCount() { return productDao.getOutOfStockProductCount(); }

    public List<Supplier> getAllActiveSuppliers() { return supplierDao.getAllActiveSuppliers(); }
    public List<Supplier> getAllSuppliers() { return supplierDao.getAllSuppliers(); }
    public Supplier getSupplierById(int id) { return supplierDao.getSupplierById(id); }
    public List<Supplier> searchSuppliers(String query) { return supplierDao.searchSuppliers(query); }
    public void insertSupplier(Supplier supplier) { POSDatabase.databaseWriteExecutor.execute(() -> supplierDao.insert(supplier)); }
    public void updateSupplier(Supplier supplier) { POSDatabase.databaseWriteExecutor.execute(() -> supplierDao.update(supplier)); }
    public void deleteSupplier(Supplier supplier) { POSDatabase.databaseWriteExecutor.execute(() -> supplierDao.delete(supplier)); }
    public int getActiveSupplierCount() { return supplierDao.getActiveSupplierCount(); }
    public Double getTotalOutstandingBalance() { return supplierDao.getTotalOutstandingBalance(); }
    public List<Product> getProductsBySupplierId(int supplierId) { return productDao.getProductsBySupplierId(supplierId); }

    public List<Transaction> getAllTransactions() { return transactionDao.getAllTransactions(); }
    public List<Transaction> getAllTransactionsSync() { return transactionDao.getAllTransactions(); }
    public List<Transaction> getRecentTransactions(int limit) { return transactionDao.getRecentTransactions(limit); }
    public List<Transaction> getTodayTransactions() { return transactionDao.getTodayTransactions(getStartOfDay()); }
    public Double getTodayTotalSales() { return transactionDao.getTodayTotalSales(getStartOfDay()); }
    public int getTodayOrderCount() { return transactionDao.getTodayOrderCount(getStartOfDay()); }
    public Double getTodayAverageOrder() { return transactionDao.getTodayAverageOrder(getStartOfDay()); }
    public void insertTransaction(Transaction transaction) { POSDatabase.databaseWriteExecutor.execute(() -> transactionDao.insert(transaction)); }
    public void updateTransaction(Transaction transaction) { POSDatabase.databaseWriteExecutor.execute(() -> transactionDao.update(transaction)); }

    public long processAtomicSale(Transaction transaction, int[] productIds, int[] quantities) { return billingDao.processAtomicSale(transaction, productIds, quantities); }
    public long processAtomicPurchase(Purchase purchase) { return billingDao.processAtomicPurchase(purchase); }
    public void updatePurchase(Purchase purchase) { POSDatabase.databaseWriteExecutor.execute(() -> purchaseDao.update(purchase)); }
    public void paySupplierDue(Supplier supplier, double amount) {
        POSDatabase.databaseWriteExecutor.execute(() -> {
            double next = Math.max(0.0, supplier.getOutstandingBalance() - amount);
            supplier.setOutstandingBalance(next);
            supplier.setUpdatedAt(System.currentTimeMillis());
            supplierDao.update(supplier);
        });
    }

    public List<Purchase> getAllPurchases() { return purchaseDao.getAllPurchases(); }
    public List<Purchase> getRecentPurchases(int limit) { return purchaseDao.getRecentPurchases(limit); }
    public List<Purchase> getPurchasesBySupplierId(int supplierId) { return purchaseDao.getPurchasesBySupplierId(supplierId); }
    public List<Purchase> getPurchasesByProductId(int productId) { return purchaseDao.getPurchasesByProductId(productId); }
    public Double getTotalPurchaseCostSince(long since) { return purchaseDao.getTotalPurchaseCostSince(since); }
    public Double getTodayTotalPurchaseCost() { return purchaseDao.getTotalPurchaseCostSince(getStartOfDay()); }
    public int getPendingPaymentCount() { return purchaseDao.getPendingPaymentCount(); }
    public Double getTotalOutstandingPurchaseAmount() { return purchaseDao.getTotalOutstandingPurchaseAmount(); }
    public Product revalidateProduct(int productId) { return productDao.getProductById(productId); }

    public List<Transaction> getTransactionsByDateRange(long start, long end) { return transactionDao.getTransactionsByDateRange(start, end); }
    public Double getTodayTotalProfit() { return transactionDao.getTodayTotalProfit(getStartOfDay()); }
    public Double getTodayCostOfGoods() { return transactionDao.getTodayCostOfGoods(getStartOfDay()); }
    public Double getOverallTotalProfit() { return transactionDao.getOverallTotalProfit(); }
    public Double getOverallTotalRevenue() { return transactionDao.getOverallTotalRevenue(); }
    public Double getAverageProfitMargin() { return transactionDao.getAverageProfitMargin(); }
    public Double getTotalProfitByDateRange(long start, long end) { return transactionDao.getTotalProfitByDateRange(start, end); }
    public Double getTotalPotentialProfit() { return productDao.getTotalPotentialProfit(); }
    public Double getDaySales(long start, long end) { return transactionDao.getDaySales(start, end); }
    public Double getDayProfit(long start, long end) { return transactionDao.getDayProfit(start, end); }
    public int getDayOrderCount(long start, long end) { return transactionDao.getDayOrderCount(start, end); }
    public Double getWeeklyRevenue() { return transactionDao.getWeeklyRevenue(getStartOfWeek()); }
    public Double getWeeklyProfit() { return transactionDao.getWeeklyProfit(getStartOfWeek()); }
    public Double getMonthlyRevenue() { return transactionDao.getMonthlyRevenue(getStartOfMonth()); }
    public Double getMonthlyProfit() { return transactionDao.getMonthlyProfit(getStartOfMonth()); }
    public int getMonthlyOrderCount() { return transactionDao.getMonthlyOrderCount(getStartOfMonth()); }
    public Double getTotalDiscountByDateRange(long start, long end) { return transactionDao.getTotalDiscountByDateRange(start, end); }
    public int getTransactionCountByPaymentMethod(String method) { return transactionDao.getTransactionCountByPaymentMethod(method, 0L); }
    public Double getRevenueByPaymentMethod(String method) { return transactionDao.getRevenueByPaymentMethod(method, 0L); }
    public List<Transaction> getTransactionsForRange(long start, long end) { return transactionDao.getTransactionsByDateRange(start, end); }

    private long getStartOfDay() { Calendar c = Calendar.getInstance(); c.set(Calendar.HOUR_OF_DAY, 0); c.set(Calendar.MINUTE, 0); c.set(Calendar.SECOND, 0); c.set(Calendar.MILLISECOND, 0); return c.getTimeInMillis(); }
    public long getStartOfWeek() { Calendar c = Calendar.getInstance(); c.set(Calendar.DAY_OF_WEEK, c.getFirstDayOfWeek()); c.set(Calendar.HOUR_OF_DAY, 0); c.set(Calendar.MINUTE, 0); c.set(Calendar.SECOND, 0); c.set(Calendar.MILLISECOND, 0); return c.getTimeInMillis(); }
    public long getStartOfMonth() { Calendar c = Calendar.getInstance(); c.set(Calendar.DAY_OF_MONTH, 1); c.set(Calendar.HOUR_OF_DAY, 0); c.set(Calendar.MINUTE, 0); c.set(Calendar.SECOND, 0); c.set(Calendar.MILLISECOND, 0); return c.getTimeInMillis(); }
    public long getStartOfDaysAgo(int d) { Calendar c = Calendar.getInstance(); c.add(Calendar.DAY_OF_YEAR, -d); c.set(Calendar.HOUR_OF_DAY, 0); c.set(Calendar.MINUTE, 0); c.set(Calendar.SECOND, 0); c.set(Calendar.MILLISECOND, 0); return c.getTimeInMillis(); }
    public long getEndOfDaysAgo(int d) { Calendar c = Calendar.getInstance(); c.add(Calendar.DAY_OF_YEAR, -d); c.set(Calendar.HOUR_OF_DAY, 23); c.set(Calendar.MINUTE, 59); c.set(Calendar.SECOND, 59); c.set(Calendar.MILLISECOND, 999); return c.getTimeInMillis(); }
}