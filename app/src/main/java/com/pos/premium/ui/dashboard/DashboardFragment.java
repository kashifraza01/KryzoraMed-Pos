package com.pos.premium.ui.dashboard;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.text.InputType;
import android.view.*;
import android.widget.*;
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
import com.pos.premium.data.model.*;
import com.pos.premium.data.repository.POSRepository;
import com.pos.premium.ui.adapters.TransactionAdapter;
import com.pos.premium.ui.main.MainActivity;
import com.pos.premium.utils.*;
import java.util.*;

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
        viewModel.getIsLoading().observe(getViewLifecycleOwner(), loading -> {
            if (swipeRefresh != null) swipeRefresh.setRefreshing(Boolean.TRUE.equals(loading));
        });

        refreshAll();
    }

    @Override
    public void onResume() {
        super.onResume();
        refreshAll();
    }

    private void navTo(int destId) {
        if (getActivity() instanceof MainActivity) {
            ((MainActivity) getActivity()).navigateTopLevel(destId);
        } else if (getView() != null) {
            Navigation.findNavController(getView()).navigate(destId);
        }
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
        view.findViewById(R.id.settingsButton).setOnClickListener(v -> navTo(R.id.settingsFragment));
        view.findViewById(R.id.cardTodaySales).setOnClickListener(v -> navTo(R.id.transactionsFragment));
        view.findViewById(R.id.cardTodayPurchase).setOnClickListener(v -> showPurchaseListDialog());
        view.findViewById(R.id.cardTodayProfit).setOnClickListener(v -> navTo(R.id.reportsFragment));

        view.findViewById(R.id.quickActionPOS).setOnClickListener(v -> navTo(R.id.posFragment));
        view.findViewById(R.id.quickActionProducts).setOnClickListener(v -> navTo(R.id.productsFragment));
        view.findViewById(R.id.quickActionHistory).setOnClickListener(v -> navTo(R.id.transactionsFragment));
        view.findViewById(R.id.qaLossProfit).setOnClickListener(v -> navTo(R.id.reportsFragment));
        view.findViewById(R.id.quickActionReports).setOnClickListener(v -> navTo(R.id.reportsFragment));

        view.findViewById(R.id.qaParties).setOnClickListener(v -> showSuppliersDialog());
        view.findViewById(R.id.qaPurchase).setOnClickListener(v -> showNewPurchaseDialog());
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
                sb.append("• ").append(s.getName()).append("\n   Contact: ")
                  .append(s.getContactPerson() != null ? s.getContactPerson() : "N/A")
                  .append(" | ").append(s.getPhone())
                  .append("\n   Payable Due: ").append(s.getFormattedBalance()).append("\n\n");
            }
            if (sb.length() == 0) sb.append("No distributors found.");
            if (isAdded()) {
                requireActivity().runOnUiThread(() -> new AlertDialog.Builder(requireContext())
                        .setTitle("Pharma Distributors (Parties)")
                        .setMessage(sb.toString().trim())
                        .setPositiveButton("+ Add Party", (d, w) -> showAddSupplierForm())
                        .setNeutralButton("Pay Due", (d, w) -> showPaySupplierDialog(list))
                        .setNegativeButton("Close", null)
                        .show());
            }
        });
    }

    private void showAddSupplierForm() {
        LinearLayout layout = new LinearLayout(requireContext());
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(48, 24, 48, 12);

        EditText etName = new EditText(requireContext()); etName.setHint("Distributor Name (e.g. Getz Pharma)");
        EditText etContact = new EditText(requireContext()); etContact.setHint("Contact Person");
        EditText etPhone = new EditText(requireContext()); etPhone.setHint("Phone (+92-300-...)"); etPhone.setInputType(InputType.TYPE_CLASS_PHONE);
        EditText etCity = new EditText(requireContext()); etCity.setHint("City (e.g. Karachi)");
        EditText etDue = new EditText(requireContext()); etDue.setHint("Opening Due Balance (Rs)"); etDue.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);

        layout.addView(etName); layout.addView(etContact); layout.addView(etPhone); layout.addView(etCity); layout.addView(etDue);

        new AlertDialog.Builder(requireContext())
                .setTitle("Add Pharma Distributor")
                .setView(layout)
                .setPositiveButton("Save", (d, w) -> {
                    String name = etName.getText().toString().trim();
                    if (name.isEmpty()) { Toast.makeText(requireContext(), "Distributor name required", Toast.LENGTH_SHORT).show(); return; }
                    Supplier s = new Supplier(name, etContact.getText().toString().trim(), etPhone.getText().toString().trim(), "");
                    s.setCity(etCity.getText().toString().trim().isEmpty() ? "Karachi" : etCity.getText().toString().trim());
                    double bal = 0; try { bal = Double.parseDouble(etDue.getText().toString().trim()); } catch (Exception ignored) {}
                    s.setOutstandingBalance(bal);
                    repository.insertSupplier(s);
                    Toast.makeText(requireContext(), "Distributor saved", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showPaySupplierDialog(List<Supplier> suppliers) {
        if (suppliers == null || suppliers.isEmpty()) { Toast.makeText(requireContext(), "No suppliers available", Toast.LENGTH_SHORT).show(); return; }
        String[] names = new String[suppliers.size()];
        for (int i = 0; i < suppliers.size(); i++) names[i] = suppliers.get(i).getName() + " (Due: " + suppliers.get(i).getFormattedBalance() + ")";

        LinearLayout layout = new LinearLayout(requireContext());
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(48, 24, 48, 12);
        Spinner sp = new Spinner(requireContext());
        sp.setAdapter(new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_dropdown_item, names));
        EditText etAmt = new EditText(requireContext());
        etAmt.setHint("Payment Amount (Rs)");
        etAmt.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        layout.addView(sp);
        layout.addView(etAmt);

        new AlertDialog.Builder(requireContext())
                .setTitle("Record Supplier Payment")
                .setView(layout)
                .setPositiveButton("Pay Now", (d, w) -> {
                    double amt = 0; try { amt = Double.parseDouble(etAmt.getText().toString().trim()); } catch (Exception ignored) {}
                    if (amt <= 0) { Toast.makeText(requireContext(), "Enter valid amount", Toast.LENGTH_SHORT).show(); return; }
                    Supplier chosen = suppliers.get(sp.getSelectedItemPosition());
                    repository.paySupplierDue(chosen, amt);
                    Toast.makeText(requireContext(), "Paid Rs " + amt + " to " + chosen.getName(), Toast.LENGTH_SHORT).show();
                    refreshAll();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showNewPurchaseDialog() {
        POSDatabase.databaseWriteExecutor.execute(() -> {
            List<Supplier> suppliers = repository.getAllActiveSuppliers();
            List<Product> products = repository.getAllProducts();
            if (!isAdded()) return;
            requireActivity().runOnUiThread(() -> {
                if (suppliers.isEmpty() || products.isEmpty()) {
                    Toast.makeText(requireContext(), "Add a supplier and product first", Toast.LENGTH_SHORT).show();
                    return;
                }
                ScrollView sv = new ScrollView(requireContext());
                LinearLayout layout = new LinearLayout(requireContext());
                layout.setOrientation(LinearLayout.VERTICAL);
                layout.setPadding(48, 24, 48, 12);

                String[] supNames = new String[suppliers.size()];
                for (int i = 0; i < suppliers.size(); i++) supNames[i] = suppliers.get(i).getName();
                Spinner spSup = new Spinner(requireContext());
                spSup.setAdapter(new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_dropdown_item, supNames));

                String[] prodNames = new String[products.size()];
                for (int i = 0; i < products.size(); i++) prodNames[i] = products.get(i).getName() + " (Stock: " + products.get(i).getStock() + ")";
                Spinner spProd = new Spinner(requireContext());
                spProd.setAdapter(new ArrayAdapter<>(requireContext(), android.R.layout.simple_spinner_dropdown_item, prodNames));

                EditText etQty = new EditText(requireContext()); etQty.setHint("Quantity Purchased *"); etQty.setInputType(InputType.TYPE_CLASS_NUMBER);
                EditText etCost = new EditText(requireContext()); etCost.setHint("Unit Purchase Cost (Rs) *"); etCost.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
                EditText etMrp = new EditText(requireContext()); etMrp.setHint("New Selling MRP (Rs)"); etMrp.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
                EditText etBatch = new EditText(requireContext()); etBatch.setHint("Batch Number (e.g. B-2026)");
                EditText etPaid = new EditText(requireContext()); etPaid.setHint("Amount Paid Now (Rs)"); etPaid.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);

                final long[] expiryTs = {System.currentTimeMillis() + (365L * 86400000L)};
                Button btnExp = new Button(requireContext());
                btnExp.setText("Expiry: " + FormatUtils.formatDate(expiryTs[0]));
                btnExp.setOnClickListener(v -> {
                    Calendar c = Calendar.getInstance();
                    c.setTimeInMillis(expiryTs[0]);
                    new DatePickerDialog(requireContext(), (p, y, m, d) -> {
                        Calendar sel = Calendar.getInstance(); sel.set(y, m, d, 23, 59, 59);
                        expiryTs[0] = sel.getTimeInMillis();
                        btnExp.setText("Expiry: " + FormatUtils.formatDate(expiryTs[0]));
                    }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
                });

                layout.addView(spSup); layout.addView(spProd); layout.addView(etQty); layout.addView(etCost);
                layout.addView(etMrp); layout.addView(etBatch); layout.addView(btnExp); layout.addView(etPaid);
                sv.addView(layout);

                new AlertDialog.Builder(requireContext())
                        .setTitle("Record Stock Purchase")
                        .setView(sv)
                        .setPositiveButton("Save Purchase", (d, w) -> {
                            int qty = 0; double unitCost = 0, mrp = 0, paid = 0;
                            try { qty = Integer.parseInt(etQty.getText().toString().trim()); } catch (Exception ignored) {}
                            try { unitCost = Double.parseDouble(etCost.getText().toString().trim()); } catch (Exception ignored) {}
                            try { mrp = Double.parseDouble(etMrp.getText().toString().trim()); } catch (Exception ignored) {}
                            try { paid = Double.parseDouble(etPaid.getText().toString().trim()); } catch (Exception ignored) {}
                            if (qty <= 0 || unitCost <= 0) {
                                Toast.makeText(requireContext(), "Enter valid quantity and unit cost", Toast.LENGTH_SHORT).show();
                                return;
                            }
                            Supplier sup = suppliers.get(spSup.getSelectedItemPosition());
                            Product prod = products.get(spProd.getSelectedItemPosition());
                            if (mrp <= 0) mrp = prod.getPrice();
                            String batch = etBatch.getText().toString().trim();
                            if (batch.isEmpty()) batch = prod.getBatchNumber();

                            final int finalQty = qty; Purchase purchase = new Purchase(sup.getId(), sup.getName(), prod.getId(), prod.getName(), qty, unitCost, mrp, batch, expiryTs[0]);
                            purchase.setPurchaseId("PUR-" + (System.currentTimeMillis() % 100000));
                            purchase.setAmountPaid(paid);
                            purchase.setPaymentStatus(paid >= purchase.getTotalCost() ? "PAID" : "PENDING");
                            purchase.setReceivedBy(sessionManager.getDisplayName());

                            POSDatabase.databaseWriteExecutor.execute(() -> {
                                repository.processAtomicPurchase(purchase);
                                if (isAdded()) {
                                    requireActivity().runOnUiThread(() -> {
                                        Toast.makeText(requireContext(), "Stock updated (+ " + finalQty + " " + prod.getName() + ")", Toast.LENGTH_SHORT).show();
                                        refreshAll();
                                    });
                                }
                            });
                        })
                        .setNegativeButton("Cancel", null)
                        .show();
            });
        });
    }

    private void showDueListDialog() {
        POSDatabase.databaseWriteExecutor.execute(() -> {
            List<Supplier> suppliers = repository.getAllActiveSuppliers();
            Double supDue = repository.getTotalOutstandingBalance();
            Double purDue = repository.getTotalOutstandingPurchaseAmount();
            int pendingCount = repository.getPendingPaymentCount();
            StringBuilder sb = new StringBuilder();
            sb.append("Total Supplier Balance: ").append(FormatUtils.formatCurrency(supDue != null ? supDue : 0.0))
              .append("\nPending Invoices: ").append(pendingCount)
              .append(" (").append(FormatUtils.formatCurrency(purDue != null ? purDue : 0.0)).append(")\n\n");
            for (Supplier s : suppliers) {
                if (s.getOutstandingBalance() > 0) {
                    sb.append("• ").append(s.getName()).append(": ").append(s.getFormattedBalance()).append("\n");
                }
            }
            if (isAdded()) {
                requireActivity().runOnUiThread(() -> new AlertDialog.Builder(requireContext())
                        .setTitle("Due & Payable List")
                        .setMessage(sb.toString().trim())
                        .setPositiveButton("Pay Supplier Due", (d, w) -> showPaySupplierDialog(suppliers))
                        .setNegativeButton("Close", null)
                        .show());
            }
        });
    }

    private void showPurchaseListDialog() {
        POSDatabase.databaseWriteExecutor.execute(() -> {
            List<Purchase> list = repository.getRecentPurchases(15);
            StringBuilder sb = new StringBuilder();
            for (Purchase p : list) {
                sb.append("• ").append(p.getProductName()).append(" x").append(p.getQuantity())
                  .append("\n   ").append(p.getSupplierName()).append(" — ").append(p.getFormattedTotalCost())
                  .append(" [").append(p.getPaymentStatus()).append("]\n\n");
            }
            if (sb.length() == 0) sb.append("No purchase records found.");
            if (isAdded()) {
                requireActivity().runOnUiThread(() -> new AlertDialog.Builder(requireContext())
                        .setTitle("Stock Purchase History")
                        .setMessage(sb.toString().trim())
                        .setPositiveButton("+ New Purchase", (d, w) -> showNewPurchaseDialog())
                        .setNegativeButton("Close", null)
                        .show());
            }
        });
    }

    private void showStockAlertsDialog() {
        POSDatabase.databaseWriteExecutor.execute(() -> {
            List<Product> low = repository.getLowStockProducts();
            List<Product> out = repository.getOutOfStockProducts();
            StringBuilder sb = new StringBuilder();
            sb.append("Out of Stock: ").append(out.size()).append(" items\nLow Stock Alerts: ").append(low.size()).append(" items\n\n");
            for (Product p : out) sb.append("[OUT] ").append(p.getName()).append(" (0 left)\n");
            for (Product p : low) sb.append("[LOW] ").append(p.getName()).append(" (").append(p.getStock()).append(" left)\n");
            if (out.isEmpty() && low.isEmpty()) sb.append("All medicines are well-stocked!");
            if (isAdded()) {
                requireActivity().runOnUiThread(() -> new AlertDialog.Builder(requireContext())
                        .setTitle("Inventory Stock Monitor")
                        .setMessage(sb.toString().trim())
                        .setPositiveButton("Restock Now", (d, w) -> showNewPurchaseDialog())
                        .setNeutralButton("All Medicines", (d, w) -> navTo(R.id.productsFragment))
                        .setNegativeButton("Close", null)
                        .show());
            }
        });
    }

    private void showLedgerDialog() {
        POSDatabase.databaseWriteExecutor.execute(() -> {
            Double rev = repository.getOverallTotalRevenue();
            Double prof = repository.getOverallTotalProfit();
            Double cash = repository.getRevenueByPaymentMethod("Cash");
            Double ep = repository.getRevenueByPaymentMethod("Easypaisa");
            Double jc = repository.getRevenueByPaymentMethod("JazzCash");
            Double card = repository.getRevenueByPaymentMethod("Card");
            Double payable = repository.getTotalOutstandingBalance();
            String msg = "Total Sales Revenue: " + FormatUtils.formatCurrency(rev != null ? rev : 0.0)
                    + "\nTotal Net Profit: " + FormatUtils.formatCurrency(prof != null ? prof : 0.0)
                    + "\nSupplier Payables: " + FormatUtils.formatCurrency(payable != null ? payable : 0.0)
                    + "\n\n--- Payment Channels ---"
                    + "\nCash Counter: " + FormatUtils.formatCurrency(cash != null ? cash : 0.0)
                    + "\nEasypaisa: " + FormatUtils.formatCurrency(ep != null ? ep : 0.0)
                    + "\nJazzCash: " + FormatUtils.formatCurrency(jc != null ? jc : 0.0)
                    + "\nCard: " + FormatUtils.formatCurrency(card != null ? card : 0.0);
            if (isAdded()) {
                requireActivity().runOnUiThread(() -> new AlertDialog.Builder(requireContext())
                        .setTitle("Pharmacy Financial Ledger")
                        .setMessage(msg)
                        .setPositiveButton("Full Reports", (d, w) -> navTo(R.id.reportsFragment))
                        .setNegativeButton("Close", null)
                        .show());
            }
        });
    }

    private void showExpiryDialog() {
        POSDatabase.databaseWriteExecutor.execute(() -> {
            List<Product> exp = repository.getExpiredProducts();
            List<Product> near = repository.getNearExpiryProducts();
            StringBuilder sb = new StringBuilder();
            sb.append("Expired Batches: ").append(exp.size()).append("\nExpiring Within 30 Days: ").append(near.size()).append("\n\n");
            for (Product p : exp) sb.append("[EXPIRED] ").append(p.getName()).append(" (Batch: ").append(p.getBatchNumber()).append(")\n");
            for (Product p : near) sb.append("[NEAR] ").append(p.getName()).append(" — Exp: ").append(FormatUtils.formatDate(p.getExpiryDate())).append("\n");
            if (exp.isEmpty() && near.isEmpty()) sb.append("No expired or near-expiry batches.");
            if (isAdded()) {
                requireActivity().runOnUiThread(() -> {
                    AlertDialog.Builder b = new AlertDialog.Builder(requireContext())
                            .setTitle("Batch & Expiry Monitor")
                            .setMessage(sb.toString().trim())
                            .setNegativeButton("Close", null);
                    if (!exp.isEmpty()) {
                        b.setPositiveButton("Zero Out Expired", (d, w) -> {
                            for (Product p : exp) {
                                p.setStock(0);
                                repository.updateProduct(p);
                            }
                            Toast.makeText(requireContext(), "Expired stock cleared", Toast.LENGTH_SHORT).show();
                            refreshAll();
                        });
                    }
                    b.show();
                });
            }
        });
    }
}