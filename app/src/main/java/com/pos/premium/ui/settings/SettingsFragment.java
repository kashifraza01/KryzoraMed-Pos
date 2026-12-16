package com.pos.premium.ui.settings;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.*;
import android.widget.*;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import com.google.android.material.materialswitch.MaterialSwitch;
import com.google.android.material.textfield.TextInputEditText;
import com.pos.premium.R;
import com.pos.premium.data.db.POSDatabase;
import com.pos.premium.data.model.Transaction;
import com.pos.premium.data.repository.POSRepository;
import com.pos.premium.printer.PrinterDialogHelper;
import com.pos.premium.ui.auth.LoginActivity;
import com.pos.premium.utils.*;
import java.io.File;
import java.util.*;

public class SettingsFragment extends Fragment {
    private SessionManager sessionManager;
    private ShopSettingsManager shopSettings;
    private DatabaseBackupManager backupManager;
    private ReportExporter reportExporter;
    private PrinterDialogHelper printerHelper;
    private TextView lastBackupInfo, logFileCount;
    private ImageView shopLogoPreview;

    private final ActivityResultLauncher<Intent> logoPickerLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
        if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null && result.getData().getData() != null) {
            if (shopSettings.saveLogo(result.getData().getData())) { loadLogoPreview(); Toast.makeText(requireContext(), "Logo updated", Toast.LENGTH_SHORT).show(); }
        }
    });

    public SettingsFragment() {}

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_settings, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        sessionManager = new SessionManager(requireContext());
        shopSettings = new ShopSettingsManager(requireContext());
        backupManager = new DatabaseBackupManager(requireContext());
        reportExporter = new ReportExporter(requireContext());
        printerHelper = new PrinterDialogHelper(requireActivity());

        TextView name = view.findViewById(R.id.settingsUserName);
        TextView role = view.findViewById(R.id.settingsUserRole);
        if (name != null) name.setText(sessionManager.getDisplayName());
        if (role != null) role.setText(sessionManager.getRole());

        shopLogoPreview = view.findViewById(R.id.shopLogoPreview);
        loadLogoPreview();
        TextInputEditText nameIn = view.findViewById(R.id.inputShopName);
        TextInputEditText addrIn = view.findViewById(R.id.inputShopAddress);
        TextInputEditText phoneIn = view.findViewById(R.id.inputShopPhone);
        MaterialSwitch sw = view.findViewById(R.id.switchPoweredBy);
        if (nameIn != null) nameIn.setText(shopSettings.getShopName());
        if (addrIn != null) addrIn.setText(shopSettings.getShopAddress());
        if (phoneIn != null) phoneIn.setText(shopSettings.getShopPhone());
        if (sw != null) sw.setChecked(shopSettings.isShowPoweredBy());

        View upBtn = view.findViewById(R.id.btnUploadLogo);
        if (upBtn != null) upBtn.setOnClickListener(v -> { Intent i = new Intent(Intent.ACTION_GET_CONTENT); i.setType("image/*"); logoPickerLauncher.launch(i); });

        View saveBtn = view.findViewById(R.id.btnSaveShopSettings);
        if (saveBtn != null) saveBtn.setOnClickListener(v -> {
            if (nameIn != null && nameIn.getText() != null) shopSettings.setShopName(nameIn.getText().toString().trim());
            if (addrIn != null && addrIn.getText() != null) shopSettings.setShopAddress(addrIn.getText().toString().trim());
            if (phoneIn != null && phoneIn.getText() != null) shopSettings.setShopPhone(phoneIn.getText().toString().trim());
            if (sw != null) shopSettings.setShowPoweredBy(sw.isChecked());
            Toast.makeText(requireContext(), "Store settings saved", Toast.LENGTH_SHORT).show();
        });

        View prSetup = view.findViewById(R.id.btnPrinterSetup);
        View prTest = view.findViewById(R.id.btnTestPrint);
        if (prSetup != null) prSetup.setOnClickListener(v -> printerHelper.showDialog());
        if (prTest != null) prTest.setOnClickListener(v -> printerHelper.printTestPage());

        lastBackupInfo = view.findViewById(R.id.lastBackupInfo);
        updateBackupInfo();
        View bBtn = view.findViewById(R.id.btnBackup);
        View rBtn = view.findViewById(R.id.btnRestore);
        if (bBtn != null) bBtn.setOnClickListener(v -> backupManager.backupDatabase(new DatabaseBackupManager.BackupCallback() {
            @Override public void onSuccess(String msg) { if (isAdded()) requireActivity().runOnUiThread(() -> { updateBackupInfo(); Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show(); }); }
            @Override public void onError(String e) { if (isAdded()) requireActivity().runOnUiThread(() -> Toast.makeText(requireContext(), e, Toast.LENGTH_SHORT).show()); }
        }));
        if (rBtn != null) rBtn.setOnClickListener(v -> showRestoreDialog());

        View csvBtn = view.findViewById(R.id.btnExportCSV);
        View pdfBtn = view.findViewById(R.id.btnExportReport);
        if (csvBtn != null) csvBtn.setOnClickListener(v -> exportData("CSV"));
        if (pdfBtn != null) pdfBtn.setOnClickListener(v -> exportData("PDF"));

        logFileCount = view.findViewById(R.id.logFileCount);
        updateLogInfo();
        View shLogs = view.findViewById(R.id.btnShareLogs);
        View clLogs = view.findViewById(R.id.btnClearLogs);
        if (shLogs != null) shLogs.setOnClickListener(v -> startActivity(Intent.createChooser(CrashLogger.createShareIntent(requireContext()), "Share Diagnostics")));
        if (clLogs != null) clLogs.setOnClickListener(v -> { CrashLogger.clearAllLogs(); updateLogInfo(); });

        View outBtn = view.findViewById(R.id.logoutButton);
        if (outBtn != null) outBtn.setOnClickListener(v -> new AlertDialog.Builder(requireContext()).setTitle("Sign Out").setMessage("End current shift?").setPositiveButton("Sign Out", (d, w) -> { sessionManager.logout(); restartApp(); }).setNegativeButton("Cancel", null).show());
    }

    private void loadLogoPreview() { if (shopLogoPreview != null && shopSettings.hasLogo() && shopSettings.getLogoBitmap() != null) shopLogoPreview.setImageBitmap(shopSettings.getLogoBitmap()); }
    private void updateBackupInfo() { if (lastBackupInfo != null) { List<File> b = backupManager.getAvailableBackups(); lastBackupInfo.setText(b.isEmpty() ? "No backups yet" : "Latest: " + DatabaseBackupManager.formatBackupName(b.get(0))); } }
    private void updateLogInfo() { if (logFileCount != null) logFileCount.setText(CrashLogger.getLogFiles().size() + " log files"); }

    private void showRestoreDialog() {
        List<File> backups = backupManager.getAvailableBackups();
        if (backups.isEmpty()) { Toast.makeText(requireContext(), "No backups found", Toast.LENGTH_SHORT).show(); return; }
        String[] labels = new String[backups.size()];
        for (int i = 0; i < backups.size(); i++) labels[i] = DatabaseBackupManager.formatBackupName(backups.get(i));
        new AlertDialog.Builder(requireContext()).setTitle("Select Backup").setItems(labels, (d, which) -> backupManager.restoreDatabase(backups.get(which), new DatabaseBackupManager.BackupCallback() {
            @Override public void onSuccess(String msg) { if (isAdded()) requireActivity().runOnUiThread(SettingsFragment.this::restartApp); }
            @Override public void onError(String e) { if (isAdded()) requireActivity().runOnUiThread(() -> Toast.makeText(requireContext(), e, Toast.LENGTH_SHORT).show()); }
        })).show();
    }

    private void exportData(String format) {
        POSDatabase.databaseWriteExecutor.execute(() -> {
            List<Transaction> txns = new POSRepository(requireContext()).getAllTransactionsSync();
            ReportExporter.ExportCallback cb = new ReportExporter.ExportCallback() {
                @Override public void onSuccess(File f, String msg) { if (isAdded()) requireActivity().runOnUiThread(() -> startActivity(Intent.createChooser(ReportExporter.createShareIntent(requireContext(), f, format), "Share Report"))); }
                @Override public void onError(String e) { if (isAdded()) requireActivity().runOnUiThread(() -> Toast.makeText(requireContext(), e, Toast.LENGTH_SHORT).show()); }
            };
            if ("CSV".equals(format)) reportExporter.exportCSV(txns, "Sales_Report", cb); else reportExporter.exportPDF(txns, "Sales_Report", cb);
        });
    }

    private void restartApp() {
        Intent i = new Intent(requireContext(), LoginActivity.class);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(i);
        requireActivity().finish();
    }
}