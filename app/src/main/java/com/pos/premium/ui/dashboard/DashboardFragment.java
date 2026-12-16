package com.pos.premium.ui.dashboard;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import com.pos.premium.R;
import com.pos.premium.data.db.POSDatabase;
import com.pos.premium.data.model.Product;
import com.pos.premium.data.model.Purchase;
import com.pos.premium.data.model.Supplier;
import com.pos.premium.data.repository.POSRepository;
import com.pos.premium.ui.adapters.TransactionAdapter;
import com.pos.premium.utils.FormatUtils;
import com.pos.premium.utils.ReceiptViewer;
import com.pos.premium.utils.SessionManager;
import com.pos.premium.utils.ShopSettingsManager;
import java.util.List;
import java.util.Locale;

public class DashboardFragment extends Fragment {
    private DashboardViewModel viewModel;
    private TransactionAdapter transactionAdapter;
    private SessionManager sessionManager;
    private POSRepository repository;
    private SwipeRefreshLayout swipeRefresh;
    private TextView txtTodaySales, txtTodayPurchase, txtTodayProfit, txtTodayProfitLabel;

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_dashboard, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(DashboardViewModel.class);
        sessionManager = new SessionManager(requireContext());
        repository = new POSRepository(requireContext());

        ShopSettingsManager shop = new ShopSettingsManager(requireContext());
        TextView storeName = view.findViewById(R.id.userNameText);
        TextView subtitle = view.findViewById(R.id.greetingText);
        if (storeName != null) storeName.setText(shop.getShopName());
        if (subtitle != null) subtitle.setText(shop.getShopAddress() + " • " + sessionManager.getDisplayName());

        txtTodaySales = view.findViewById(R.id.txtTodaySales);
        txtTodayPurchase = view.findViewById(R.id.txtTodayPurchase);
        txtTodayProfit = view.findViewById(R.id.txtTodayProfit);
        txtTodayProfitLabel = view.findViewById(R.id.txtTodayProfitLabel);

        RecyclerView txnRecycler = view.findViewById(R.id.recentTransactionsRecycler);
        transactionAdapter = new TransactionAdapter();
        transactionAdapter.setShowProfit(sessionManager.isAdmin());
        transactionAdapter.setOnTransactionClickListener(txn -> ReceiptViewer.show(requireContext(), txn));
        txnRecycler.setLayoutManager(new LinearLayoutManager(requireContext()));
        txnRecycler.setAdapter(transactionAdapter);

        setupActions(view);

        swipeRefresh = view.findViewById(R.id.swipeRefresh);
        swipeRefresh.setColorSchemeResources(R.color.primary);
        swipeRefresh.setOnRefreshListener(this::refreshAll);

        viewModel.getRecentTransactions().observe(getViewLifecycleOwner(), list -> transactionAdapter.submitList(list));
        viewModel.getIsLoading().observe(getViewLifecycleOwner(), loading -> { if (swipeRefresh != null) swipeRefresh.setRefreshing(Boolean.TRUE.equals(loading)); });

