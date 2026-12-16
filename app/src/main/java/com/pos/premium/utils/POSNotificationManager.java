package com.pos.premium.utils;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import androidx.core.app.NotificationCompat;

import com.pos.premium.R;
import com.pos.premium.ui.main.MainActivity;

public class POSNotificationManager {

    private static final String CHANNEL_ID_LOW_STOCK = "low_stock_channel";
    private static final String CHANNEL_ID_EXPIRY = "expiry_channel";
    private static final String CHANNEL_ID_SYSTEM = "system_channel";

    private static final int NOTIFICATION_ID_LOW_STOCK = 1001;
    private static final int NOTIFICATION_ID_EXPIRY = 1002;
    private static final int NOTIFICATION_ID_SYSTEM = 1003;

    private final Context context;
    private final NotificationManager notificationManager;

    public POSNotificationManager(Context context) {
        this.context = context.getApplicationContext();
        this.notificationManager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        createNotificationChannels();
    }

    
    private void createNotificationChannels() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            return;
        }

        
        NotificationChannel lowStockChannel = new NotificationChannel(
                CHANNEL_ID_LOW_STOCK,
                "Low Stock Alerts",
                NotificationManager.IMPORTANCE_HIGH
        );
        lowStockChannel.setDescription("Notifications for medicines running low on stock");

        
        NotificationChannel expiryChannel = new NotificationChannel(
                CHANNEL_ID_EXPIRY,
                "Expiry Alerts",
                NotificationManager.IMPORTANCE_HIGH
        );
        expiryChannel.setDescription("Notifications for expired or expiring medicines");

        
        NotificationChannel systemChannel = new NotificationChannel(
                CHANNEL_ID_SYSTEM,
                "System Updates",
                NotificationManager.IMPORTANCE_DEFAULT
        );
        systemChannel.setDescription("Important system and security updates");

        notificationManager.createNotificationChannels(
                java.util.Arrays.asList(lowStockChannel, expiryChannel, systemChannel)
        );
    }

    
    public void showLowStockNotification(String productName, int currentStock) {
        Intent intent = new Intent(context, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        PendingIntent pendingIntent = PendingIntent.getActivity(
                context, 0, intent,
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT
        );

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID_LOW_STOCK)
                .setSmallIcon(R.drawable.ic_products)
                .setContentTitle("⚠️ Low Stock Alert")
                .setContentText(productName + " is running low (" + currentStock + " units left)")
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent);

        notificationManager.notify(NOTIFICATION_ID_LOW_STOCK + productName.hashCode(), builder.build());
    }

    
    public void showExpiryNotification(String productName, int daysUntilExpiry) {
        Intent intent = new Intent(context, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        PendingIntent pendingIntent = PendingIntent.getActivity(
                context, 0, intent,
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT
        );

        String contentText;
        if (daysUntilExpiry < 0) {
            contentText = productName + " has EXPIRED (" + Math.abs(daysUntilExpiry) + " days ago)";
        } else if (daysUntilExpiry == 0) {
            contentText = productName + " expires TODAY";
        } else {
            contentText = productName + " expires in " + daysUntilExpiry + " days";
        }

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID_EXPIRY)
                .setSmallIcon(R.drawable.ic_products)
                .setContentTitle("⏰ Expiry Alert")
                .setContentText(contentText)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent);

        notificationManager.notify(NOTIFICATION_ID_EXPIRY + productName.hashCode(), builder.build());
    }

    
    public void showSystemNotification(String title, String message) {
        Intent intent = new Intent(context, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        PendingIntent pendingIntent = PendingIntent.getActivity(
                context, 0, intent,
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT
        );

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID_SYSTEM)
                .setSmallIcon(R.drawable.ic_dashboard)
                .setContentTitle(title)
                .setContentText(message)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent);

        notificationManager.notify(NOTIFICATION_ID_SYSTEM, builder.build());
    }

    
    public void cancelAllNotifications() {
        notificationManager.cancelAll();
    }

    
    public boolean areNotificationsEnabled() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            return notificationManager.areNotificationsEnabled();
        }
        return true;
    }
}
