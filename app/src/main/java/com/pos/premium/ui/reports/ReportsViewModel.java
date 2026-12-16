package com.pos.premium.ui.reports;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.pos.premium.data.db.POSDatabase;
import com.pos.premium.data.model.Transaction;
import com.pos.premium.data.repository.POSRepository;
import com.pos.premium.utils.FormatUtils;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class ReportsViewModel extends AndroidViewModel {

    private final POSRepository repository;

    
    private final MutableLiveData<Double> todayRevenue = new MutableLiveData<>(0.0);
    private final MutableLiveData<Double> todayProfit = new MutableLiveData<>(0.0);
    private final MutableLiveData<Double> weeklyRevenue = new MutableLiveData<>(0.0);
    private final MutableLiveData<Double> weeklyProfit = new MutableLiveData<>(0.0);
    private final MutableLiveData<Double> monthlyRevenue = new MutableLiveData<>(0.0);
    private final MutableLiveData<Double> monthlyProfit = new MutableLiveData<>(0.0);
    private final MutableLiveData<Double> profitMargin = new MutableLiveData<>(0.0);
    private final MutableLiveData<Integer> monthlyOrders = new MutableLiveData<>(0);

    
    private final MutableLiveData<List<DailyData>> dailyRevenueData = new MutableLiveData<>(new ArrayList<>());

    
    private final MutableLiveData<List<DailyData>> dailyProfitData = new MutableLiveData<>(new ArrayList<>());

    
    private final MutableLiveData<List<TopProduct>> topProducts = new MutableLiveData<>(new ArrayList<>());

    
    private final MutableLiveData<List<PaymentBreakdown>> paymentBreakdown = new MutableLiveData<>(new ArrayList<>());

    
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);

    public ReportsViewModel(@NonNull Application application) {
        super(application);
        repository = new POSRepository(application);
    }

    

    public LiveData<Double> getTodayRevenue() { return todayRevenue; }
    public LiveData<Double> getTodayProfit() { return todayProfit; }
    public LiveData<Double> getWeeklyRevenue() { return weeklyRevenue; }
    public LiveData<Double> getWeeklyProfit() { return weeklyProfit; }
    public LiveData<Double> getMonthlyRevenue() { return monthlyRevenue; }
    public LiveData<Double> getMonthlyProfit() { return monthlyProfit; }
    public LiveData<Double> getProfitMargin() { return profitMargin; }
    public LiveData<Integer> getMonthlyOrders() { return monthlyOrders; }
    public LiveData<List<DailyData>> getDailyRevenueData() { return dailyRevenueData; }
    public LiveData<List<DailyData>> getDailyProfitData() { return dailyProfitData; }
    public LiveData<List<TopProduct>> getTopProducts() { return topProducts; }
    public LiveData<List<PaymentBreakdown>> getPaymentBreakdown() { return paymentBreakdown; }
    public LiveData<Boolean> getIsLoading() { return isLoading; }

    

    public void loadReports() {
        isLoading.setValue(true);

        POSDatabase.databaseWriteExecutor.execute(() -> {
            try {
                loadSummaryCards();
                loadDailyTrends();
                loadTopSellingProducts();
                loadPaymentBreakdown();
            } catch (Exception e) {
                e.printStackTrace();
            } finally {
                isLoading.postValue(false);
            }
        });
    }

    

    private void loadSummaryCards() {
        Double todayRev = repository.getTodayTotalSales();
        Double todayProf = repository.getTodayTotalProfit();
        Double weekRev = repository.getWeeklyRevenue();
        Double weekProf = repository.getWeeklyProfit();
        Double monthRev = repository.getMonthlyRevenue();
        Double monthProf = repository.getMonthlyProfit();
        Double margin = repository.getAverageProfitMargin();
        int monthOrd = repository.getMonthlyOrderCount();

        todayRevenue.postValue(todayRev != null ? todayRev : 0.0);
        todayProfit.postValue(todayProf != null ? todayProf : 0.0);
        weeklyRevenue.postValue(weekRev != null ? weekRev : 0.0);
        weeklyProfit.postValue(weekProf != null ? weekProf : 0.0);
        monthlyRevenue.postValue(monthRev != null ? monthRev : 0.0);
        monthlyProfit.postValue(monthProf != null ? monthProf : 0.0);
        profitMargin.postValue(margin != null ? margin : 0.0);
        monthlyOrders.postValue(monthOrd);
    }

    

    private void loadDailyTrends() {
        SimpleDateFormat dayFormat = new SimpleDateFormat("EEE", Locale.US);
        List<DailyData> revenues = new ArrayList<>();
        List<DailyData> profits = new ArrayList<>();

        for (int i = 6; i >= 0; i--) {
            long dayStart = repository.getStartOfDaysAgo(i);
            long dayEnd = repository.getEndOfDaysAgo(i);

            Double rev = repository.getDaySales(dayStart, dayEnd);
            Double prof = repository.getDayProfit(dayStart, dayEnd);

            Calendar cal = Calendar.getInstance();
            cal.add(Calendar.DAY_OF_YEAR, -i);
            String label = dayFormat.format(cal.getTime());

            revenues.add(new DailyData(label, rev != null ? rev : 0.0));
            profits.add(new DailyData(label, prof != null ? prof : 0.0));
        }

        dailyRevenueData.postValue(revenues);
        dailyProfitData.postValue(profits);
    }

    

    private void loadTopSellingProducts() {
        long monthStart = repository.getStartOfMonth();
        List<Transaction> monthTransactions = repository.getTransactionsForRange(
                monthStart, System.currentTimeMillis());

        
        Map<String, Integer> productQty = new HashMap<>();
        Map<String, Double> productRevenue = new HashMap<>();

        for (Transaction txn : monthTransactions) {
            String summary = txn.getItemsSummary();
            if (summary == null || summary.isEmpty()) continue;

            
            parseItemsSummary(summary, productQty, productRevenue);
        }

        
        List<TopProduct> topList = new ArrayList<>();
        List<Map.Entry<String, Integer>> sorted = new ArrayList<>(productQty.entrySet());
        sorted.sort((a, b) -> b.getValue().compareTo(a.getValue()));

        int rank = 1;
        for (Map.Entry<String, Integer> entry : sorted) {
            if (rank > 10) break;
            String name = entry.getKey();
            int qty = entry.getValue();
            double revenue = productRevenue.containsKey(name) ? productRevenue.get(name) : 0;
            topList.add(new TopProduct(rank, name, qty, revenue));
            rank++;
        }

        topProducts.postValue(topList);
    }

    
    private void parseItemsSummary(String json, Map<String, Integer> qtyMap, Map<String, Double> revMap) {
        try {
            
            String content = json.trim();
            if (content.startsWith("[")) content = content.substring(1);
            if (content.endsWith("]")) content = content.substring(0, content.length() - 1);

            
            String[] items = content.split("\\},\\{");

            for (String item : items) {
                item = item.replace("{", "").replace("}", "");
                String name = extractJsonString(item, "name");
                int qty = extractJsonInt(item, "qty");
                double total = extractJsonDouble(item, "total");

                if (name != null && !name.isEmpty()) {
                    qtyMap.put(name, qtyMap.getOrDefault(name, 0) + qty);
                    revMap.put(name, revMap.getOrDefault(name, 0.0) + total);
                }
            }
        } catch (Exception e) {
            
        }
    }

    private String extractJsonString(String item, String key) {
        String search = "\"" + key + "\":\"";
        int start = item.indexOf(search);
        if (start < 0) return null;
        start += search.length();
        int end = item.indexOf("\"", start);
        if (end < 0) return null;
        return item.substring(start, end);
    }

    private int extractJsonInt(String item, String key) {
        String search = "\"" + key + "\":";
        int start = item.indexOf(search);
        if (start < 0) return 0;
        start += search.length();
        StringBuilder sb = new StringBuilder();
        for (int i = start; i < item.length(); i++) {
            char c = item.charAt(i);
            if (Character.isDigit(c)) sb.append(c);
            else break;
        }
        try { return Integer.parseInt(sb.toString()); } catch (Exception e) { return 0; }
    }

    private double extractJsonDouble(String item, String key) {
        String search = "\"" + key + "\":";
        int start = item.indexOf(search);
        if (start < 0) return 0;
        start += search.length();
        StringBuilder sb = new StringBuilder();
        for (int i = start; i < item.length(); i++) {
            char c = item.charAt(i);
            if (Character.isDigit(c) || c == '.') sb.append(c);
            else break;
        }
        try { return Double.parseDouble(sb.toString()); } catch (Exception e) { return 0; }
    }

    

    private void loadPaymentBreakdown() {
        String[] methods = {"CASH", "EASYPAISA", "JAZZCASH"};
        List<PaymentBreakdown> breakdowns = new ArrayList<>();

        for (String method : methods) {
            int count = repository.getTransactionCountByPaymentMethod(method);
            Double revenue = repository.getRevenueByPaymentMethod(method);
            if (count > 0) {
                breakdowns.add(new PaymentBreakdown(method, count, revenue != null ? revenue : 0.0));
            }
        }

        paymentBreakdown.postValue(breakdowns);
    }

    

    
    public static class DailyData {
        public final String label;
        public final double value;

        public DailyData(String label, double value) {
            this.label = label;
            this.value = value;
        }
    }

    
    public static class TopProduct {
        public final int rank;
        public final String name;
        public final int totalQty;
        public final double totalRevenue;

        public TopProduct(int rank, String name, int totalQty, double totalRevenue) {
            this.rank = rank;
            this.name = name;
            this.totalQty = totalQty;
            this.totalRevenue = totalRevenue;
        }
    }

    
    public static class PaymentBreakdown {
        public final String method;
        public final int count;
        public final double revenue;

        public PaymentBreakdown(String method, int count, double revenue) {
            this.method = method;
            this.count = count;
            this.revenue = revenue;
        }
    }
}