        refreshAll();
    }

    @Override
    public void onResume() {
        super.onResume();
        refreshAll();
    }

    private void refreshAll() {
        viewModel.loadDashboardData();
        POSDatabase.databaseWriteExecutor.execute(() -> {
            Double sales = repository.getTodayTotalSales();
            Double purchase = repository.getTodayTotalPurchaseCost();
            Double profit = repository.getTodayTotalProfit();
            int orders = repository.getTodayOrderCount();
            double s = sales != null ? sales : 0.0;
            double p = purchase != null ? purchase : 0.0;
            double pr = profit != null ? profit : 0.0;
            if (isAdded()) {
                requireActivity().runOnUiThread(() -> {
                    if (txtTodaySales != null) txtTodaySales.setText(String.format(Locale.US, "Rs %,.0f", s));
                    if (txtTodayPurchase != null) txtTodayPurchase.setText(String.format(Locale.US, "Rs %,.0f", p));
                    if (sessionManager.isAdmin()) {
                        if (txtTodayProfit != null) txtTodayProfit.setText(String.format(Locale.US, "Rs %,.0f", pr));
                        if (txtTodayProfitLabel != null) txtTodayProfitLabel.setText("Today Profit");
                    } else {
                        if (txtTodayProfit != null) txtTodayProfit.setText(orders + " Bills");
                        if (txtTodayProfitLabel != null) txtTodayProfitLabel.setText("Today Orders");
                    }
                });
            }
        });
    }

    private void setupActions(View view) {
        view.findViewById(R.id.settingsButton).setOnClickListener(v -> Navigation.findNavController(v).navigate(R.id.settingsFragment));
        view.findViewById(R.id.cardTodaySales).setOnClickListener(v -> Navigation.findNavController(v).navigate(R.id.transactionsFragment));
        view.findViewById(R.id.cardTodayPurchase).setOnClickListener(v -> showPurchaseListDialog());
        view.findViewById(R.id.cardTodayProfit).setOnClickListener(v -> Navigation.findNavController(v).navigate(R.id.reportsFragment));

        view.findViewById(R.id.quickActionPOS).setOnClickListener(v -> Navigation.findNavController(v).navigate(R.id.posFragment));
        view.findViewById(R.id.quickActionProducts).setOnClickListener(v -> Navigation.findNavController(v).navigate(R.id.productsFragment));
        view.findViewById(R.id.qaPurchase).setOnClickListener(v -> Navigation.findNavController(v).navigate(R.id.productsFragment));
        view.findViewById(R.id.quickActionHistory).setOnClickListener(v -> Navigation.findNavController(v).navigate(R.id.transactionsFragment));
        view.findViewById(R.id.qaLossProfit).setOnClickListener(v -> Navigation.findNavController(v).navigate(R.id.reportsFragment));
        view.findViewById(R.id.quickActionReports).setOnClickListener(v -> Navigation.findNavController(v).navigate(R.id.reportsFragment));

        view.findViewById(R.id.qaParties).setOnClickListener(v -> showSuppliersDialog());
        view.findViewById(R.id.qaDueList).setOnClickListener(v -> showDueListDialog());
        view.findViewById(R.id.qaPurchaseList).setOnClickListener(v -> showPurchaseListDialog());
        view.findViewById(R.id.qaStock).setOnClickListener(v -> showStockAlertsDialog());
        view.findViewById(R.id.qaLedger).setOnClickListener(v -> showLedgerDialog());
        view.findViewById(R.id.qaExpireItem).setOnClickListener(v -> showExpiryDialog());
    }

    private void showSuppliersDialog() {
        POSDatabase.databaseWriteExecutor.execute(() -> {
            List<Supplier> list = repository.getAllActiveSuppliers();
            StringBuilder sb = new StringBuilder();
            for (Supplier s : list) {
                sb.append("• ").append(s.getName()).append("\n   ").append(s.getPhone()).append(" | Due: ").append(s.getFormattedBalance()).append("\n\n");
            }
            if (sb.length() == 0) sb.append("No active pharma distributors.");
            if (isAdded()) requireActivity().runOnUiThread(() -> new AlertDialog.Builder(requireContext()).setTitle("Pharma Distributors (Parties)").setMessage(sb.toString().trim()).setPositiveButton("Close", null).show());
        });
    }

    private void showDueListDialog() {
        POSDatabase.databaseWriteExecutor.execute(() -> {
            Double supDue = repository.getTotalOutstandingBalance();
            Double purDue = repository.getTotalOutstandingPurchaseAmount();
            int pendingCount = repository.getPendingPaymentCount();
            String msg = "Supplier Payable Balance: " + FormatUtils.formatCurrency(supDue != null ? supDue : 0.0)
                    + "\nPending Purchase Invoices: " + pendingCount
                    + "\nUnpaid Stock Amount: " + FormatUtils.formatCurrency(purDue != null ? purDue : 0.0);
            if (isAdded()) requireActivity().runOnUiThread(() -> new AlertDialog.Builder(requireContext()).setTitle("Payable & Due Summary").setMessage(msg).setPositiveButton("OK", null).show());
        });
    }

    private void showPurchaseListDialog() {
        POSDatabase.databaseWriteExecutor.execute(() -> {
            List<Purchase> list = repository.getRecentPurchases(10);
            StringBuilder sb = new StringBuilder();
            for (Purchase p : list) {
                sb.append("• ").append(p.getProductName()).append(" (x").append(p.getQuantity()).append(")\n   ")
                  .append(p.getSupplierName()).append(" — ").append(p.getFormattedTotalCost()).append(" [").append(p.getPaymentStatus()).append("]\n\n");
            }
            if (sb.length() == 0) sb.append("No recent purchase entries.");
            if (isAdded()) requireActivity().runOnUiThread(() -> new AlertDialog.Builder(requireContext()).setTitle("Recent Stock Purchases").setMessage(sb.toString().trim()).setPositiveButton("Close", null).show());
        });
    }

    private void showStockAlertsDialog() {
        POSDatabase.databaseWriteExecutor.execute(() -> {
            List<Product> low = repository.getLowStockProducts();
            List<Product> out = repository.getOutOfStockProducts();
            StringBuilder sb = new StringBuilder();
            sb.append("Out of Stock: ").append(out.size()).append(" items\nLow Stock: ").append(low.size()).append(" items\n\n");
            for (Product p : low) {
                sb.append("• ").append(p.getName()).append(" — Left: ").append(p.getStock()).append(" units\n");
            }
            if (isAdded()) requireActivity().runOnUiThread(() -> new AlertDialog.Builder(requireContext()).setTitle("Inventory Stock Status").setMessage(sb.toString().trim()).setPositiveButton("Manage Stock", (d, w) -> Navigation.findNavController(requireView()).navigate(R.id.productsFragment)).setNegativeButton("Close", null).show());
        });
    }

    private void showLedgerDialog() {
        POSDatabase.databaseWriteExecutor.execute(() -> {
            Double rev = repository.getOverallTotalRevenue();
            Double prof = repository.getOverallTotalProfit();
            Double cash = repository.getRevenueByPaymentMethod("Cash");
            Double ep = repository.getRevenueByPaymentMethod("Easypaisa");
            Double jc = repository.getRevenueByPaymentMethod("JazzCash");
            String msg = "Total Revenue: " + FormatUtils.formatCurrency(rev != null ? rev : 0.0)
                    + "\nTotal Net Profit: " + FormatUtils.formatCurrency(prof != null ? prof : 0.0)
                    + "\n\nCash Counter: " + FormatUtils.formatCurrency(cash != null ? cash : 0.0)
                    + "\nEasypaisa: " + FormatUtils.formatCurrency(ep != null ? ep : 0.0)
                    + "\nJazzCash: " + FormatUtils.formatCurrency(jc != null ? jc : 0.0);
            if (isAdded()) requireActivity().runOnUiThread(() -> new AlertDialog.Builder(requireContext()).setTitle("Pharmacy Cash & Wallet Ledger").setMessage(msg).setPositiveButton("Close", null).show());
        });
    }

    private void showExpiryDialog() {
        POSDatabase.databaseWriteExecutor.execute(() -> {
            List<Product> exp = repository.getExpiredProducts();
            List<Product> near = repository.getNearExpiryProducts();
            StringBuilder sb = new StringBuilder();
            sb.append("Expired Medicines: ").append(exp.size()).append("\nExpiring Within 30 Days: ").append(near.size()).append("\n\n");
            for (Product p : near) {
                sb.append("• ").append(p.getName()).append(" (Batch: ").append(p.getBatchNumber()).append(")\n   Exp: ").append(FormatUtils.formatDate(p.getExpiryDate())).append("\n");
            }
            if (isAdded()) requireActivity().runOnUiThread(() -> new AlertDialog.Builder(requireContext()).setTitle("Batch & Expiry Monitor").setMessage(sb.toString().trim()).setPositiveButton("Close", null).show());
        });
    }
}