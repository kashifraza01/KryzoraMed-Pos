package com.pos.premium.utils;

import android.content.Context;
import android.os.Environment;
import android.util.Log;

import java.io.File;

public final class KryzoraStorage {

    private static final String TAG = "KryzoraStorage";
    public static final String ROOT_FOLDER = "KryzoraMedPos";

    public static final String DIR_RECEIPTS = "Receipts";
    public static final String DIR_REPORTS  = "Reports";
    public static final String DIR_BACKUPS  = "Backups";

    private KryzoraStorage() {}

    
    public static File getRootDir(Context context) {
        try {
            File documents = Environment.getExternalStoragePublicDirectory(
                    Environment.DIRECTORY_DOCUMENTS);
            File dir = new File(documents, ROOT_FOLDER);
            if (dir.exists() || dir.mkdirs()) return dir;
        } catch (Exception e) {
            Log.w(TAG, "Public Documents unavailable, falling back to app dir", e);
        }
        File appExt = context.getExternalFilesDir(null);
        if (appExt == null) appExt = context.getFilesDir();
        File dir = new File(appExt, ROOT_FOLDER);
        if (!dir.exists()) 
            dir.mkdirs();
        return dir;
    }

    
    public static File getSubdir(Context context, String name) {
        File root = getRootDir(context);
        File dir = new File(root, name);
        if (!dir.exists()) 
            dir.mkdirs();
        return dir;
    }
}
