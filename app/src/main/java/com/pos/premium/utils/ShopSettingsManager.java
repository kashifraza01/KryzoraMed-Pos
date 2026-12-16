package com.pos.premium.utils;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

public class ShopSettingsManager {

    private static final String PREFS_NAME = "shop_settings";
    private static final String KEY_SHOP_NAME = "shop_name";
    private static final String KEY_SHOP_ADDRESS = "shop_address";
    private static final String KEY_SHOP_PHONE = "shop_phone";
    private static final String KEY_SHOP_LICENSE = "shop_license";
    private static final String KEY_SHOP_GST = "shop_gst";
    private static final String KEY_TAX_RATE = "tax_rate";
    private static final String KEY_SHOW_POWERED_BY = "show_powered_by";
    private static final String KEY_HAS_LOGO = "has_logo";
    private static final String KEY_EASYPAISA = "wallet_easypaisa";
    private static final String KEY_JAZZCASH  = "wallet_jazzcash";
    private static final String LOGO_FILENAME = "shop_logo.png";

    
    public static final String DEFAULT_SHOP_NAME = "KryzoraMedPOS";
    public static final String DEFAULT_ADDRESS = "Karachi, Pakistan";
    public static final String DEFAULT_PHONE = "+92-320-2091747";
    public static final String DEFAULT_LICENSE = "";
    public static final String DEFAULT_GST = "";
    public static final String DEFAULT_EASYPAISA = "";
    public static final String DEFAULT_JAZZCASH  = "";
    public static final double DEFAULT_TAX_RATE = 0.0;

    
    
    
    public static final String DEVELOPER_NAME = "Kryzora Solutions";
    public static final String DEVELOPER_CONTACT = "03202091747";
    public static final String DEVELOPER_TAGLINE = "Powered by Kryzora Solutions";
    public static final String APP_VERSION = "1.0.0";

    private final SharedPreferences prefs;
    private final Context context;

    public ShopSettingsManager(Context context) {
        this.context = context.getApplicationContext();
        this.prefs = this.context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    

    public String getShopName() {
        return prefs.getString(KEY_SHOP_NAME, DEFAULT_SHOP_NAME);
    }

    public String getShopAddress() {
        return prefs.getString(KEY_SHOP_ADDRESS, DEFAULT_ADDRESS);
    }

    public String getShopPhone() {
        return prefs.getString(KEY_SHOP_PHONE, DEFAULT_PHONE);
    }

    public String getShopLicense() {
        return prefs.getString(KEY_SHOP_LICENSE, DEFAULT_LICENSE);
    }

    public String getShopGst() {
        return prefs.getString(KEY_SHOP_GST, DEFAULT_GST);
    }

    public double getTaxRate() {
        return Double.longBitsToDouble(prefs.getLong(KEY_TAX_RATE,
                Double.doubleToLongBits(DEFAULT_TAX_RATE)));
    }

    
    public String getEasypaisaNumber() {
        return prefs.getString(KEY_EASYPAISA, DEFAULT_EASYPAISA);
    }

    
    public String getJazzcashNumber() {
        return prefs.getString(KEY_JAZZCASH, DEFAULT_JAZZCASH);
    }

    
    public boolean isShowPoweredBy() {
        return true;
    }

    public boolean hasLogo() {
        return prefs.getBoolean(KEY_HAS_LOGO, false) && getLogoFile().exists();
    }

    

    public void setShopName(String name) {
        prefs.edit().putString(KEY_SHOP_NAME, name).apply();
    }

    public void setShopAddress(String address) {
        prefs.edit().putString(KEY_SHOP_ADDRESS, address).apply();
    }

    public void setShopPhone(String phone) {
        prefs.edit().putString(KEY_SHOP_PHONE, phone).apply();
    }

    public void setShopLicense(String license) {
        prefs.edit().putString(KEY_SHOP_LICENSE, license).apply();
    }

    public void setShopGst(String gst) {
        prefs.edit().putString(KEY_SHOP_GST, gst).apply();
    }

    public void setTaxRate(double rate) {
        prefs.edit().putLong(KEY_TAX_RATE, Double.doubleToLongBits(rate)).apply();
    }

    public void setEasypaisaNumber(String number) {
        prefs.edit().putString(KEY_EASYPAISA, number == null ? "" : number.trim()).apply();
    }

    public void setJazzcashNumber(String number) {
        prefs.edit().putString(KEY_JAZZCASH, number == null ? "" : number.trim()).apply();
    }

    
    public void setShowPoweredBy(boolean show) {
        
    }

    

    
    public boolean saveLogo(Uri uri) {
        try (InputStream is = context.getContentResolver().openInputStream(uri)) {
            if (is == null) return false;

            Bitmap original = BitmapFactory.decodeStream(is);
            if (original == null) return false;

            
            int maxSize = 200;
            int w = original.getWidth();
            int h = original.getHeight();
            float scale = Math.min((float) maxSize / w, (float) maxSize / h);
            if (scale < 1f) {
                w = (int) (w * scale);
                h = (int) (h * scale);
                original = Bitmap.createScaledBitmap(original, w, h, true);
            }

            
            File logoFile = getLogoFile();
            try (FileOutputStream fos = new FileOutputStream(logoFile)) {
                original.compress(Bitmap.CompressFormat.PNG, 90, fos);
            }

            prefs.edit().putBoolean(KEY_HAS_LOGO, true).apply();
            return true;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    
    public Bitmap getLogoBitmap() {
        if (!hasLogo()) return null;
        try {
            return BitmapFactory.decodeFile(getLogoFile().getAbsolutePath());
        } catch (Exception e) {
            return null;
        }
    }

    
    public void removeLogo() {
        File logoFile = getLogoFile();
        if (logoFile.exists()) logoFile.delete();
        prefs.edit().putBoolean(KEY_HAS_LOGO, false).apply();
    }

    public File getLogoFile() {
        return new File(context.getFilesDir(), LOGO_FILENAME);
    }

    public String getLogoPath() {
        return hasLogo() ? getLogoFile().getAbsolutePath() : "";
    }

    

    
    public String getPoweredByLine() {
        return DEVELOPER_TAGLINE;
    }

    
    public String getDeveloperContact() {
        return DEVELOPER_CONTACT;
    }
}
