package com.pos.premium.utils;

import android.content.Context;
import android.net.Uri;

import com.pos.premium.data.db.POSDatabase;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.channels.FileChannel;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class DatabaseBackupManager {

    private static final String DB_NAME = "premium_pos_db";
    private static final String BACKUP_PREFIX = "krymedpos_backup_";
    private static final String BACKUP_EXTENSION = ".db";

    
    private static final byte[] SQLITE_HEADER = "SQLite format 3\u0000".getBytes();

    private final Context context;

    
    public interface BackupCallback {
        void onSuccess(String message);
        void onError(String error);
    }

    public DatabaseBackupManager(Context context) {
        this.context = context.getApplicationContext();
    }

    

    
    public void backupDatabase(BackupCallback callback) {
        try {
            
            File dbFile = context.getDatabasePath(DB_NAME);
            if (!dbFile.exists()) {
                callback.onError("Database file not found");
                return;
            }

            
            POSDatabase db = POSDatabase.getDatabase(context);
            db.getOpenHelper().getWritableDatabase()
                    .execSQL("PRAGMA wal_checkpoint(FULL)");

            
            File backupDir = getBackupDirectory();
            if (backupDir == null) {
                callback.onError("Cannot access storage directory");
                return;
            }

            
            String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(new Date());
            String backupFileName = BACKUP_PREFIX + timestamp + BACKUP_EXTENSION;
            File backupFile = new File(backupDir, backupFileName);

            
            db.close();
            POSDatabase.resetInstance();

            
            copyFile(dbFile, backupFile);

            
            File walFile = new File(dbFile.getPath() + "-wal");
            File shmFile = new File(dbFile.getPath() + "-shm");
            if (walFile.exists()) {
                copyFile(walFile, new File(backupFile.getPath() + "-wal"));
            }
            if (shmFile.exists()) {
                copyFile(shmFile, new File(backupFile.getPath() + "-shm"));
            }

            
            if (!backupFile.exists() || backupFile.length() < 100) {
                callback.onError("Backup file creation failed");
                return;
            }

            long sizeKB = backupFile.length() / 1024;
            callback.onSuccess("Backup saved: " + backupFileName + " (" + sizeKB + " KB)");

        } catch (Exception e) {
            e.printStackTrace();
            callback.onError("Backup failed: " + e.getMessage());
        }
    }

    

    
    public void restoreDatabase(File backupFile, BackupCallback callback) {
        try {
            
            if (!backupFile.exists()) {
                callback.onError("Backup file not found");
                return;
            }

            if (!isValidSQLiteFile(backupFile)) {
                callback.onError("Invalid database file — not a valid SQLite database");
                return;
            }

            
            File dbFile = context.getDatabasePath(DB_NAME);

            
            POSDatabase db = POSDatabase.getDatabase(context);
            db.close();
            POSDatabase.resetInstance();

            
            File walFile = new File(dbFile.getPath() + "-wal");
            File shmFile = new File(dbFile.getPath() + "-shm");
            if (walFile.exists()) walFile.delete();
            if (shmFile.exists()) shmFile.delete();

            
            copyFile(backupFile, dbFile);

            
            File backupWal = new File(backupFile.getPath() + "-wal");
            File backupShm = new File(backupFile.getPath() + "-shm");
            if (backupWal.exists()) {
                copyFile(backupWal, walFile);
            }
            if (backupShm.exists()) {
                copyFile(backupShm, shmFile);
            }

            
            if (!dbFile.exists() || dbFile.length() < 100) {
                callback.onError("Database restore failed — file is empty");
                return;
            }

            callback.onSuccess("Database restored successfully. Restart the app to apply changes.");

        } catch (Exception e) {
            e.printStackTrace();
            callback.onError("Restore failed: " + e.getMessage());
        }
    }

    
    public void restoreFromUri(Uri uri, BackupCallback callback) {
        try {
            
            File tempFile = new File(context.getCacheDir(), "restore_temp.db");
            try (InputStream inputStream = context.getContentResolver().openInputStream(uri);
                 FileOutputStream outputStream = new FileOutputStream(tempFile)) {

                if (inputStream == null) {
                    callback.onError("Cannot read the selected file");
                    return;
                }

                byte[] buffer = new byte[8192];
                int bytesRead;
                while ((bytesRead = inputStream.read(buffer)) != -1) {
                    outputStream.write(buffer, 0, bytesRead);
                }
            }

            
            restoreDatabase(tempFile, callback);

            
            tempFile.delete();

        } catch (Exception e) {
            e.printStackTrace();
            callback.onError("Restore failed: " + e.getMessage());
        }
    }

    

    
    public List<File> getAvailableBackups() {
        List<File> backups = new ArrayList<>();
        File backupDir = getBackupDirectory();
        if (backupDir != null && backupDir.exists()) {
            File[] files = backupDir.listFiles((dir, name) ->
                    name.startsWith(BACKUP_PREFIX) && name.endsWith(BACKUP_EXTENSION));
            if (files != null) {
                Arrays.sort(files, Comparator.comparingLong(File::lastModified).reversed());
                backups.addAll(Arrays.asList(files));
            }
        }
        return backups;
    }

    
    public boolean deleteBackup(File backupFile) {
        boolean deleted = backupFile.delete();
        
        new File(backupFile.getPath() + "-wal").delete();
        new File(backupFile.getPath() + "-shm").delete();
        return deleted;
    }

    
    public static String formatBackupName(File file) {
        String name = file.getName()
                .replace(BACKUP_PREFIX, "")
                .replace(BACKUP_EXTENSION, "");
        try {
            SimpleDateFormat inputFmt = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US);
            SimpleDateFormat outputFmt = new SimpleDateFormat("MMM dd, yyyy  hh:mm a", Locale.US);
            Date date = inputFmt.parse(name);
            if (date != null) return outputFmt.format(date);
        } catch (Exception ignored) {}
        return name;
    }

    
    public static String formatFileSize(long bytes) {
        if (bytes < 1024) return bytes + " B";
        if (bytes < 1024 * 1024) return String.format(Locale.US, "%.1f KB", bytes / 1024.0);
        return String.format(Locale.US, "%.1f MB", bytes / (1024.0 * 1024.0));
    }

    

    private File getBackupDirectory() {
        File backupDir = KryzoraStorage.getSubdir(context, KryzoraStorage.DIR_BACKUPS);
        return backupDir;
    }

    private void copyFile(File src, File dst) throws IOException {
        try (FileInputStream inStream = new FileInputStream(src);
             FileOutputStream outStream = new FileOutputStream(dst);
             FileChannel inChannel = inStream.getChannel();
             FileChannel outChannel = outStream.getChannel()) {
            inChannel.transferTo(0, inChannel.size(), outChannel);
        }
    }

    
    private boolean isValidSQLiteFile(File file) {
        if (file.length() < 100) return false; 

        try (FileInputStream fis = new FileInputStream(file)) {
            byte[] header = new byte[16];
            int read = fis.read(header);
            if (read < 16) return false;

            for (int i = 0; i < SQLITE_HEADER.length; i++) {
                if (header[i] != SQLITE_HEADER[i]) return false;
            }
            return true;
        } catch (IOException e) {
            return false;
        }
    }
}
