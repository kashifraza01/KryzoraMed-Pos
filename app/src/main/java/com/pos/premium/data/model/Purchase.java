package com.pos.premium.data.model;

import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

@Entity(tableName = "purchases")
public class Purchase {

    @PrimaryKey(autoGenerate = true)
    private int id;
    private String purchaseId;        
    private int supplierId;           
    private String supplierName;      
    private int productId;            
    private String productName;       
    private int quantity;             
    private double unitCost;          
    private double totalCost;         
    private double sellingPrice;      
    private String batchNumber;       
    private long expiryDate;          
    private String invoiceNumber;     
    private String paymentStatus;     
    private double amountPaid;        
    private String notes;
    private String receivedBy;        
    private long createdAt;

    public Purchase() {
        this.paymentStatus = "PENDING";
        this.createdAt = System.currentTimeMillis();
    }

    
    @Ignore
    public Purchase(int supplierId, String supplierName, int productId, String productName,
                    int quantity, double unitCost, double sellingPrice,
                    String batchNumber, long expiryDate) {
        this();
        this.supplierId = supplierId;
        this.supplierName = supplierName;
        this.productId = productId;
        this.productName = productName;
        this.quantity = quantity;
        this.unitCost = unitCost;
        this.totalCost = quantity * unitCost;
        this.sellingPrice = sellingPrice;
        this.batchNumber = batchNumber;
        this.expiryDate = expiryDate;
    }

    
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getPurchaseId() { return purchaseId; }
    public void setPurchaseId(String purchaseId) { this.purchaseId = purchaseId; }

    public int getSupplierId() { return supplierId; }
    public void setSupplierId(int supplierId) { this.supplierId = supplierId; }

    public String getSupplierName() { return supplierName; }
    public void setSupplierName(String supplierName) { this.supplierName = supplierName; }

    public int getProductId() { return productId; }
    public void setProductId(int productId) { this.productId = productId; }

    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) {
        this.quantity = quantity;
        this.totalCost = quantity * unitCost;
    }

    public double getUnitCost() { return unitCost; }
    public void setUnitCost(double unitCost) {
        this.unitCost = unitCost;
        this.totalCost = quantity * unitCost;
    }

    public double getTotalCost() { return totalCost; }
    public void setTotalCost(double totalCost) { this.totalCost = totalCost; }

    public double getSellingPrice() { return sellingPrice; }
    public void setSellingPrice(double sellingPrice) { this.sellingPrice = sellingPrice; }

    public String getBatchNumber() { return batchNumber; }
    public void setBatchNumber(String batchNumber) { this.batchNumber = batchNumber; }

    public long getExpiryDate() { return expiryDate; }
    public void setExpiryDate(long expiryDate) { this.expiryDate = expiryDate; }

    public String getInvoiceNumber() { return invoiceNumber; }
    public void setInvoiceNumber(String invoiceNumber) { this.invoiceNumber = invoiceNumber; }

    public String getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(String paymentStatus) { this.paymentStatus = paymentStatus; }

    public double getAmountPaid() { return amountPaid; }
    public void setAmountPaid(double amountPaid) { this.amountPaid = amountPaid; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public String getReceivedBy() { return receivedBy; }
    public void setReceivedBy(String receivedBy) { this.receivedBy = receivedBy; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }

    

    
    public double getExpectedUnitProfit() {
        return sellingPrice - unitCost;
    }

    
    public double getExpectedTotalProfit() {
        return (sellingPrice - unitCost) * quantity;
    }

    
    public double getOutstandingAmount() {
        return Math.max(0, totalCost - amountPaid);
    }

    public boolean isFullyPaid() {
        return amountPaid >= totalCost;
    }

    public String getFormattedTotalCost() {
        return com.pos.premium.utils.FormatUtils.formatCurrency(totalCost);
    }

    public String getFormattedUnitCost() {
        return com.pos.premium.utils.FormatUtils.formatCurrency(unitCost);
    }
}
