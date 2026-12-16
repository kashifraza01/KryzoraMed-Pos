package com.pos.premium.utils;

import android.content.Context;
import android.util.Log;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

public final class ReceiptArchive {

    private static final String TAG = "ReceiptArchive";
    public static final String FOLDER_NAME = "KryzoraMedPos";

    private ReceiptArchive() {}

    
    public static File save(Context context, String transactionId, String content) {
        if (transactionId == null || transactionId.trim().isEmpty()) return null;
        File dir = getReceiptsDir(context);
        if (dir == null) return null;

        File file = new File(dir, sanitize(transactionId) + ".txt");
        try (FileOutputStream fos = new FileOutputStream(file);
             OutputStreamWriter writer = new OutputStreamWriter(fos, StandardCharsets.UTF_8)) {
            writer.write(content != null ? content : "");
            writer.flush();
            Log.i(TAG, "Receipt saved: " + file.getAbsolutePath());
            return file;
        } catch (IOException e) {
            Log.e(TAG, "Failed to save receipt for " + transactionId, e);
            return null;
        }
    }

    
    public static String load(Context context, String transactionId) {
        File file = getReceiptFile(context, transactionId);
        if (file == null || !file.exists()) return null;
        try {
            byte[] bytes = Files.readAllBytes(file.toPath());
            return new String(bytes, StandardCharsets.UTF_8);
        } catch (IOException e) {
            Log.e(TAG, "Failed to load receipt for " + transactionId, e);
            return null;
        }
    }

    
    public static File getReceiptFile(Context context, String transactionId) {
        if (transactionId == null) return null;
        File dir = getReceiptsDir(context);
        if (dir == null) return null;
        return new File(dir, sanitize(transactionId) + ".txt");
    }

    
    public static File getReceiptsDir(Context context) {
        return KryzoraStorage.getSubdir(context, KryzoraStorage.DIR_RECEIPTS);
    }

    private static String sanitize(String name) {
        return name.replaceAll("[^A-Za-z0-9._-]", "_");
    }
}
