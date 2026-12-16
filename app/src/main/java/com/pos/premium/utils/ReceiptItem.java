package com.pos.premium.utils;

public class ReceiptItem {
    private int productId;
    private String productName;
    private int quantity;
    private double unitPrice;
    private double unitCost;
    private boolean removed = false;
    private boolean newItem = false;

    public ReceiptItem(int productId, String productName, int quantity, double unitPrice, double unitCost) {
        this.productId = productId;
        this.productName = productName;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.unitCost = unitCost;
    }

    public boolean isNewItem() { return newItem; }
    public void setNewItem(boolean newItem) { this.newItem = newItem; }

    public int getProductId() { return productId; }
    public void setProductId(int productId) { this.productId = productId; }

    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    public double getUnitPrice() { return unitPrice; }
    public void setUnitPrice(double unitPrice) { this.unitPrice = unitPrice; }

    public double getUnitCost() { return unitCost; }
    public void setUnitCost(double unitCost) { this.unitCost = unitCost; }

    public boolean isRemoved() { return removed; }
    public void setRemoved(boolean removed) { this.removed = removed; }

    public double getLineTotal() {
        return unitPrice * quantity;
    }

    public double getLineCost() {
        return unitCost * quantity;
    }

    public double getLineProfit() {
        return getLineTotal() - getLineCost();
    }
}
