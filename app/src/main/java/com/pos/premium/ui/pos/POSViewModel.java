package com.pos.premium.ui.pos;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.*;
import com.pos.premium.data.db.POSDatabase;
import com.pos.premium.data.model.*;
import com.pos.premium.data.repository.POSRepository;
import com.pos.premium.utils.InvoiceBuilder;
import com.pos.premium.utils.ShopSettingsManager;
import java.util.ArrayList;
import java.util.List;

public class POSViewModel extends AndroidViewModel {
    private final POSRepository repository;
    private final InvoiceBuilder invoiceBuilder = new InvoiceBuilder();
    private final MutableLiveData<List<Product>> products = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<List<String>> categories = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<String> selectedCategory = new MutableLiveData<>("All");
    private final MutableLiveData<String> searchQuery = new MutableLiveData<>("");
    private final MutableLiveData<List<CartItem>> cartItems = new MutableLiveData<>(new ArrayList<>());
    private final MutableLiveData<Integer> cartItemCount = new MutableLiveData<>(0);
    private final MutableLiveData<Double> subtotal = new MutableLiveData<>(0.0);
    private final MutableLiveData<Double> discountAmount = new MutableLiveData<>(0.0);
    private final MutableLiveData<String> discountLabel = new MutableLiveData<>("");
    private final MutableLiveData<Double> taxableAmount = new MutableLiveData<>(0.0);
    private final MutableLiveData<Double> tax = new MutableLiveData<>(0.0);
    private final MutableLiveData<Double> total = new MutableLiveData<>(0.0);
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<Boolean> checkoutSuccess = new MutableLiveData<>(false);
    private final MutableLiveData<String> cartError = new MutableLiveData<>(null);
    private final MutableLiveData<InvoiceData> lastInvoice = new MutableLiveData<>(null);

    public POSViewModel(@NonNull Application application) {
        super(application);
        this.repository = new POSRepository(application);
        ShopSettingsManager s = new ShopSettingsManager(application);
        invoiceBuilder.setStoreName(s.getShopName()).setStoreAddress(s.getShopAddress()).setStorePhone(s.getShopPhone()).setStoreLicense(s.getShopLicense()).setStoreGst(s.getShopGst()).setTaxRate(s.getTaxRate());
        loadProducts();
    }

    public LiveData<List<Product>> getProducts() { return products; }
    public LiveData<List<CartItem>> getCartItems() { return cartItems; }
    public LiveData<List<String>> getCategories() { return categories; }
    public LiveData<String> getSelectedCategory() { return selectedCategory; }
    public LiveData<Double> getSubtotal() { return subtotal; }
    public LiveData<Double> getDiscountAmount() { return discountAmount; }
    public LiveData<String> getDiscountLabel() { return discountLabel; }
    public LiveData<Double> getTaxableAmount() { return taxableAmount; }
    public LiveData<Double> getTax() { return tax; }
    public LiveData<Double> getTotal() { return total; }
    public LiveData<Integer> getCartItemCount() { return cartItemCount; }
    public LiveData<Boolean> getIsLoading() { return isLoading; }
    public LiveData<Boolean> getCheckoutSuccess() { return checkoutSuccess; }
    public LiveData<String> getCartError() { return cartError; }
    public LiveData<InvoiceData> getLastInvoice() { return lastInvoice; }
    public void consumeCheckoutSuccess() { checkoutSuccess.setValue(false); }
    public void consumeLastInvoice() { lastInvoice.setValue(null); }

    public void loadProducts() {
        isLoading.postValue(true);
        POSDatabase.databaseWriteExecutor.execute(() -> {
            List<String> cats = new ArrayList<>();
            cats.add("All");
            List<String> dbCats = repository.getAllCategories();
            if (dbCats != null) cats.addAll(dbCats);
            categories.postValue(cats);
            products.postValue(repository.getSellableProducts());
            isLoading.postValue(false);
        });
    }

    public void filterByCategory(String category) {
        selectedCategory.setValue(category);
        POSDatabase.databaseWriteExecutor.execute(() -> products.postValue(category == null || "All".equalsIgnoreCase(category) ? repository.getSellableProducts() : repository.getSellableProductsByCategory(category)));
    }

    public void searchProducts(String query) {
        searchQuery.setValue(query);
        POSDatabase.databaseWriteExecutor.execute(() -> products.postValue(query == null || query.trim().isEmpty() ? repository.getSellableProducts() : repository.searchSellableProducts(query.trim())));
    }

