package com.pos.premium.utils;

import com.pos.premium.data.model.CartItem;
import com.pos.premium.data.model.InvoiceData;
import com.pos.premium.data.model.Transaction;

import java.util.List;

public class InvoiceBuilder {

    
    public static final int DISCOUNT_NONE = 0;
    public static final int DISCOUNT_PERCENTAGE = 1;
    public static final int DISCOUNT_FIXED = 2;

    
    private String storeName = "KryzoraMedPOS";
    private String storeAddress = "Karachi, Pakistan";
    private String storePhone = "+92-320-2091747";
    private String storeLicense = "";   
    private String storeGst = "";       
    private String storeLogoPath = "";  

    
    private double taxRate = 0.0;
    private int discountMode = DISCOUNT_NONE;
    private double discountValue = 0.0; 

    
    private String patientName;
    private String doctorName;
    private String prescriptionRef;

    
    private double amountPaid = 0.0;

    public InvoiceBuilder() {}

    

    public InvoiceBuilder setStoreName(String storeName) {
        this.storeName = storeName;
        return this;
    }

    public InvoiceBuilder setStoreAddress(String storeAddress) {
        this.storeAddress = storeAddress;
        return this;
    }

    public InvoiceBuilder setStorePhone(String storePhone) {
        this.storePhone = storePhone;
        return this;
    }

    public InvoiceBuilder setStoreLicense(String storeLicense) {
        this.storeLicense = storeLicense;
        return this;
    }

    public InvoiceBuilder setStoreGst(String storeGst) {
        this.storeGst = storeGst;
        return this;
    }

    public InvoiceBuilder setStoreLogoPath(String storeLogoPath) {
        this.storeLogoPath = storeLogoPath;
        return this;
    }

    public InvoiceBuilder setTaxRate(double taxRate) {
        this.taxRate = taxRate;
        return this;
    }

    
    public InvoiceBuilder setPercentageDiscount(double percentage) {
        this.discountMode = DISCOUNT_PERCENTAGE;
        this.discountValue = Math.max(0, Math.min(100, percentage));
        return this;
    }

    
    public InvoiceBuilder setFixedDiscount(double amount) {
        this.discountMode = DISCOUNT_FIXED;
        this.discountValue = Math.max(0, amount);
        return this;
    }

    
    public InvoiceBuilder clearDiscount() {
        this.discountMode = DISCOUNT_NONE;
        this.discountValue = 0.0;
        return this;
    }

    public InvoiceBuilder setPatientName(String patientName) {
        this.patientName = patientName;
        return this;
    }

    public InvoiceBuilder setDoctorName(String doctorName) {
        this.doctorName = doctorName;
        return this;
    }

    public InvoiceBuilder setPrescriptionRef(String prescriptionRef) {
        this.prescriptionRef = prescriptionRef;
        return this;
    }

    public InvoiceBuilder setAmountPaid(double amountPaid) {
        this.amountPaid = amountPaid;
        return this;
    }

    

    
    public double calculateDiscountAmount(double subtotal) {
        switch (discountMode) {
            case DISCOUNT_PERCENTAGE:
                return subtotal * (discountValue / 100.0);
            case DISCOUNT_FIXED:
                return Math.min(discountValue, subtotal); 
            default:
                return 0.0;
        }
    }

    
    public double calculateTaxableAmount(double subtotal) {
        double discount = calculateDiscountAmount(subtotal);
        return Math.max(0, subtotal - discount);
    }

    
    public double calculateTaxAmount(double subtotal) {
        return calculateTaxableAmount(subtotal) * taxRate;
    }

    
    public double calculateTotal(double subtotal) {
        double taxable = calculateTaxableAmount(subtotal);
        double taxAmt = taxable * taxRate;
        return taxable + taxAmt;
    }

    
    public String getDiscountLabel() {
        switch (discountMode) {
            case DISCOUNT_PERCENTAGE:
                return String.format("Discount (%.0f%%)", discountValue);
            case DISCOUNT_FIXED:
                return String.format("Discount (Rs %.2f)", discountValue);
            default:
                return "Discount";
        }
    }

    
    public boolean hasDiscount() {
        return discountMode != DISCOUNT_NONE && discountValue > 0;
    }

