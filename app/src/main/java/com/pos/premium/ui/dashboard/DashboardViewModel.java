package com.pos.premium.ui.dashboard;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.pos.premium.R;
import com.pos.premium.data.db.POSDatabase;
import com.pos.premium.data.model.DashboardStat;
import com.pos.premium.data.model.Transaction;
import com.pos.premium.data.repository.POSRepository;
import com.pos.premium.utils.FormatUtils;

import java.util.ArrayList;
import java.util.List;

public class DashboardViewModel extends AndroidViewModel {

    private final POSRepository repository;
    private final MutableLiveData<List<DashboardStat>> stats = new MutableLiveData<>();
    private final MutableLiveData<List<DashboardStat>> alertStats = new MutableLiveData<>();
    private final MutableLiveData<List<Transaction>> recentTransactions = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<String> greeting = new MutableLiveData<>();
    private final MutableLiveData<Double> todaySales = new MutableLiveData<>(0.0);

    public DashboardViewModel(@NonNull Application application) {
        super(application);
        repository = new POSRepository(application);
        greeting.setValue(FormatUtils.getGreeting());
    }

    public LiveData<List<DashboardStat>> getStats() { return stats; }
    public LiveData<List<DashboardStat>> getAlertStats() { return alertStats; }
    public LiveData<List<Transaction>> getRecentTransactions() { return recentTransactions; }
    public LiveData<Boolean> getIsLoading() { return isLoading; }
    public LiveData<String> getGreeting() { return greeting; }
    public LiveData<Double> getTodaySales() { return todaySales; }

    
    public void loadDashboardData() {
        isLoading.setValue(true);
        greeting.setValue(FormatUtils.getGreeting());

        POSDatabase.databaseWriteExecutor.execute(() -> {
            try {
                
                Double totalSales = repository.getTodayTotalSales();
                int orderCount = repository.getTodayOrderCount();
                Double avgOrder = repository.getTodayAverageOrder();
                Double todayProfit = repository.getTodayTotalProfit();

                
                long yesterdayStart = repository.getStartOfDaysAgo(1);
                long yesterdayEnd = repository.getEndOfDaysAgo(1);
                Double yesterdaySales = repository.getDaySales(yesterdayStart, yesterdayEnd);
                Double yesterdayProfit = repository.getDayProfit(yesterdayStart, yesterdayEnd);

                
                Double monthlyRev = repository.getMonthlyRevenue();
                Double monthlyProf = repository.getMonthlyProfit();

                if (totalSales == null) totalSales = 0.0;
                if (avgOrder == null) avgOrder = 0.0;
                if (todayProfit == null) todayProfit = 0.0;
                if (yesterdaySales == null) yesterdaySales = 0.0;
                if (yesterdayProfit == null) yesterdayProfit = 0.0;
                if (monthlyRev == null) monthlyRev = 0.0;
                if (monthlyProf == null) monthlyProf = 0.0;

                todaySales.postValue(totalSales);

                
                double salesChange = yesterdaySales > 0
                        ? ((totalSales - yesterdaySales) / yesterdaySales) * 100 : 0;
                double profitChange = yesterdayProfit > 0
                        ? ((todayProfit - yesterdayProfit) / yesterdayProfit) * 100 : 0;

                
                List<DashboardStat> statList = new ArrayList<>();

                DashboardStat salesStat = new DashboardStat(
                        "Today's Revenue",
                        FormatUtils.formatCurrency(totalSales),
                        orderCount + " bills processed",
                        R.drawable.ic_money,
                        R.drawable.bg_stat_card
                );
                salesStat.setChangePercentage(salesChange);
                salesStat.setPositiveChange(salesChange >= 0);
                statList.add(salesStat);

                DashboardStat profitStat = new DashboardStat(
                        "Today's Profit",
                        FormatUtils.formatCurrency(todayProfit),
                        totalSales > 0 ? String.format("%.1f%% margin", (todayProfit / totalSales) * 100) : "N/A",
                        R.drawable.ic_trending_up,
                        R.drawable.bg_stat_card_secondary
                );
                profitStat.setChangePercentage(profitChange);
                profitStat.setPositiveChange(profitChange >= 0);
                statList.add(profitStat);

                DashboardStat monthRevStat = new DashboardStat(
                        "Monthly Revenue",
                        FormatUtils.formatCurrency(monthlyRev),
                        "Profit: " + FormatUtils.formatCurrency(monthlyProf),
                        R.drawable.ic_receipt,
                        R.drawable.bg_stat_card
                );
                monthRevStat.setPositiveChange(monthlyProf > 0);
                statList.add(monthRevStat);

                DashboardStat productsStat = new DashboardStat(
                        "Medicines",
                        String.valueOf(repository.getSellableProducts().size()),
                        "Sellable items",
                        R.drawable.ic_products,
                        R.drawable.bg_stat_card_secondary
                );
                statList.add(productsStat);

                stats.postValue(statList);

                
                List<DashboardStat> alerts = new ArrayList<>();

                int expiredCount = repository.getExpiredProductCount();
                int nearExpiryCount = repository.getNearExpiryProductCount();
                int lowStockCount = repository.getLowStockProductCount();
                int outOfStockCount = repository.getOutOfStockProductCount();

                if (expiredCount > 0) {
                    DashboardStat expiredAlert = new DashboardStat(
                            "Expired",
                            String.valueOf(expiredCount),
                            "Remove immediately",
                            R.drawable.ic_delete,
                            R.drawable.bg_stat_card
                    );
                    expiredAlert.setPositiveChange(false);
                    expiredAlert.setChangePercentage(-100); 
                    alerts.add(expiredAlert);
                }

                if (nearExpiryCount > 0) {
                    DashboardStat nearExpiryAlert = new DashboardStat(
                            "Near Expiry",
                            String.valueOf(nearExpiryCount),
                            "Within 30 days",
                            R.drawable.ic_transactions,
                            R.drawable.bg_stat_card_secondary
                    );
                    nearExpiryAlert.setPositiveChange(false);
                    nearExpiryAlert.setChangePercentage(-50);
                    alerts.add(nearExpiryAlert);
                }

                if (lowStockCount > 0) {
                    DashboardStat lowStockAlert = new DashboardStat(
                            "Low Stock",
                            String.valueOf(lowStockCount),
                            "Reorder needed",
                            R.drawable.ic_products,
                            R.drawable.bg_stat_card
                    );
                    lowStockAlert.setPositiveChange(false);
                    lowStockAlert.setChangePercentage(-25);
                    alerts.add(lowStockAlert);
                }

                if (outOfStockCount > 0) {
                    DashboardStat outAlert = new DashboardStat(
                            "Out of Stock",
                            String.valueOf(outOfStockCount),
                            "Unavailable for sale",
                            R.drawable.ic_remove,
                            R.drawable.bg_stat_card_secondary
                    );
                    outAlert.setPositiveChange(false);
                    outAlert.setChangePercentage(-100);
                    alerts.add(outAlert);
                }

                alertStats.postValue(alerts);

                
                List<Transaction> recent = repository.getRecentTransactions(10);
                recentTransactions.postValue(recent);

            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                isLoading.postValue(false);
            }
        });
    }
}
