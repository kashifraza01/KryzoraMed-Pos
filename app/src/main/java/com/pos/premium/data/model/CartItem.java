package com.pos.premium.data.model;

public class CartItem {

    private Product product;
    private int quantity;

    public CartItem(Product product, int quantity) {
        this.product = product;
        this.quantity = quantity;
    }

    public Product getProduct() { return product; }
    public void setProduct(Product product) { this.product = product; }

    public int getQuantity() { return quantity; }
    public void setQuantity(int quantity) { this.quantity = quantity; }

    
    public double getSubtotal() {
        return product.getPrice() * quantity;
    }

    
    public double getCostSubtotal() {
        return product.getPurchasePrice() * quantity;
    }

    
    public double getProfit() {
        return getSubtotal() - getCostSubtotal();
    }

    public String getFormattedSubtotal() {
        return com.pos.premium.utils.FormatUtils.formatCurrency(getSubtotal());
    }

    public String getFormattedProfit() {
        return com.pos.premium.utils.FormatUtils.formatCurrency(getProfit());
    }

    public void incrementQuantity() {
        quantity++;
    }

    public void decrementQuantity() {
        if (quantity > 1) {
            quantity--;
        }
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        CartItem cartItem = (CartItem) obj;
        return product.getId() == cartItem.product.getId();
    }

    @Override
    public int hashCode() {
        return product.getId();
    }
}
