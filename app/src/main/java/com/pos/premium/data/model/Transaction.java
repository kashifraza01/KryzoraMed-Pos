package com.pos.premium.data.model;

import androidx.room.Entity;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(tableName = "transactions", indices = {
        @Index(value = "createdAt"),
        @Index(value = "status"),
        @Index(value = "paymentMethod")
})
public class Transaction {

    @PrimaryKey(autoGenerate = true)
    private int id;
    private String transactionId;     
    private double subtotal;          
    private double costTotal;         
    private double profitAmount;      
    private double taxAmount;
    private double discountAmount;
    private String discountType;      
    private String discountLabel;     
    private double totalAmount;       
    private int itemCount;
    private String itemsSummary;      
    private String paymentMethod;     
    private String walletTid;         
    private String cashierName;
    private int cashierId;
    private String patientName;       
    private String doctorName;        
    private String prescriptionRef;   
    private String status;            
    private long createdAt;

    public Transaction() {
        this.status = "COMPLETED";
        this.createdAt = System.currentTimeMillis();
    }

    
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTransactionId() { return transactionId; }
    public void setTransactionId(String transactionId) { this.transactionId = transactionId; }

    public double getSubtotal() { return subtotal; }
    public void setSubtotal(double subtotal) { this.subtotal = subtotal; }

    public double getCostTotal() { return costTotal; }
    public void setCostTotal(double costTotal) { this.costTotal = costTotal; }

    public double getProfitAmount() { return profitAmount; }
    public void setProfitAmount(double profitAmount) { this.profitAmount = profitAmount; }

    public double getTaxAmount() { return taxAmount; }
    public void setTaxAmount(double taxAmount) { this.taxAmount = taxAmount; }

    public double getDiscountAmount() { return discountAmount; }
    public void setDiscountAmount(double discountAmount) { this.discountAmount = discountAmount; }

    public String getDiscountType() { return discountType; }
    public void setDiscountType(String discountType) { this.discountType = discountType; }

    public String getDiscountLabel() { return discountLabel; }
    public void setDiscountLabel(String discountLabel) { this.discountLabel = discountLabel; }

    public double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }

    public int getItemCount() { return itemCount; }
    public void setItemCount(int itemCount) { this.itemCount = itemCount; }

    public String getItemsSummary() { return itemsSummary; }
    public void setItemsSummary(String itemsSummary) { this.itemsSummary = itemsSummary; }

    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }

    public String getWalletTid() { return walletTid; }
    public void setWalletTid(String walletTid) { this.walletTid = walletTid; }

    public String getCashierName() { return cashierName; }
    public void setCashierName(String cashierName) { this.cashierName = cashierName; }

    public int getCashierId() { return cashierId; }
    public void setCashierId(int cashierId) { this.cashierId = cashierId; }

    public String getPatientName() { return patientName; }
    public void setPatientName(String patientName) { this.patientName = patientName; }

    public String getDoctorName() { return doctorName; }
    public void setDoctorName(String doctorName) { this.doctorName = doctorName; }

    public String getPrescriptionRef() { return prescriptionRef; }
    public void setPrescriptionRef(String prescriptionRef) { this.prescriptionRef = prescriptionRef; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }

    public String getFormattedTotal() {
        return com.pos.premium.utils.FormatUtils.formatCurrency(totalAmount);
    }

    public String getFormattedProfit() {
        return com.pos.premium.utils.FormatUtils.formatCurrency(profitAmount);
    }

    
    public double getProfitMarginPercent() {
        if (subtotal <= 0) return 0;
        return (profitAmount / subtotal) * 100.0;
    }
}