    public void addToCart(Product product) {
        if (product == null || !product.isSellable()) { cartError.setValue("Item unavailable"); return; }
        List<CartItem> current = new ArrayList<>(cartItems.getValue() != null ? cartItems.getValue() : new ArrayList<>());
        for (CartItem item : current) {
            if (item.getProduct().getId() == product.getId()) {
                if (item.getQuantity() + 1 > product.getStock()) { cartError.setValue("Exceeds available stock"); return; }
                item.setQuantity(item.getQuantity() + 1);
                cartItems.setValue(current);
                recalculate();
                return;
            }
        }
        current.add(new CartItem(product, 1));
        cartItems.setValue(current);
        recalculate();
    }

    public void removeFromCart(CartItem target) {
        List<CartItem> current = new ArrayList<>(cartItems.getValue() != null ? cartItems.getValue() : new ArrayList<>());
        current.removeIf(item -> item.getProduct().getId() == target.getProduct().getId());
        cartItems.setValue(current);
        recalculate();
    }

    public void updateCartItemQuantity(CartItem target, int newQty) {
        if (newQty <= 0) { removeFromCart(target); return; }
        if (newQty > target.getProduct().getStock()) { cartError.setValue("Exceeds available stock"); return; }
        List<CartItem> current = new ArrayList<>(cartItems.getValue() != null ? cartItems.getValue() : new ArrayList<>());
        for (CartItem item : current) if (item.getProduct().getId() == target.getProduct().getId()) { item.setQuantity(newQty); break; }
        cartItems.setValue(current);
        recalculate();
    }

    public void clearCart() { cartItems.setValue(new ArrayList<>()); invoiceBuilder.clearDiscount(); recalculate(); }
    public void applyPercentageDiscount(double p) { invoiceBuilder.setPercentageDiscount(p); recalculate(); }
    public void applyFixedDiscount(double a) { invoiceBuilder.setFixedDiscount(a); recalculate(); }
    public void removeDiscount() { invoiceBuilder.clearDiscount(); recalculate(); }
    public boolean hasDiscount() { return invoiceBuilder.hasDiscount(); }
    public int getDiscountMode() { return invoiceBuilder.getDiscountMode(); }
    public double getDiscountValue() { return invoiceBuilder.getDiscountValue(); }

    private void recalculate() {
        List<CartItem> current = cartItems.getValue() != null ? cartItems.getValue() : new ArrayList<>();
        double sub = 0.0; int count = 0;
        for (CartItem item : current) { sub += item.getProduct().getPrice() * item.getQuantity(); count += item.getQuantity(); }
        cartItemCount.setValue(count);
        subtotal.setValue(sub);
        discountAmount.setValue(invoiceBuilder.calculateDiscountAmount(sub));
        discountLabel.setValue(invoiceBuilder.getDiscountLabel());
        taxableAmount.setValue(invoiceBuilder.calculateTaxableAmount(sub));
        tax.setValue(invoiceBuilder.calculateTaxAmount(sub));
        total.setValue(invoiceBuilder.calculateTotal(sub));
    }

    public void checkout(String paymentMethod, int cashierId, String cashierName) {
        List<CartItem> snapshot = new ArrayList<>(cartItems.getValue() != null ? cartItems.getValue() : new ArrayList<>());
        if (snapshot.isEmpty()) { cartError.setValue("Cart is empty"); return; }
        isLoading.setValue(true);
        POSDatabase.databaseWriteExecutor.execute(() -> {
            try {
                InvoiceData invoice = invoiceBuilder.buildInvoice(snapshot, cashierName, cashierId);
                invoice.setPaymentMethod(paymentMethod);
                Transaction txn = invoiceBuilder.buildTransaction(invoice, paymentMethod);
                int[] ids = new int[snapshot.size()]; int[] qtys = new int[snapshot.size()];
                for (int i = 0; i < snapshot.size(); i++) { ids[i] = snapshot.get(i).getProduct().getId(); qtys[i] = snapshot.get(i).getQuantity(); }
                repository.processAtomicSale(txn, ids, qtys);
                cartItems.postValue(new ArrayList<>());
                invoiceBuilder.clearDiscount();
                cartItemCount.postValue(0); subtotal.postValue(0.0); discountAmount.postValue(0.0); tax.postValue(0.0); total.postValue(0.0);
                lastInvoice.postValue(invoice);
                checkoutSuccess.postValue(true);
                loadProducts();
            } catch (Exception e) {
                cartError.postValue(e.getMessage() != null ? e.getMessage() : "Checkout failed");
            } finally { isLoading.postValue(false); }
        });
    }
}