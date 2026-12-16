package com.pos.premium.printer;

import android.Manifest;
import android.app.Activity;
import android.bluetooth.BluetoothDevice;
import android.content.pm.PackageManager;
import android.os.Build;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.pos.premium.R;
import com.pos.premium.data.model.InvoiceData;

import java.util.List;

public class PrinterDialogHelper {

    private static final int PERMISSION_REQUEST_CODE = 2001;

    private final Activity activity;
    private final BluetoothPrinterService printerService;

    private AlertDialog dialog;
    private BluetoothDeviceAdapter pairedAdapter;
    private BluetoothDeviceAdapter discoveredAdapter;

    
    private View statusDot;
    private TextView statusText;
    private TextView nameText;
    private MaterialButton disconnectBtn;
    private MaterialButton discoverBtn;
    private MaterialButton testPrintBtn;
    private LinearProgressIndicator progressBar;
    private TextView discoveredTitle;
    private RecyclerView discoveredRecycler;

    public PrinterDialogHelper(Activity activity) {
        this.activity = activity;
        this.printerService = BluetoothPrinterService.getInstance(activity);
    }

    
    public void showDialog() {
        
        if (!printerService.isBluetoothAvailable()) {
            Toast.makeText(activity, "Bluetooth not available on this device", Toast.LENGTH_LONG).show();
            return;
        }

        
        if (!checkAndRequestPermissions()) {
            return;
        }

        if (!printerService.isBluetoothEnabled()) {
            Toast.makeText(activity, "Please enable Bluetooth in settings", Toast.LENGTH_LONG).show();
            return;
        }

        
        View dialogView = LayoutInflater.from(activity)
                .inflate(R.layout.dialog_printer, null);

        bindViews(dialogView);
        setupAdapters(dialogView);
        updateConnectionStatus();
        loadPairedDevices();
        setupListeners();

        dialog = new MaterialAlertDialogBuilder(activity,
                com.google.android.material.R.style.ThemeOverlay_Material3_MaterialAlertDialog)
                .setTitle("🖨️ Printer Setup")
                .setView(dialogView)
                .setOnDismissListener(d -> printerService.stopDiscovery())
                .create();

        dialog.show();
    }

    
    public void printInvoice(InvoiceData invoice) {
        if (printerService.isConnected()) {
            
            doPrint(invoice);
        } else {
            
            String lastPrinter = printerService.getLastPrinterName();
            Toast.makeText(activity, "Connecting to " + lastPrinter + "...", Toast.LENGTH_SHORT).show();

            printerService.reconnectLastPrinter(new BluetoothPrinterService.ConnectionCallback() {
                @Override
                public void onConnected(String deviceName) {
                    Toast.makeText(activity, "Connected to " + deviceName, Toast.LENGTH_SHORT).show();
                    doPrint(invoice);
                }

                @Override
                public void onDisconnected() {
                    Toast.makeText(activity, "Printer disconnected", Toast.LENGTH_SHORT).show();
                }

                @Override
                public void onError(String message) {
                    
                    Toast.makeText(activity, "Could not connect: " + message + "\nPlease select a printer.", Toast.LENGTH_LONG).show();
                    showDialog();
                }
            });
        }
    }

    
    public void printTestPage() {
        if (printerService.isConnected()) {
            printerService.printTestPage(new BluetoothPrinterService.PrintCallback() {
                @Override
                public void onSuccess() {
                    Toast.makeText(activity, "✓ Test page printed!", Toast.LENGTH_SHORT).show();
                }

                @Override
                public void onError(String message) {
                    Toast.makeText(activity, "Test print failed: " + message, Toast.LENGTH_LONG).show();
                }
            });
        } else {
            Toast.makeText(activity, "Connect to a printer first", Toast.LENGTH_SHORT).show();
        }
    }

