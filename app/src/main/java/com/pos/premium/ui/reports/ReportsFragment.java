package com.pos.premium.ui.reports;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.components.Legend;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.github.mikephil.charting.formatter.PercentFormatter;
import com.pos.premium.R;
import com.pos.premium.utils.FormatUtils;

import java.util.ArrayList;
import java.util.List;

public class ReportsFragment extends Fragment {

    private ReportsViewModel viewModel;
    private TopProductAdapter topProductAdapter;

    
    private TextView todayRevenueText, todayProfitText;
    private TextView weeklyRevenueText, weeklyProfitText;
    private TextView monthlyRevenueText, monthlyProfitText;
    private TextView monthlyOrdersText, profitMarginText;
    private BarChart revenueChart;
    private LineChart profitChart;
    private PieChart paymentChart;
    private LinearLayout paymentLegend;
    private SwipeRefreshLayout swipeRefresh;

    
    private static final int COLOR_PRIMARY = Color.parseColor("#2563EB");
    private static final int COLOR_SECONDARY = Color.parseColor("#0D9488");
    private static final int COLOR_ACCENT = Color.parseColor("#F59E0B");
    private static final int COLOR_INFO = Color.parseColor("#06B6D4");
    private static final int COLOR_TEXT = Color.parseColor("#475569");
    private static final int COLOR_GRID = Color.parseColor("#E2E8F0");
    private static final int COLOR_BG = Color.parseColor("#FFFFFF");

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_reports, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(ReportsViewModel.class);

        bindViews(view);
        setupCharts();
        setupRecycler(view);
        setupSwipeRefresh();
        observeViewModel();

