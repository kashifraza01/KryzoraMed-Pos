package com.pos.premium.data.model;

import com.pos.premium.utils.FormatUtils;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class InvoiceData {
    private String storeName, storeAddress, storePhone, storeLicense, storeGst, storeLogoPath;
    private String shopWalletNumber, walletTid;
    private String invoiceNumber, invoiceDate, invoiceTime;
    private String patientName, doctorName, prescriptionRef, cashierName;
    private int cashierId;
    private List<InvoiceLineItem> lineItems = new ArrayList<>();
    private double subtotal, discountAmount, taxableAmount, taxRate, taxAmount, totalAmount, costTotal, profitAmount, amountPaid, changeAmount;
    private String discountLabel, paymentMethod;
    private int totalItemCount, totalQuantity;

    public static class InvoiceLineItem {
        private int productId, quantity;
        private String productName, category, batchNumber, expiryDate;
        private double unitPrice, unitCost, lineTotal, lineCost, lineProfit;

        public InvoiceLineItem() {}

        public InvoiceLineItem(CartItem item) {
            if (item != null && item.getProduct() != null) {
                Product p = item.getProduct();
                this.productId = p.getId();
                this.productName = p.getName();
                this.category = p.getCategory();
                this.batchNumber = p.getBatchNumber();
                this.expiryDate = p.getExpiryDate() > 0 ? FormatUtils.formatDate(p.getExpiryDate()) : "";
                this.quantity = item.getQuantity();
                this.unitPrice = p.getPrice();
                this.unitCost = p.getPurchasePrice();
                this.lineTotal = this.unitPrice * this.quantity;
                this.lineCost = this.unitCost * this.quantity;
                this.lineProfit = this.lineTotal - this.lineCost;
            }
        }

        public int getProductId() { return productId; }
        public void setProductId(int productId) { this.productId = productId; }
        public String getProductName() { return productName; }
        public void setProductName(String productName) { this.productName = productName; }
        public String getCategory() { return category; }
        public void setCategory(String category) { this.category = category; }
        public String getBatchNumber() { return batchNumber; }
        public void setBatchNumber(String batchNumber) { this.batchNumber = batchNumber; }
        public String getExpiryDate() { return expiryDate; }
        public void setExpiryDate(String expiryDate) { this.expiryDate = expiryDate; }
        public int getQuantity() { return quantity; }
        public void setQuantity(int quantity) { this.quantity = quantity; }
        public double getUnitPrice() { return unitPrice; }
        public void setUnitPrice(double unitPrice) { this.unitPrice = unitPrice; }
        public double getUnitCost() { return unitCost; }
        public void setUnitCost(double unitCost) { this.unitCost = unitCost; }
        public double getLineTotal() { return lineTotal; }
        public void setLineTotal(double lineTotal) { this.lineTotal = lineTotal; }
        public double getLineCost() { return lineCost; }
        public void setLineCost(double lineCost) { this.lineCost = lineCost; }
        public double getLineProfit() { return lineProfit; }
        public void setLineProfit(double lineProfit) { this.lineProfit = lineProfit; }
    }

    public InvoiceData() {}
    public String getStoreName() { return storeName; }
    public void setStoreName(String storeName) { this.storeName = storeName; }
    public String getStoreAddress() { return storeAddress; }
    public void setStoreAddress(String storeAddress) { this.storeAddress = storeAddress; }
    public String getStorePhone() { return storePhone; }
    public void setStorePhone(String storePhone) { this.storePhone = storePhone; }
    public String getStoreLicense() { return storeLicense; }
    public void setStoreLicense(String storeLicense) { this.storeLicense = storeLicense; }
    public String getStoreGst() { return storeGst; }
    public void setStoreGst(String storeGst) { this.storeGst = storeGst; }
    public String getStoreLogoPath() { return storeLogoPath; }
    public void setStoreLogoPath(String storeLogoPath) { this.storeLogoPath = storeLogoPath; }
    public String getShopWalletNumber() { return shopWalletNumber; }
    public void setShopWalletNumber(String shopWalletNumber) { this.shopWalletNumber = shopWalletNumber; }
    public String getWalletTid() { return walletTid; }
    public void setWalletTid(String walletTid) { this.walletTid = walletTid; }
    public String getInvoiceNumber() { return invoiceNumber; }
    public void setInvoiceNumber(String invoiceNumber) { this.invoiceNumber = invoiceNumber; }
    public String getInvoiceDate() { return invoiceDate; }
    public void setInvoiceDate(String invoiceDate) { this.invoiceDate = invoiceDate; }
    public String getInvoiceTime() { return invoiceTime; }
    public void setInvoiceTime(String invoiceTime) { this.invoiceTime = invoiceTime; }
    public String getPatientName() { return patientName; }
    public void setPatientName(String patientName) { this.patientName = patientName; }
    public String getDoctorName() { return doctorName; }
    public void setDoctorName(String doctorName) { this.doctorName = doctorName; }
    public String getPrescriptionRef() { return prescriptionRef; }
    public void setPrescriptionRef(String prescriptionRef) { this.prescriptionRef = prescriptionRef; }
    public String getCashierName() { return cashierName; }
    public void setCashierName(String cashierName) { this.cashierName = cashierName; }
    public int getCashierId() { return cashierId; }
    public void setCashierId(int cashierId) { this.cashierId = cashierId; }
    public List<InvoiceLineItem> getLineItems() { return lineItems; }
    public void setLineItems(List<InvoiceLineItem> lineItems) { this.lineItems = lineItems != null ? lineItems : new ArrayList<>(); }
    public void addLineItem(InvoiceLineItem item) { if (item != null) this.lineItems.add(item); }
    public double getSubtotal() { return subtotal; }
    public void setSubtotal(double subtotal) { this.subtotal = subtotal; }
    public double getDiscountAmount() { return discountAmount; }
    public void setDiscountAmount(double discountAmount) { this.discountAmount = discountAmount; }
    public String getDiscountLabel() { return discountLabel; }
    public void setDiscountLabel(String discountLabel) { this.discountLabel = discountLabel; }
    public double getTaxableAmount() { return taxableAmount; }
    public void setTaxableAmount(double taxableAmount) { this.taxableAmount = taxableAmount; }
    public double getTaxRate() { return taxRate; }
    public void setTaxRate(double taxRate) { this.taxRate = taxRate; }
    public double getTaxAmount() { return taxAmount; }
    public void setTaxAmount(double taxAmount) { this.taxAmount = taxAmount; }
    public double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }
    public double getCostTotal() { return costTotal; }
    public void setCostTotal(double costTotal) { this.costTotal = costTotal; }
    public double getProfitAmount() { return profitAmount; }
    public void setProfitAmount(double profitAmount) { this.profitAmount = profitAmount; }
    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }
    public double getAmountPaid() { return amountPaid; }
    public void setAmountPaid(double amountPaid) { this.amountPaid = amountPaid; }
    public double getChangeAmount() { return changeAmount; }
    public void setChangeAmount(double changeAmount) { this.changeAmount = changeAmount; }
    public int getTotalItemCount() { return totalItemCount; }
    public void setTotalItemCount(int totalItemCount) { this.totalItemCount = totalItemCount; }
    public int getTotalQuantity() { return totalQuantity; }
    public void setTotalQuantity(int totalQuantity) { this.totalQuantity = totalQuantity; }

    public String toPrintableReceipt() {
        StringBuilder sb = new StringBuilder();
        if (storeName != null) sb.append(center(storeName)).append("\n");
        if (storeAddress != null) sb.append(center(storeAddress)).append("\n");
        if (storePhone != null) sb.append(center("Tel: " + storePhone)).append("\n");
        sb.append("--------------------------------\n");
        sb.append("Invoice: ").append(invoiceNumber != null ? invoiceNumber : "").append("\n");
        sb.append("Date: ").append(invoiceDate != null ? invoiceDate : "").append(" ").append(invoiceTime != null ? invoiceTime : "").append("\n");
        if (cashierName != null) sb.append("Cashier: ").append(cashierName).append("\n");
        sb.append("--------------------------------\n");
        for (InvoiceLineItem item : lineItems) {
            sb.append(item.getProductName()).append("\n");
            sb.append(String.format(Locale.US, "  %d x %.2f = %.2f\n", item.getQuantity(), item.getUnitPrice(), item.getLineTotal()));
        }
        sb.append("--------------------------------\n");
        sb.append(String.format(Locale.US, "Subtotal:   %s\n", FormatUtils.formatCurrency(subtotal)));
        if (discountAmount > 0) sb.append(String.format(Locale.US, "Discount:  -%s\n", FormatUtils.formatCurrency(discountAmount)));
        sb.append(String.format(Locale.US, "Tax:        %s\n", FormatUtils.formatCurrency(taxAmount)));
        sb.append(String.format(Locale.US, "TOTAL:      %s\n", FormatUtils.formatCurrency(totalAmount)));
        if (paymentMethod != null) sb.append("Payment:    ").append(paymentMethod).append("\n");
        sb.append("--------------------------------\n").append(center("Thank you for your visit")).append("\n");
        return sb.toString();
    }

    public String toStructuredItemsSummary() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < lineItems.size(); i++) {
            if (i > 0) sb.append(", ");
            sb.append(lineItems.get(i).getProductName()).append(" x").append(lineItems.get(i).getQuantity());
        }
        return sb.toString();
    }

    private String center(String text) {
        if (text == null || text.length() >= 32) return text == null ? "" : text;
        int pad = (32 - text.length()) / 2;
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < pad; i++) sb.append(' ');
        return sb.append(text).toString();
    }
}