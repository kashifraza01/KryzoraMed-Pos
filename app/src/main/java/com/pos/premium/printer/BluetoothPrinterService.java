package com.pos.premium.printer;

import android.Manifest;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothSocket;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import androidx.core.content.ContextCompat;

import com.pos.premium.data.model.InvoiceData;

import java.io.IOException;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import android.annotation.SuppressLint;

@SuppressLint("MissingPermission")
public class BluetoothPrinterService {

    private static final String TAG = "BThermalPrinter";

    
    private static final UUID SPP_UUID = UUID.fromString("00001101-0000-1000-8000-00805F9B34FB");

    
    private static final int CONNECT_TIMEOUT_MS = 8000;
    private static final int WRITE_CHUNK_SIZE = 1024; 
    private static final int WRITE_CHUNK_DELAY_MS = 50; 
    private static final int MAX_RETRY_COUNT = 2;

    
    private static final String PREFS_NAME = "bluetooth_printer_prefs";
    private static final String KEY_LAST_DEVICE_ADDRESS = "last_printer_address";
    private static final String KEY_LAST_DEVICE_NAME = "last_printer_name";

    
    private static BluetoothPrinterService instance;

    private final Context context;
    private final BluetoothAdapter bluetoothAdapter;
    private final ExecutorService executor;
    private final Handler mainHandler;
    private final SharedPreferences prefs;

    private BluetoothSocket socket;
    private OutputStream outputStream;
    private BluetoothDevice connectedDevice;
    private boolean isConnected = false;

    
    private final List<BluetoothDevice> discoveredDevices = new ArrayList<>();
    private DiscoveryCallback discoveryCallback;
    private boolean isDiscovering = false;

    

    public interface PrintCallback {
        void onSuccess();
        void onError(String message);
    }

    public interface ConnectionCallback {
        void onConnected(String deviceName);
        void onDisconnected();
        void onError(String message);
    }

    public interface DiscoveryCallback {
        void onDeviceFound(BluetoothDevice device);
        void onDiscoveryStarted();
        void onDiscoveryFinished(List<BluetoothDevice> devices);
        void onError(String message);
    }

    

    public static synchronized BluetoothPrinterService getInstance(Context context) {
        if (instance == null) {
            instance = new BluetoothPrinterService(context.getApplicationContext());
        }
        return instance;
    }