        viewModel.loadReports();
    }

    

    private void bindViews(View view) {
        todayRevenueText = view.findViewById(R.id.todayRevenueText);
        todayProfitText = view.findViewById(R.id.todayProfitText);
        weeklyRevenueText = view.findViewById(R.id.weeklyRevenueText);
        weeklyProfitText = view.findViewById(R.id.weeklyProfitText);
        monthlyRevenueText = view.findViewById(R.id.monthlyRevenueText);
        monthlyProfitText = view.findViewById(R.id.monthlyProfitText);
        monthlyOrdersText = view.findViewById(R.id.monthlyOrdersText);
        profitMarginText = view.findViewById(R.id.profitMarginText);
        revenueChart = view.findViewById(R.id.revenueChart);
        profitChart = view.findViewById(R.id.profitChart);
        paymentChart = view.findViewById(R.id.paymentChart);
        paymentLegend = view.findViewById(R.id.paymentLegend);
        swipeRefresh = view.findViewById(R.id.swipeRefreshReports);
    }

    

    private void setupCharts() {
        setupRevenueChart();
        setupProfitChart();
        setupPaymentChart();
    }

    private void setupRevenueChart() {
        revenueChart.setBackgroundColor(Color.TRANSPARENT);
        revenueChart.setDrawBarShadow(false);
        revenueChart.setDrawValueAboveBar(true);
        revenueChart.getDescription().setEnabled(false);
        revenueChart.setMaxVisibleValueCount(7);
        revenueChart.setPinchZoom(false);
        revenueChart.setDrawGridBackground(false);
        revenueChart.setTouchEnabled(true);
        revenueChart.setDragEnabled(false);
        revenueChart.setScaleEnabled(false);
        revenueChart.animateY(800);

        
        XAxis xAxis = revenueChart.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setGranularity(1f);
        xAxis.setTextColor(COLOR_TEXT);
        xAxis.setTextSize(10f);
        xAxis.setDrawGridLines(false);
        xAxis.setDrawAxisLine(false);

        
        YAxis leftAxis = revenueChart.getAxisLeft();
        leftAxis.setTextColor(COLOR_TEXT);
        leftAxis.setTextSize(10f);
        leftAxis.setDrawGridLines(true);
        leftAxis.setGridColor(COLOR_GRID);
        leftAxis.setDrawAxisLine(false);
        leftAxis.setAxisMinimum(0f);

        
        revenueChart.getAxisRight().setEnabled(false);

        
        Legend legend = revenueChart.getLegend();
        legend.setTextColor(COLOR_TEXT);
        legend.setTextSize(11f);
    }

    private void setupProfitChart() {
        profitChart.setBackgroundColor(Color.TRANSPARENT);
        profitChart.getDescription().setEnabled(false);
        profitChart.setTouchEnabled(true);
        profitChart.setDragEnabled(false);
        profitChart.setScaleEnabled(false);
        profitChart.setPinchZoom(false);
        profitChart.setDrawGridBackground(false);
        profitChart.animateX(1000);

        
        XAxis xAxis = profitChart.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setGranularity(1f);
        xAxis.setTextColor(COLOR_TEXT);
        xAxis.setTextSize(10f);
        xAxis.setDrawGridLines(false);
        xAxis.setDrawAxisLine(false);

        
        YAxis leftAxis = profitChart.getAxisLeft();
        leftAxis.setTextColor(COLOR_TEXT);
        leftAxis.setTextSize(10f);
        leftAxis.setDrawGridLines(true);
        leftAxis.setGridColor(COLOR_GRID);
        leftAxis.setDrawAxisLine(false);

        
        profitChart.getAxisRight().setEnabled(false);

        
        Legend legend = profitChart.getLegend();
        legend.setTextColor(COLOR_TEXT);
        legend.setTextSize(11f);
    }

    private void setupPaymentChart() {
        paymentChart.setBackgroundColor(Color.TRANSPARENT);
        paymentChart.getDescription().setEnabled(false);
        paymentChart.setUsePercentValues(true);
        paymentChart.setDrawHoleEnabled(true);
        paymentChart.setHoleColor(COLOR_BG);
        paymentChart.setHoleRadius(50f);
        paymentChart.setTransparentCircleRadius(55f);
        paymentChart.setTransparentCircleColor(COLOR_BG);
        paymentChart.setTransparentCircleAlpha(80);
        paymentChart.setRotationAngle(0);
        paymentChart.setRotationEnabled(true);
        paymentChart.setHighlightPerTapEnabled(true);
        paymentChart.animateY(1000);

        
        paymentChart.setDrawCenterText(true);
        paymentChart.setCenterTextColor(COLOR_TEXT);
        paymentChart.setCenterTextSize(12f);

        
        Legend legend = paymentChart.getLegend();
        legend.setEnabled(false); 
    }

    

    private void setupRecycler(View view) {
        RecyclerView topProductsRecycler = view.findViewById(R.id.topProductsRecycler);
        topProductAdapter = new TopProductAdapter();
        topProductsRecycler.setLayoutManager(new LinearLayoutManager(requireContext()));
        topProductsRecycler.setAdapter(topProductAdapter);
        topProductsRecycler.setHasFixedSize(false);
    }

    

    private void setupSwipeRefresh() {
        swipeRefresh.setColorSchemeResources(R.color.primary, R.color.secondary);
        swipeRefresh.setProgressBackgroundColorSchemeResource(R.color.bg_card);
        swipeRefresh.setOnRefreshListener(() -> viewModel.loadReports());
    }

    

    private void observeViewModel() {
        
        viewModel.getTodayRevenue().observe(getViewLifecycleOwner(), val ->
                todayRevenueText.setText(FormatUtils.formatCurrency(val)));

        viewModel.getTodayProfit().observe(getViewLifecycleOwner(), val ->
                todayProfitText.setText(FormatUtils.formatCurrency(val)));

        viewModel.getWeeklyRevenue().observe(getViewLifecycleOwner(), val ->
                weeklyRevenueText.setText(FormatUtils.formatCurrency(val)));

        viewModel.getWeeklyProfit().observe(getViewLifecycleOwner(), val ->
                weeklyProfitText.setText("Profit: " + FormatUtils.formatCurrency(val)));

        viewModel.getMonthlyRevenue().observe(getViewLifecycleOwner(), val ->
                monthlyRevenueText.setText(FormatUtils.formatCurrency(val)));

        viewModel.getMonthlyProfit().observe(getViewLifecycleOwner(), val ->
                monthlyProfitText.setText("Profit: " + FormatUtils.formatCurrency(val)));

        viewModel.getMonthlyOrders().observe(getViewLifecycleOwner(), val ->
                monthlyOrdersText.setText(String.valueOf(val)));

        viewModel.getProfitMargin().observe(getViewLifecycleOwner(), val ->
                profitMarginText.setText(String.format("%.1f%%", val)));

        
        viewModel.getDailyRevenueData().observe(getViewLifecycleOwner(), this::updateRevenueChart);

        
        viewModel.getDailyProfitData().observe(getViewLifecycleOwner(), this::updateProfitChart);

        
        viewModel.getPaymentBreakdown().observe(getViewLifecycleOwner(), this::updatePaymentChart);

        
        viewModel.getTopProducts().observe(getViewLifecycleOwner(), products ->
                topProductAdapter.setItems(products));

        
        viewModel.getIsLoading().observe(getViewLifecycleOwner(), loading ->
                swipeRefresh.setRefreshing(loading));
    }

    

    private void updateRevenueChart(List<ReportsViewModel.DailyData> data) {
        if (data == null || data.isEmpty()) {
            revenueChart.setNoDataText("No sales data available");
            revenueChart.setNoDataTextColor(COLOR_TEXT);
            return;
        }

        ArrayList<BarEntry> entries = new ArrayList<>();
        ArrayList<String> labels = new ArrayList<>();

        for (int i = 0; i < data.size(); i++) {
            entries.add(new BarEntry(i, (float) data.get(i).value));
            labels.add(data.get(i).label);
        }

        BarDataSet dataSet = new BarDataSet(entries, "Revenue (Rs)");
        dataSet.setColor(COLOR_PRIMARY);
        dataSet.setHighLightColor(Color.parseColor("#5DA0FF"));
        dataSet.setHighLightAlpha(180);
        dataSet.setValueTextColor(COLOR_TEXT);
        dataSet.setValueTextSize(9f);
        dataSet.setDrawValues(true);

        
        dataSet.setGradientColor(Color.parseColor("#264C7A"), COLOR_PRIMARY);

        BarData barData = new BarData(dataSet);
        barData.setBarWidth(0.6f);

        revenueChart.getXAxis().setValueFormatter(new IndexAxisValueFormatter(labels));
        revenueChart.setData(barData);
        revenueChart.invalidate();
    }

    private void updateProfitChart(List<ReportsViewModel.DailyData> data) {
        if (data == null || data.isEmpty()) {
            profitChart.setNoDataText("No profit data available");
            profitChart.setNoDataTextColor(COLOR_TEXT);
            return;
        }

        ArrayList<Entry> entries = new ArrayList<>();
        ArrayList<String> labels = new ArrayList<>();

        for (int i = 0; i < data.size(); i++) {
            entries.add(new Entry(i, (float) data.get(i).value));
            labels.add(data.get(i).label);
        }

        LineDataSet dataSet = new LineDataSet(entries, "Profit (Rs)");
        dataSet.setColor(COLOR_SECONDARY);
        dataSet.setCircleColor(COLOR_SECONDARY);
        dataSet.setCircleRadius(5f);
        dataSet.setCircleHoleColor(COLOR_BG);
        dataSet.setCircleHoleRadius(2.5f);
        dataSet.setLineWidth(2.5f);
        dataSet.setValueTextColor(COLOR_TEXT);
        dataSet.setValueTextSize(9f);
        dataSet.setDrawFilled(true);
        dataSet.setFillColor(COLOR_SECONDARY);
        dataSet.setFillAlpha(40);
        dataSet.setMode(LineDataSet.Mode.CUBIC_BEZIER);
        dataSet.setCubicIntensity(0.2f);
        dataSet.setDrawValues(true);

        LineData lineData = new LineData(dataSet);

        profitChart.getXAxis().setValueFormatter(new IndexAxisValueFormatter(labels));
        profitChart.setData(lineData);
        profitChart.invalidate();
    }

    private void updatePaymentChart(List<ReportsViewModel.PaymentBreakdown> data) {
        if (data == null || data.isEmpty()) {
            paymentChart.setCenterText("No Data");
            paymentChart.setNoDataText("No payment data available");
            paymentChart.setNoDataTextColor(COLOR_TEXT);
            return;
        }

        ArrayList<PieEntry> entries = new ArrayList<>();
        ArrayList<Integer> colors = new ArrayList<>();

        int totalCount = 0;
        for (ReportsViewModel.PaymentBreakdown item : data) {
            totalCount += item.count;
        }

        int[] pieColors = {COLOR_PRIMARY, COLOR_SECONDARY, COLOR_ACCENT, COLOR_INFO};

        for (int i = 0; i < data.size(); i++) {
            ReportsViewModel.PaymentBreakdown item = data.get(i);
            entries.add(new PieEntry(item.count, item.method));
            colors.add(pieColors[i % pieColors.length]);
        }

        PieDataSet dataSet = new PieDataSet(entries, "");
        dataSet.setColors(colors);
        dataSet.setSliceSpace(3f);
        dataSet.setSelectionShift(8f);
        dataSet.setValueTextColor(Color.WHITE);
        dataSet.setValueTextSize(11f);
        dataSet.setValueFormatter(new PercentFormatter(paymentChart));

        PieData pieData = new PieData(dataSet);
        paymentChart.setData(pieData);
        paymentChart.setCenterText(totalCount + "\nBills");
        paymentChart.invalidate();

        
        buildPaymentLegend(data, pieColors);
    }

    private void buildPaymentLegend(List<ReportsViewModel.PaymentBreakdown> data, int[] colors) {
        paymentLegend.removeAllViews();

        for (int i = 0; i < data.size(); i++) {
            ReportsViewModel.PaymentBreakdown item = data.get(i);

            LinearLayout row = new LinearLayout(requireContext());
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(android.view.Gravity.CENTER_VERTICAL);
            row.setPadding(0, 8, 0, 8);

            
            View dot = new View(requireContext());
            LinearLayout.LayoutParams dotParams = new LinearLayout.LayoutParams(12, 12);
            dotParams.setMarginEnd(12);
            dot.setLayoutParams(dotParams);
            dot.setBackgroundColor(colors[i % colors.length]);
            row.addView(dot);

            
            LinearLayout textCol = new LinearLayout(requireContext());
            textCol.setOrientation(LinearLayout.VERTICAL);

            TextView nameView = new TextView(requireContext());
            nameView.setText(item.method);
            nameView.setTextColor(getResources().getColor(R.color.text_primary, null));
            nameView.setTextSize(12);
            textCol.addView(nameView);

            TextView detailView = new TextView(requireContext());
            detailView.setText(item.count + " • " + FormatUtils.formatCurrency(item.revenue));
            detailView.setTextColor(getResources().getColor(R.color.text_tertiary, null));
            detailView.setTextSize(10);
            textCol.addView(detailView);

            row.addView(textCol);
            paymentLegend.addView(row);
        }
    }
}