    private void doPrint(InvoiceData invoice) {
        printerService.printInvoice(invoice, new BluetoothPrinterService.PrintCallback() {
            @Override
            public void onSuccess() {
                Toast.makeText(activity, "✓ Invoice printed successfully!", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onError(String message) {
                Toast.makeText(activity, "Print failed: " + message, Toast.LENGTH_LONG).show();
            }
        });
    }

    

    private void bindViews(View dialogView) {
        statusDot = dialogView.findViewById(R.id.printerStatusDot);
        statusText = dialogView.findViewById(R.id.printerStatusText);
        nameText = dialogView.findViewById(R.id.printerNameText);
        disconnectBtn = dialogView.findViewById(R.id.btnDisconnect);
        discoverBtn = dialogView.findViewById(R.id.btnDiscoverDevices);
        testPrintBtn = dialogView.findViewById(R.id.btnTestPrint);
        progressBar = dialogView.findViewById(R.id.discoveryProgress);
        discoveredTitle = dialogView.findViewById(R.id.discoveredTitle);
        discoveredRecycler = dialogView.findViewById(R.id.discoveredDevicesRecycler);
    }

    private void setupAdapters(View dialogView) {
        
        pairedAdapter = new BluetoothDeviceAdapter(this::connectToDevice);
        RecyclerView pairedRecycler = dialogView.findViewById(R.id.pairedDevicesRecycler);
        pairedRecycler.setLayoutManager(new LinearLayoutManager(activity));
        pairedRecycler.setAdapter(pairedAdapter);

        
        discoveredAdapter = new BluetoothDeviceAdapter(this::connectToDevice);
        discoveredRecycler.setLayoutManager(new LinearLayoutManager(activity));
        discoveredRecycler.setAdapter(discoveredAdapter);
    }

    private void setupListeners() {
        discoverBtn.setOnClickListener(v -> startDiscovery());

        testPrintBtn.setOnClickListener(v -> {
            if (printerService.isConnected()) {
                printerService.printTestPage(new BluetoothPrinterService.PrintCallback() {
                    @Override
                    public void onSuccess() {
                        Toast.makeText(activity, "✓ Test page printed!", Toast.LENGTH_SHORT).show();
                    }

                    @Override
                    public void onError(String message) {
                        Toast.makeText(activity, "Test print failed: " + message, Toast.LENGTH_LONG).show();
                    }
                });
            } else {
                Toast.makeText(activity, "Connect to a printer first", Toast.LENGTH_SHORT).show();
            }
        });

        disconnectBtn.setOnClickListener(v -> {
            printerService.disconnect(new BluetoothPrinterService.ConnectionCallback() {
                @Override
                public void onConnected(String deviceName) {}

                @Override
                public void onDisconnected() {
                    updateConnectionStatus();
                    Toast.makeText(activity, "Printer disconnected", Toast.LENGTH_SHORT).show();
                }

                @Override
                public void onError(String message) {
                    Toast.makeText(activity, message, Toast.LENGTH_SHORT).show();
                }
            });
        });

        View closeBtn = dialog != null ? null : null;
        
    }

    private void loadPairedDevices() {
        List<BluetoothDevice> paired = printerService.getPairedDevices();
        pairedAdapter.setDevices(paired);
    }

    

    private void startDiscovery() {
        discoveredAdapter.clear();
        discoveredTitle.setVisibility(View.VISIBLE);
        discoveredRecycler.setVisibility(View.VISIBLE);
        progressBar.setVisibility(View.VISIBLE);
        discoverBtn.setEnabled(false);
        discoverBtn.setText("Scanning...");

        printerService.discoverDevices(new BluetoothPrinterService.DiscoveryCallback() {
            @Override
            public void onDeviceFound(BluetoothDevice device) {
                discoveredAdapter.addDevice(device);
            }

            @Override
            public void onDiscoveryStarted() {
                
            }

            @Override
            public void onDiscoveryFinished(List<BluetoothDevice> devices) {
                progressBar.setVisibility(View.GONE);
                discoverBtn.setEnabled(true);
                discoverBtn.setText("🔍  Scan for New Devices");

                if (devices.isEmpty()) {
                    Toast.makeText(activity, "No new devices found", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onError(String message) {
                progressBar.setVisibility(View.GONE);
                discoverBtn.setEnabled(true);
                discoverBtn.setText("🔍  Scan for New Devices");
                Toast.makeText(activity, message, Toast.LENGTH_LONG).show();
            }
        });
    }

    

    private void connectToDevice(BluetoothDevice device) {
        String deviceName;
        try {
            deviceName = device.getName() != null ? device.getName() : device.getAddress();
        } catch (SecurityException e) {
            deviceName = device.getAddress();
        }

        statusText.setText("Connecting...");
        nameText.setText(deviceName);
        statusDot.setBackgroundTintList(ContextCompat.getColorStateList(activity, R.color.warning));

        Toast.makeText(activity, "Connecting to " + deviceName + "...", Toast.LENGTH_SHORT).show();

        printerService.connect(device, new BluetoothPrinterService.ConnectionCallback() {
            @Override
            public void onConnected(String name) {
                updateConnectionStatus();
                Toast.makeText(activity, "✓ Connected to " + name, Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onDisconnected() {
                updateConnectionStatus();
            }

            @Override
            public void onError(String message) {
                updateConnectionStatus();
                Toast.makeText(activity, "Connection failed: " + message, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void updateConnectionStatus() {
        if (printerService.isConnected()) {
            statusDot.setBackgroundTintList(ContextCompat.getColorStateList(activity, R.color.success));
            statusText.setText("Connected");
            nameText.setText(printerService.getConnectedDeviceName());
            disconnectBtn.setVisibility(View.VISIBLE);
            testPrintBtn.setEnabled(true);
        } else {
            statusDot.setBackgroundTintList(ContextCompat.getColorStateList(activity, R.color.error));
            statusText.setText("Not Connected");
            nameText.setText("Tap a device below to connect");
            disconnectBtn.setVisibility(View.GONE);
            testPrintBtn.setEnabled(false);
        }
    }

    

    private boolean checkAndRequestPermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            
            if (ContextCompat.checkSelfPermission(activity, Manifest.permission.BLUETOOTH_CONNECT)
                    != PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(activity, Manifest.permission.BLUETOOTH_SCAN)
                    != PackageManager.PERMISSION_GRANTED) {

                ActivityCompat.requestPermissions(activity,
                        new String[]{
                                Manifest.permission.BLUETOOTH_CONNECT,
                                Manifest.permission.BLUETOOTH_SCAN
                        },
                        PERMISSION_REQUEST_CODE);
                return false;
            }
        } else {
            
            if (ContextCompat.checkSelfPermission(activity, Manifest.permission.ACCESS_FINE_LOCATION)
                    != PackageManager.PERMISSION_GRANTED) {

                ActivityCompat.requestPermissions(activity,
                        new String[]{
                                Manifest.permission.ACCESS_FINE_LOCATION,
                                Manifest.permission.BLUETOOTH,
                                Manifest.permission.BLUETOOTH_ADMIN
                        },
                        PERMISSION_REQUEST_CODE);
                return false;
            }
        }
        return true;
    }

    
    public static int getPermissionRequestCode() {
        return PERMISSION_REQUEST_CODE;
    }
}
