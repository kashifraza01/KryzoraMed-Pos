package com.pos.premium.data.model;

import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;
import com.pos.premium.utils.FormatUtils;

@Entity(tableName = "products")
public class Product {
    @PrimaryKey(autoGenerate = true)
    private int id;
    private String name;
    private String description;
    private double price;
    private double purchasePrice;
    private String category;
    private int stock;
    private int lowStockThreshold;
    private String barcode;
    private String imageUrl;
    private int colorResId;
    private boolean isAvailable;
    private long expiryDate;
    private int supplierId;
    private String batchNumber;
    private String manufacturer;
    private String dosageForm;
    private String strength;
    private boolean requiresPrescription;
    private long createdAt;
    private long updatedAt;

    public Product() {
        this.lowStockThreshold = 10;
        this.isAvailable = true;
        long now = System.currentTimeMillis();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @Ignore
    public Product(String name, double price, double purchasePrice, String category, int stock, long expiryDate, int supplierId) {
        this();
        this.name = name;
        this.price = price;
        this.purchasePrice = purchasePrice;
        this.category = category;
        this.stock = stock;
        this.expiryDate = expiryDate;
        this.supplierId = supplierId;
    }

    @Ignore
    public Product(String name, double price, String category, int stock) {
        this(name, price, price * 0.7, category, stock, 0L, 0);
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }
    public double getPurchasePrice() { return purchasePrice; }
    public void setPurchasePrice(double purchasePrice) { this.purchasePrice = purchasePrice; }
    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }
    public int getStock() { return stock; }
    public void setStock(int stock) { this.stock = stock; }
    public int getLowStockThreshold() { return lowStockThreshold; }
    public void setLowStockThreshold(int lowStockThreshold) { this.lowStockThreshold = lowStockThreshold; }
    public String getBarcode() { return barcode; }
    public void setBarcode(String barcode) { this.barcode = barcode; }
    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }
    public int getColorResId() { return colorResId; }
    public void setColorResId(int colorResId) { this.colorResId = colorResId; }
    public boolean isAvailable() { return isAvailable; }
    public void setAvailable(boolean available) { isAvailable = available; }
    public long getExpiryDate() { return expiryDate; }
    public void setExpiryDate(long expiryDate) { this.expiryDate = expiryDate; }
    public int getSupplierId() { return supplierId; }
    public void setSupplierId(int supplierId) { this.supplierId = supplierId; }
    public String getBatchNumber() { return batchNumber; }
    public void setBatchNumber(String batchNumber) { this.batchNumber = batchNumber; }
    public String getManufacturer() { return manufacturer; }
    public void setManufacturer(String manufacturer) { this.manufacturer = manufacturer; }
    public String getDosageForm() { return dosageForm; }
    public void setDosageForm(String dosageForm) { this.dosageForm = dosageForm; }
    public String getStrength() { return strength; }
    public void setStrength(String strength) { this.strength = strength; }
    public boolean isRequiresPrescription() { return requiresPrescription; }
    public void setRequiresPrescription(boolean requiresPrescription) { this.requiresPrescription = requiresPrescription; }
    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
    public long getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(long updatedAt) { this.updatedAt = updatedAt; }

    public String getFormattedPrice() { return FormatUtils.formatCurrency(price); }
    public String getFormattedPurchasePrice() { return FormatUtils.formatCurrency(purchasePrice); }
    public double getUnitProfit() { return price - purchasePrice; }
    public String getFormattedUnitProfit() { return FormatUtils.formatCurrency(getUnitProfit()); }
    public double getProfitMarginPercent() { return price > 0 ? ((price - purchasePrice) / price) * 100.0 : 0.0; }
    public boolean isExpired() { return expiryDate > 0 && expiryDate < System.currentTimeMillis(); }
    public boolean isNearExpiry(int days) { return !isExpired() && expiryDate > 0 && expiryDate <= System.currentTimeMillis() + (days * 86400000L); }
    public boolean isNearExpiry() { return isNearExpiry(30); }
    public boolean isSellable() { return isAvailable && stock > 0 && !isExpired(); }
    public boolean isLowStock() { return stock > 0 && stock <= (lowStockThreshold > 0 ? lowStockThreshold : 10); }
    public boolean isOutOfStock() { return stock <= 0; }
    public String getExpiryStatus() { return expiryDate <= 0 ? "No Expiry" : (isExpired() ? "Expired" : (isNearExpiry() ? "Near Expiry" : "Valid")); }
    public String getStockStatus() { return isOutOfStock() ? "Out of Stock" : (isLowStock() ? "Low Stock" : "In Stock"); }
}