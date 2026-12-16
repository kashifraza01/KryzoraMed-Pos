package com.pos.premium.ui.dashboard;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.pos.premium.R;
import com.pos.premium.ui.adapters.StatCardAdapter;
import com.pos.premium.ui.adapters.TransactionAdapter;
import com.pos.premium.utils.SessionManager;

public class DashboardFragment extends Fragment {

    private DashboardViewModel viewModel;
    private StatCardAdapter statAdapter;
    private StatCardAdapter alertAdapter;
    private TransactionAdapter transactionAdapter;
    private SessionManager sessionManager;

    private TextView greetingText;
    private SwipeRefreshLayout swipeRefresh;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_dashboard, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        viewModel = new ViewModelProvider(this).get(DashboardViewModel.class);
        sessionManager = new SessionManager(requireContext());

        setupHeader(view);
        setupStatsRecycler(view);
        setupAlertsRecycler(view);
        setupTransactionsRecycler(view);
        setupQuickActions(view);
        setupSwipeRefresh(view);
        observeViewModel();

        viewModel.loadDashboardData();
    }

    @Override
    public void onResume() {
        super.onResume();
        
        if (viewModel != null) {
            viewModel.loadDashboardData();
        }
    }

    private void setupHeader(View view) {
        greetingText = view.findViewById(R.id.greetingText);
        TextView userNameText = view.findViewById(R.id.userNameText);

        
        com.pos.premium.utils.ShopSettingsManager shopSettings =
                new com.pos.premium.utils.ShopSettingsManager(requireContext());
        greetingText.setText(com.pos.premium.utils.FormatUtils.getGreeting() +
                " • " + shopSettings.getShopName());
        userNameText.setText(sessionManager.getDisplayName());

        View settingsBtn = view.findViewById(R.id.settingsButton);
        if (settingsBtn != null) {
            settingsBtn.setOnClickListener(v -> Navigation.findNavController(v).navigate(R.id.settingsFragment));
        }
    }

    private void setupStatsRecycler(View view) {
        RecyclerView statsRecycler = view.findViewById(R.id.statsRecycler);
        statAdapter = new StatCardAdapter();

        GridLayoutManager gridManager = new GridLayoutManager(requireContext(), 2);
        statsRecycler.setLayoutManager(gridManager);
        statsRecycler.setAdapter(statAdapter);
        statsRecycler.setHasFixedSize(false);
        statsRecycler.setItemViewCacheSize(4);
    }

    private void setupAlertsRecycler(View view) {
        RecyclerView alertsRecycler = view.findViewById(R.id.alertsRecycler);
        alertAdapter = new StatCardAdapter();

        GridLayoutManager gridManager = new GridLayoutManager(requireContext(), 2);
        alertsRecycler.setLayoutManager(gridManager);
        alertsRecycler.setAdapter(alertAdapter);
        alertsRecycler.setHasFixedSize(false);
    }

    private void setupTransactionsRecycler(View view) {
        RecyclerView txnRecycler = view.findViewById(R.id.recentTransactionsRecycler);
        transactionAdapter = new TransactionAdapter();
        transactionAdapter.setShowProfit(sessionManager.isAdmin());
        transactionAdapter.setOnTransactionClickListener(txn ->
                com.pos.premium.utils.ReceiptViewer.show(requireContext(), txn));
        txnRecycler.setLayoutManager(new LinearLayoutManager(requireContext()));
        txnRecycler.setAdapter(transactionAdapter);
        txnRecycler.setHasFixedSize(false);
    }

    private void setupQuickActions(View view) {
        view.findViewById(R.id.quickActionPOS).setOnClickListener(v ->
                Navigation.findNavController(v).navigate(R.id.posFragment));

        view.findViewById(R.id.quickActionProducts).setOnClickListener(v ->
                Navigation.findNavController(v).navigate(R.id.productsFragment));

        view.findViewById(R.id.quickActionHistory).setOnClickListener(v ->
                Navigation.findNavController(v).navigate(R.id.transactionsFragment));

        view.findViewById(R.id.quickActionReports).setOnClickListener(v ->
                Navigation.findNavController(v).navigate(R.id.reportsFragment));
    }

    private void setupSwipeRefresh(View view) {
        swipeRefresh = view.findViewById(R.id.swipeRefresh);
        swipeRefresh.setColorSchemeResources(R.color.primary, R.color.secondary);
        swipeRefresh.setProgressBackgroundColorSchemeResource(R.color.bg_card);
        swipeRefresh.setOnRefreshListener(() -> {
            viewModel.loadDashboardData();
        });
    }

    private void observeViewModel() {
        viewModel.getStats().observe(getViewLifecycleOwner(), stats -> {
            statAdapter.submitList(stats);
        });

        
        viewModel.getAlertStats().observe(getViewLifecycleOwner(), alerts -> {
            View view = getView();
            if (view != null) {
                TextView alertTitle = view.findViewById(R.id.alertsSectionTitle);
                RecyclerView alertsRecycler = view.findViewById(R.id.alertsRecycler);

                if (alerts != null && !alerts.isEmpty()) {
                    alertTitle.setVisibility(View.VISIBLE);
                    alertsRecycler.setVisibility(View.VISIBLE);
                    alertAdapter.submitList(alerts);
                } else {
                    alertTitle.setVisibility(View.GONE);
                    alertsRecycler.setVisibility(View.GONE);
                }
            }
        });

        viewModel.getRecentTransactions().observe(getViewLifecycleOwner(), transactions -> {
            transactionAdapter.submitList(transactions);
        });

        viewModel.getGreeting().observe(getViewLifecycleOwner(), greeting -> {
            if (greetingText != null) {
                com.pos.premium.utils.ShopSettingsManager shopSettings =
                        new com.pos.premium.utils.ShopSettingsManager(requireContext());
                greetingText.setText(greeting + " • " + shopSettings.getShopName());
            }
        });

        viewModel.getIsLoading().observe(getViewLifecycleOwner(), isLoading -> {
            if (swipeRefresh != null) {
                swipeRefresh.setRefreshing(isLoading);
            }
        });
    }
}
