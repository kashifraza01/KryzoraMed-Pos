package com.pos.premium.utils;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;

import androidx.core.content.FileProvider;

import com.pos.premium.data.model.Transaction;
import com.pos.premium.data.repository.POSRepository;

import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ReportExporter {

    private final Context context;
    private final ShopSettingsManager shopSettings;

    public interface ExportCallback {
        void onSuccess(File file, String message);
        void onError(String error);
    }

    public ReportExporter(Context context) {
        this.context = context.getApplicationContext();
        this.shopSettings = new ShopSettingsManager(context);
    }

    

    
    public void exportCSV(List<Transaction> transactions, String reportName, ExportCallback callback) {
        try {
            File reportDir = getReportDirectory();
            if (reportDir == null) {
                callback.onError("Cannot access storage directory");
                return;
            }

            String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date());
            String filename = reportName + "_" + timestamp + ".csv";
            File csvFile = new File(reportDir, filename);

            try (PrintWriter pw = new PrintWriter(new FileWriter(csvFile))) {
                writeCsv(pw, transactions);
            }

            callback.onSuccess(csvFile, "CSV exported: " + filename);

        } catch (Exception e) {
            CrashLogger.logError("ReportExporter", "CSV export failed", e);
            callback.onError("CSV export failed: " + e.getMessage());
        }
    }

    

    
    public void exportPDF(List<Transaction> transactions, String reportName, ExportCallback callback) {
        try {
            File reportDir = getReportDirectory();
            if (reportDir == null) {
                callback.onError("Cannot access storage directory");
                return;
            }

            String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date());
            String filename = reportName + "_" + timestamp + ".txt";
            File pdfFile = new File(reportDir, filename);

            try (PrintWriter pw = new PrintWriter(new FileWriter(pdfFile))) {
                writeReport(pw, transactions);
            }

            callback.onSuccess(pdfFile, "Report exported: " + filename);

        } catch (Exception e) {
            CrashLogger.logError("ReportExporter", "Report export failed", e);
            callback.onError("Report export failed: " + e.getMessage());
        }
    }

    

    
    public String buildCsvText(List<Transaction> transactions) {
        StringWriter sw = new StringWriter();
        try (PrintWriter pw = new PrintWriter(sw)) {
            writeCsv(pw, transactions);
        }
        return sw.toString();
    }

    
    public String buildReportText(List<Transaction> transactions) {
        StringWriter sw = new StringWriter();
        try (PrintWriter pw = new PrintWriter(sw)) {
            writeReport(pw, transactions);
        }
        return sw.toString();
    }

    private void writeCsv(PrintWriter pw, List<Transaction> transactions) {
        pw.println("\"" + shopSettings.getShopName() + " — Sales Report\"");
        pw.println("\"Generated: "
                + FormatUtils.formatDateTime(System.currentTimeMillis()) + "\"");
        pw.println();

        pw.println("\"Transaction ID\",\"Date\",\"Items\",\"Subtotal\",\"Discount\",\"Tax\","
                + "\"Total\",\"Profit\",\"Payment Method\",\"Wallet TID\","
                + "\"Cashier\",\"Patient\",\"Status\"");

        double totalRevenue = 0, totalProfit = 0, totalDiscount = 0;
        for (Transaction txn : transactions) {
            pw.printf("\"%s\",\"%s\",%d,%.2f,%.2f,%.2f,%.2f,%.2f,\"%s\",\"%s\",\"%s\",\"%s\",\"%s\"%n",
                    safeStr(txn.getTransactionId()),
                    FormatUtils.formatDateTime(txn.getCreatedAt()),
                    txn.getItemCount(),
                    txn.getSubtotal(),
                    txn.getDiscountAmount(),
                    txn.getTaxAmount(),
                    txn.getTotalAmount(),
                    txn.getProfitAmount(),
                    safeStr(txn.getPaymentMethod()),
                    safeStr(txn.getWalletTid()),
                    safeStr(txn.getCashierName()),
                    safeStr(txn.getPatientName()),
                    safeStr(txn.getStatus()));
            totalRevenue += txn.getTotalAmount();
            totalProfit  += txn.getProfitAmount();
            totalDiscount += txn.getDiscountAmount();
        }

        pw.println();
        pw.printf("\"TOTALS\",\"\",%d,%.2f,%.2f,%.2f,%.2f,%.2f,,,,,%n",
                transactions.size(), totalRevenue, totalDiscount, 0.0, totalRevenue, totalProfit);

        if (shopSettings.isShowPoweredBy()) {
            pw.println();
            pw.println("\"" + shopSettings.getPoweredByLine() + "\"");
        }
    }

    private void writeReport(PrintWriter pw, List<Transaction> transactions) {
        String divider = "═".repeat(60);
        String thinDivider = "─".repeat(60);

        pw.println(divider);
        pw.println(centerText(shopSettings.getShopName(), 60));
        pw.println(centerText(shopSettings.getShopAddress(), 60));
        pw.println(centerText("Tel: " + shopSettings.getShopPhone(), 60));
        pw.println(divider);
        pw.println();
        pw.println(centerText("SALES REPORT", 60));
        pw.println(centerText("Generated: "
                + FormatUtils.formatDateTime(System.currentTimeMillis()), 60));
        pw.println();
        pw.println(thinDivider);

        pw.printf("%-14s %-10s %5s %10s %10s%n",
                "TXN ID", "DATE", "ITEMS", "TOTAL", "PROFIT");
        pw.println(thinDivider);

        double totalRevenue = 0, totalProfit = 0, totalDiscount = 0, totalTax = 0;
        int totalOrders = transactions.size();
        for (Transaction txn : transactions) {
            pw.printf("%-14s %-10s %5d %10s %10s%n",
                    truncate(safeStr(txn.getTransactionId()), 14),
                    FormatUtils.formatDate(txn.getCreatedAt()),
                    txn.getItemCount(),
                    FormatUtils.formatCurrency(txn.getTotalAmount()),
                    FormatUtils.formatCurrency(txn.getProfitAmount()));
            totalRevenue += txn.getTotalAmount();
            totalProfit  += txn.getProfitAmount();
            totalDiscount += txn.getDiscountAmount();
            totalTax += txn.getTaxAmount();
        }

        pw.println(thinDivider);
        pw.println();
        pw.println("  SUMMARY");
        pw.println(thinDivider);
        pw.printf("  Total Orders:     %d%n", totalOrders);
        pw.printf("  Total Revenue:    %s%n", FormatUtils.formatCurrency(totalRevenue));
        pw.printf("  Total Profit:     %s%n", FormatUtils.formatCurrency(totalProfit));
        pw.printf("  Total Discount:   %s%n", FormatUtils.formatCurrency(totalDiscount));
        pw.printf("  Total Tax:        %s%n", FormatUtils.formatCurrency(totalTax));
        if (totalRevenue > 0) {
            pw.printf("  Profit Margin:    %.1f%%%n", (totalProfit / totalRevenue) * 100);
        }
        pw.println(thinDivider);

        pw.println();
        pw.println("  PAYMENT BREAKDOWN");
        pw.println(thinDivider);
        int cashCount = 0, easypaisaCount = 0, jazzcashCount = 0;
        for (Transaction txn : transactions) {
            String method = safeStr(txn.getPaymentMethod()).toUpperCase();
            if ("CASH".equals(method)) cashCount++;
            else if ("EASYPAISA".equals(method)) easypaisaCount++;
            else if ("JAZZCASH".equals(method)) jazzcashCount++;
        }
        pw.printf("  Cash:       %d transactions%n", cashCount);
        pw.printf("  Easypaisa:  %d transactions%n", easypaisaCount);
        pw.printf("  JazzCash:   %d transactions%n", jazzcashCount);

        pw.println();
        pw.println(divider);
        if (shopSettings.isShowPoweredBy()) {
            pw.println(centerText(shopSettings.getPoweredByLine(), 60));
        }
        if (shopSettings.getShopLicense() != null
                && !shopSettings.getShopLicense().isEmpty()) {
            pw.println(centerText("License: " + shopSettings.getShopLicense(), 60));
        }
        pw.println(divider);
    }

    

    
    public static Intent createShareIntent(Context context, File file, String mimeType) {
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType(mimeType);
        shareIntent.putExtra(Intent.EXTRA_SUBJECT, "KryzoraMedPOS Report — " + file.getName());

        
        Uri uri = FileProvider.getUriForFile(context,
                context.getPackageName() + ".fileprovider", file);
        shareIntent.putExtra(Intent.EXTRA_STREAM, uri);
        shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

        return Intent.createChooser(shareIntent, "Share Report via");
    }

    

    
    public List<File> getExportedReports() {
        List<File> reports = new ArrayList<>();
        File reportDir = getReportDirectory();
        if (reportDir != null && reportDir.exists()) {
            File[] files = reportDir.listFiles();
            if (files != null) {
                java.util.Arrays.sort(files, (a, b) ->
                        Long.compare(b.lastModified(), a.lastModified()));
                for (File f : files) reports.add(f);
            }
        }
        return reports;
    }

    private File getReportDirectory() {
        return KryzoraStorage.getSubdir(context, KryzoraStorage.DIR_REPORTS);
    }

    

    private String safeStr(String s) {
        return s != null ? s.replace("\"", "'") : "";
    }

    private String truncate(String s, int maxLen) {
        return s.length() > maxLen ? s.substring(0, maxLen - 1) + "…" : s;
    }

    private String centerText(String text, int width) {
        if (text.length() >= width) return text;
        int padding = (width - text.length()) / 2;
        return " ".repeat(padding) + text;
    }
}