    public int getDiscountMode() { return discountMode; }
    public double getDiscountValue() { return discountValue; }
    public double getTaxRate() { return taxRate; }

    

    
    public InvoiceData buildInvoice(List<CartItem> cartItems, String cashierName, int cashierId) {
        InvoiceData invoice = new InvoiceData();

        
        invoice.setStoreName(storeName);
        invoice.setStoreAddress(storeAddress);
        invoice.setStorePhone(storePhone);
        invoice.setStoreLicense(storeLicense);
        invoice.setStoreGst(storeGst);
        invoice.setStoreLogoPath(storeLogoPath);

        
        String txnId = FormatUtils.generateTransactionId();
        long now = System.currentTimeMillis();
        invoice.setInvoiceNumber(txnId);
        invoice.setInvoiceDate(FormatUtils.formatDate(now));
        invoice.setInvoiceTime(FormatUtils.formatTime(now));

        
        invoice.setCashierName(cashierName);
        invoice.setCashierId(cashierId);

        
        invoice.setPatientName(patientName);
        invoice.setDoctorName(doctorName);
        invoice.setPrescriptionRef(prescriptionRef);

        
        double subtotalAmount = 0;
        double costTotalAmount = 0;
        int totalQty = 0;

        for (CartItem cartItem : cartItems) {
            InvoiceData.InvoiceLineItem lineItem = new InvoiceData.InvoiceLineItem(cartItem);
            invoice.addLineItem(lineItem);

            subtotalAmount += lineItem.getLineTotal();
            costTotalAmount += lineItem.getLineCost();
            totalQty += cartItem.getQuantity();
        }

        
        double discountAmt = calculateDiscountAmount(subtotalAmount);
        double taxableAmt = Math.max(0, subtotalAmount - discountAmt);
        double taxAmt = taxableAmt * taxRate;
        double totalAmt = taxableAmt + taxAmt;
        double profitAmt = subtotalAmount - costTotalAmount - discountAmt;

        invoice.setSubtotal(subtotalAmount);
        invoice.setDiscountAmount(discountAmt);
        invoice.setDiscountLabel(getDiscountLabel());
        invoice.setTaxableAmount(taxableAmt);
        invoice.setTaxRate(taxRate);
        invoice.setTaxAmount(taxAmt);
        invoice.setTotalAmount(totalAmt);
        invoice.setCostTotal(costTotalAmount);
        invoice.setProfitAmount(profitAmt);

        
        invoice.setPaymentMethod(null); 
        invoice.setAmountPaid(amountPaid);
        invoice.setChangeAmount(amountPaid > totalAmt ? amountPaid - totalAmt : 0);

        
        invoice.setTotalItemCount(cartItems.size());
        invoice.setTotalQuantity(totalQty);

        return invoice;
    }

    
    public Transaction buildTransaction(InvoiceData invoice, String paymentMethod) {
        Transaction txn = new Transaction();
        txn.setTransactionId(invoice.getInvoiceNumber());
        txn.setSubtotal(invoice.getSubtotal());
        txn.setCostTotal(invoice.getCostTotal());
        txn.setProfitAmount(invoice.getProfitAmount());
        txn.setDiscountAmount(invoice.getDiscountAmount());
        
        switch (discountMode) {
            case DISCOUNT_PERCENTAGE: txn.setDiscountType("PERCENTAGE"); break;
            case DISCOUNT_FIXED: txn.setDiscountType("FIXED"); break;
            default: txn.setDiscountType("NONE"); break;
        }
        txn.setDiscountLabel(invoice.getDiscountLabel());
        txn.setTaxAmount(invoice.getTaxAmount());
        txn.setTotalAmount(invoice.getTotalAmount());
        txn.setItemCount(invoice.getTotalQuantity());
        txn.setPaymentMethod(paymentMethod);
        txn.setCashierName(invoice.getCashierName());
        txn.setCashierId(invoice.getCashierId());
        txn.setPatientName(invoice.getPatientName());
        txn.setDoctorName(invoice.getDoctorName());
        txn.setPrescriptionRef(invoice.getPrescriptionRef());
        txn.setItemsSummary(invoice.toStructuredItemsSummary());
        return txn;
    }
}