    private BluetoothPrinterService(Context context) {
        this.context = context;
        this.bluetoothAdapter = BluetoothAdapter.getDefaultAdapter();
        this.executor = Executors.newSingleThreadExecutor();
        this.mainHandler = new Handler(Looper.getMainLooper());
        this.prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    

    
    public boolean isBluetoothAvailable() {
        return bluetoothAdapter != null;
    }

    
    public boolean isBluetoothEnabled() {
        return bluetoothAdapter != null && bluetoothAdapter.isEnabled();
    }

    
    public boolean hasPermissions() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            return ContextCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH_CONNECT)
                    == PackageManager.PERMISSION_GRANTED &&
                   ContextCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH_SCAN)
                    == PackageManager.PERMISSION_GRANTED;
        } else {
            return ContextCompat.checkSelfPermission(context, Manifest.permission.BLUETOOTH)
                    == PackageManager.PERMISSION_GRANTED &&
                   ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)
                    == PackageManager.PERMISSION_GRANTED;
        }
    }

    
    public boolean isConnected() {
        return isConnected && socket != null && socket.isConnected();
    }

    
    public String getConnectedDeviceName() {
        if (connectedDevice == null) return null;
        try {
            return connectedDevice.getName();
        } catch (SecurityException e) {
            return connectedDevice.getAddress();
        }
    }

    
    public String getLastPrinterAddress() {
        return prefs.getString(KEY_LAST_DEVICE_ADDRESS, null);
    }

    
    public String getLastPrinterName() {
        return prefs.getString(KEY_LAST_DEVICE_NAME, "Unknown");
    }

    

    
    public List<BluetoothDevice> getPairedDevices() {
        List<BluetoothDevice> paired = new ArrayList<>();
        if (bluetoothAdapter == null || !hasPermissions()) return paired;

        try {
            Set<BluetoothDevice> bondedDevices = bluetoothAdapter.getBondedDevices();
            if (bondedDevices != null) {
                paired.addAll(bondedDevices);
            }
        } catch (SecurityException e) {
            Log.e(TAG, "Permission denied getting paired devices", e);
        }
        return paired;
    }

    
    public void discoverDevices(DiscoveryCallback callback) {
        this.discoveryCallback = callback;
        discoveredDevices.clear();

        if (!isBluetoothAvailable()) {
            callback.onError("Bluetooth is not available on this device");
            return;
        }
        if (!isBluetoothEnabled()) {
            callback.onError("Please enable Bluetooth");
            return;
        }
        if (!hasPermissions()) {
            callback.onError("Bluetooth permissions required");
            return;
        }

        try {
            
            IntentFilter filter = new IntentFilter();
            filter.addAction(BluetoothDevice.ACTION_FOUND);
            filter.addAction(BluetoothAdapter.ACTION_DISCOVERY_FINISHED);
            context.registerReceiver(discoveryReceiver, filter);

            
            if (bluetoothAdapter.isDiscovering()) {
                bluetoothAdapter.cancelDiscovery();
            }
            isDiscovering = true;
            bluetoothAdapter.startDiscovery();

            callback.onDiscoveryStarted();
            Log.d(TAG, "Device discovery started");

        } catch (SecurityException e) {
            callback.onError("Permission denied: " + e.getMessage());
        }
    }

    
    public void stopDiscovery() {
        if (bluetoothAdapter != null && isDiscovering) {
            try {
                bluetoothAdapter.cancelDiscovery();
                context.unregisterReceiver(discoveryReceiver);
            } catch (Exception e) {
                Log.w(TAG, "Error stopping discovery", e);
            }
            isDiscovering = false;
        }
    }

    
    private final BroadcastReceiver discoveryReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context ctx, Intent intent) {
            String action = intent.getAction();

            if (BluetoothDevice.ACTION_FOUND.equals(action)) {
                BluetoothDevice device = intent.getParcelableExtra(BluetoothDevice.EXTRA_DEVICE);
                if (device != null && !discoveredDevices.contains(device)) {
                    discoveredDevices.add(device);
                    if (discoveryCallback != null) {
                        mainHandler.post(() -> discoveryCallback.onDeviceFound(device));
                    }
                    try {
                        Log.d(TAG, "Found: " + device.getName() + " [" + device.getAddress() + "]");
                    } catch (SecurityException ignored) {}
                }
            } else if (BluetoothAdapter.ACTION_DISCOVERY_FINISHED.equals(action)) {
                isDiscovering = false;
                try {
                    context.unregisterReceiver(discoveryReceiver);
                } catch (Exception ignored) {}

                if (discoveryCallback != null) {
                    mainHandler.post(() -> discoveryCallback.onDiscoveryFinished(discoveredDevices));
                }
                Log.d(TAG, "Discovery finished. Found " + discoveredDevices.size() + " devices");
            }
        }
    };

    

    
    public void connect(BluetoothDevice device, ConnectionCallback callback) {
        executor.execute(() -> {
            try {
                
                if (bluetoothAdapter.isDiscovering()) {
                    bluetoothAdapter.cancelDiscovery();
                }

                
                disconnectInternal();

                Log.d(TAG, "Connecting to: " + device.getAddress());

                
                BluetoothSocket newSocket = null;
                int attempts = 0;
                Exception lastError = null;

                while (attempts <= MAX_RETRY_COUNT && newSocket == null) {
                    try {
                        if (attempts == 0) {
                            
                            newSocket = device.createRfcommSocketToServiceRecord(SPP_UUID);
                        } else {
                            
                            Log.d(TAG, "Retry attempt " + attempts + " with fallback method");
                            newSocket = (BluetoothSocket) device.getClass()
                                    .getMethod("createRfcommSocket", int.class)
                                    .invoke(device, 1);
                        }

                        if (newSocket != null) {
                            newSocket.connect();
                        }
                    } catch (Exception e) {
                        lastError = e;
                        Log.w(TAG, "Connection attempt " + (attempts + 1) + " failed: " + e.getMessage());
                        if (newSocket != null) {
                            try { newSocket.close(); } catch (IOException ignored) {}
                            newSocket = null;
                        }
                    }
                    attempts++;
                }

                if (newSocket == null || !newSocket.isConnected()) {
                    String errorMsg = lastError != null ? lastError.getMessage() : "Connection failed";
                    mainHandler.post(() -> callback.onError("Could not connect: " + errorMsg));
                    return;
                }

                
                socket = newSocket;
                outputStream = socket.getOutputStream();
                connectedDevice = device;
                isConnected = true;

                
                String deviceName;
                try {
                    deviceName = device.getName() != null ? device.getName() : device.getAddress();
                } catch (SecurityException e) {
                    deviceName = device.getAddress();
                }
                prefs.edit()
                        .putString(KEY_LAST_DEVICE_ADDRESS, device.getAddress())
                        .putString(KEY_LAST_DEVICE_NAME, deviceName)
                        .apply();

                final String name = deviceName;
                mainHandler.post(() -> callback.onConnected(name));
                Log.d(TAG, "Connected to: " + name);

            } catch (SecurityException e) {
                mainHandler.post(() -> callback.onError("Permission denied: " + e.getMessage()));
            } catch (Exception e) {
                mainHandler.post(() -> callback.onError("Error: " + e.getMessage()));
                Log.e(TAG, "Connection error", e);
            }
        });
    }

    
    public void reconnectLastPrinter(ConnectionCallback callback) {
        String address = getLastPrinterAddress();
        if (address == null) {
            callback.onError("No previous printer saved");
            return;
        }

        if (!isBluetoothEnabled()) {
            callback.onError("Please enable Bluetooth");
            return;
        }

        try {
            BluetoothDevice device = bluetoothAdapter.getRemoteDevice(address);
            connect(device, callback);
        } catch (Exception e) {
            callback.onError("Could not find last printer: " + e.getMessage());
        }
    }

    
    public void disconnect(ConnectionCallback callback) {
        executor.execute(() -> {
            disconnectInternal();
            mainHandler.post(() -> {
                if (callback != null) callback.onDisconnected();
            });
        });
    }

    private void disconnectInternal() {
        try {
            if (outputStream != null) {
                outputStream.flush();
                outputStream.close();
            }
        } catch (IOException ignored) {}

        try {
            if (socket != null) {
                socket.close();
            }
        } catch (IOException ignored) {}

        outputStream = null;
        socket = null;
        connectedDevice = null;
        isConnected = false;
        Log.d(TAG, "Disconnected");
    }

    

    
    public void printRaw(byte[] data, PrintCallback callback) {
        if (!isConnected()) {
            mainHandler.post(() -> callback.onError("Printer not connected"));
            return;
        }

        executor.execute(() -> {
            try {
                
                int offset = 0;
                while (offset < data.length) {
                    int chunkSize = Math.min(WRITE_CHUNK_SIZE, data.length - offset);
                    outputStream.write(data, offset, chunkSize);
                    outputStream.flush();
                    offset += chunkSize;

                    
                    if (offset < data.length) {
                        Thread.sleep(WRITE_CHUNK_DELAY_MS);
                    }
                }

                Log.d(TAG, "Print job sent: " + data.length + " bytes");
                mainHandler.post(callback::onSuccess);

            } catch (IOException e) {
                Log.e(TAG, "Print I/O error", e);
                
                isConnected = false;
                mainHandler.post(() -> callback.onError("Print failed: " + e.getMessage()));
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                mainHandler.post(() -> callback.onError("Print interrupted"));
            }
        });
    }

    
    public void printInvoice(InvoiceData invoice, PrintCallback callback) {
        if (!isConnected()) {
            mainHandler.post(() -> callback.onError("Printer not connected. Please connect first."));
            return;
        }

        try {
            byte[] data = EscPosHelper.buildInvoiceBytes(invoice);
            printRaw(data, callback);
        } catch (Exception e) {
            mainHandler.post(() -> callback.onError("Failed to build invoice: " + e.getMessage()));
        }
    }

    
    public void printTestPage(PrintCallback callback) {
        if (!isConnected()) {
            mainHandler.post(() -> callback.onError("Printer not connected"));
            return;
        }

        EscPosHelper esc = new EscPosHelper();
        esc.init()
           .emptyLine()
           .doubleSizeLine("KryzoraMedPOS")
           .centerLine("Printer Test Page")
           .divider()
           .twoColumnLine("Status:", "OK")
           .twoColumnLine("Connection:", "Bluetooth SPP")
           .twoColumnLine("Paper Width:", "80mm (48 cols)")
           .dottedLine()
           .threeColumnLine("Item Name", "Qty", "Amount")
           .dottedLine()
           .threeColumnLine("Paracetamol 500mg", "3", "$17.97")
           .line("  @$5.99  B:PCM-2026-A1")
           .threeColumnLine("Amoxicillin 500mg", "1", "$15.99")
           .line("  @$15.99  B:AMX-2026-E5")
           .dottedLine()
           .twoColumnLine("Subtotal:", "$33.96")
           .twoColumnLine("Tax (5%):", "$1.70")
           .divider()
           .setBold(true)
           .twoColumnLine("TOTAL:", "$35.66")
           .setBold(false)
           .divider()
           .emptyLine()
           .boldCenterLine("Printer is working!")
           .centerLine("Ready for billing.")
           .emptyLine()
           .feedAndCut();

        printRaw(esc.getBytes(), callback);
    }

    
    public void destroy() {
        stopDiscovery();
        disconnectInternal();
        executor.shutdown();
        instance = null;
    }
}
