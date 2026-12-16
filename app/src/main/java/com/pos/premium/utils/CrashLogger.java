package com.pos.premium.utils;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Environment;
import android.util.Log;

import androidx.core.content.FileProvider;

import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class CrashLogger {

    private static final String TAG = "CrashLogger";
    private static final String LOG_FOLDER = "KryzoraMedPOS_Logs";
    private static final String LOG_PREFIX = "crash_";
    private static final String LOG_EXTENSION = ".log";
    private static final int MAX_LOG_FILES = 30; 

    private static Context appContext;
    private static File logDir;
    
    private static final ThreadLocal<SimpleDateFormat> dateFormat =
            ThreadLocal.withInitial(() -> new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS", Locale.US));
    private static final ThreadLocal<SimpleDateFormat> fileDateFormat =
            ThreadLocal.withInitial(() -> new SimpleDateFormat("yyyyMMdd", Locale.US));

    
    public static void init(Context context) {
        appContext = context.getApplicationContext();
        logDir = getLogDirectory();

        
        final Thread.UncaughtExceptionHandler defaultHandler =
                Thread.getDefaultUncaughtExceptionHandler();

        Thread.setDefaultUncaughtExceptionHandler((thread, throwable) -> {
            try {
                logCrash("UNCAUGHT", "Fatal crash on thread: " + thread.getName(), throwable);
            } catch (Exception e) {
                
            }

            
            if (defaultHandler != null) {
                defaultHandler.uncaughtException(thread, throwable);
            }
        });

        cleanupOldLogs();
        logInfo("SYSTEM", "CrashLogger initialized — KryzoraMedPOS v" +
                ShopSettingsManager.APP_VERSION);
    }

    

    
    public static void logError(String tag, String message, Throwable throwable) {
        String entry = formatEntry("ERROR", tag, message, throwable);
        writeToLog(entry);
        Log.e(tag, message, throwable);
    }

    
    public static void logError(String tag, Throwable throwable) {
        logError(tag, throwable.getMessage(), throwable);
    }

    
    public static void logCrash(String tag, String message, Throwable throwable) {
        String entry = formatEntry("CRASH", tag, message, throwable);
        writeToLog(entry);
        Log.e(tag, "CRASH: " + message, throwable);
    }

    
    public static void logWarning(String tag, String message) {
        String entry = formatEntry("WARN", tag, message, null);
        writeToLog(entry);
        Log.w(tag, message);
    }

    
    public static void logInfo(String tag, String message) {
        String entry = formatEntry("INFO", tag, message, null);
        writeToLog(entry);
        Log.i(tag, message);
    }

    

    
    public static List<File> getLogFiles() {
        List<File> logs = new ArrayList<>();
        if (logDir != null && logDir.exists()) {
            File[] files = logDir.listFiles((dir, name) ->
                    name.startsWith(LOG_PREFIX) && name.endsWith(LOG_EXTENSION));
            if (files != null) {
                Arrays.sort(files, Comparator.comparingLong(File::lastModified).reversed());
                logs.addAll(Arrays.asList(files));
            }
        }
        return logs;
    }

    
    public static String getTodayLogContent() {
        File todayLog = getTodayLogFile();
        if (todayLog == null || !todayLog.exists()) return "No logs for today.";
        try {
            byte[] bytes = java.nio.file.Files.readAllBytes(todayLog.toPath());
            return new String(bytes);
        } catch (Exception e) {
            return "Error reading log: " + e.getMessage();
        }
    }

    
    public static void clearAllLogs() {
        if (logDir != null && logDir.exists()) {
            File[] files = logDir.listFiles();
            if (files != null) {
                for (File f : files) f.delete();
            }
        }
    }

    
    public static Intent createShareIntent(Context context) {
        File logFile = getTodayLogFile();
        if (logFile == null || !logFile.exists()) return null;

        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_SUBJECT, "KryzoraMedPOS Error Logs — " +
                new SimpleDateFormat("MMM dd, yyyy", Locale.US).format(new Date()));
        shareIntent.putExtra(Intent.EXTRA_TEXT, getTodayLogContent());
        return Intent.createChooser(shareIntent, "Share Logs via");
    }

    
    public static String formatFileSize(long bytes) {
        if (bytes < 1024) return bytes + " B";
        if (bytes < 1024 * 1024) return String.format(Locale.US, "%.1f KB", bytes / 1024.0);
        return String.format(Locale.US, "%.1f MB", bytes / (1024.0 * 1024.0));
    }

    
    public static String formatLogName(File file) {
        String name = file.getName()
                .replace(LOG_PREFIX, "")
                .replace(LOG_EXTENSION, "");
        try {
            Date date = fileDateFormat.get().parse(name);
            if (date != null) {
                return new SimpleDateFormat("MMM dd, yyyy", Locale.US).format(date);
            }
        } catch (Exception ignored) {}
        return name;
    }

    

    private static String formatEntry(String level, String tag, String message, Throwable throwable) {
        StringBuilder sb = new StringBuilder();
        sb.append("[").append(dateFormat.get().format(new Date())).append("] ");
        sb.append(level).append("/").append(tag).append(": ");
        sb.append(message != null ? message : "null");

        if (throwable != null) {
            sb.append("\n");
            StringWriter sw = new StringWriter();
            throwable.printStackTrace(new PrintWriter(sw));
            sb.append(sw.toString());
        }

        sb.append("\n");
        return sb.toString();
    }

    private static void writeToLog(String entry) {
        if (logDir == null) return;

        try {
            if (!logDir.exists()) logDir.mkdirs();

            String filename = LOG_PREFIX + fileDateFormat.get().format(new Date()) + LOG_EXTENSION;
            File logFile = new File(logDir, filename);

            try (FileWriter fw = new FileWriter(logFile, true)) {
                fw.write(entry);
                fw.flush();
            }
        } catch (Exception e) {
            Log.e(TAG, "Failed to write log", e);
        }
    }

    private static File getTodayLogFile() {
        if (logDir == null) return null;
        String filename = LOG_PREFIX + fileDateFormat.get().format(new Date()) + LOG_EXTENSION;
        return new File(logDir, filename);
    }

    private static File getLogDirectory() {
        if (appContext == null) return null;
        File documentsDir = appContext.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS);
        if (documentsDir == null) return null;
        File dir = new File(documentsDir, LOG_FOLDER);
        if (!dir.exists()) dir.mkdirs();
        return dir;
    }

    private static void cleanupOldLogs() {
        List<File> logs = getLogFiles();
        if (logs.size() > MAX_LOG_FILES) {
            for (int i = MAX_LOG_FILES; i < logs.size(); i++) {
                logs.get(i).delete();
            }
        }
    }
}
