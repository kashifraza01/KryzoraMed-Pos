package com.pos.premium.ui.pos;

import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.*;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.button.MaterialButtonToggleGroup;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.pos.premium.R;
import com.pos.premium.data.model.*;
import com.pos.premium.printer.PrinterDialogHelper;
import com.pos.premium.ui.adapters.CategoryChipAdapter;
import com.pos.premium.ui.adapters.ProductAdapter;
import com.pos.premium.utils.*;
import java.util.List;

public class POSFragment extends Fragment implements ProductAdapter.OnProductClickListener, CategoryChipAdapter.OnCategorySelectedListener {
    private POSViewModel viewModel;
    private ProductAdapter productAdapter;
    private CategoryChipAdapter categoryAdapter;
    private SessionManager sessionManager;
    private MaterialCardView cartSummaryBar;
    private TextView cartItemCountText, cartTotalText;
    private PrinterDialogHelper printerHelper;
    private final Handler searchHandler = new Handler(Looper.getMainLooper());
    private Runnable searchRunnable;

    public POSFragment() {}

    @Nullable @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_pos, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        sessionManager = new SessionManager(requireContext());
        printerHelper = new PrinterDialogHelper(requireActivity());
        viewModel = new ViewModelProvider(this).get(POSViewModel.class);

        RecyclerView prodRecycler = view.findViewById(R.id.productsRecycler);
        productAdapter = new ProductAdapter(this);
        prodRecycler.setLayoutManager(new GridLayoutManager(requireContext(), 2));
        prodRecycler.setAdapter(productAdapter);

        RecyclerView catRecycler = view.findViewById(R.id.categoriesRecycler);
        categoryAdapter = new CategoryChipAdapter(this);
        catRecycler.setLayoutManager(new LinearLayoutManager(requireContext(), LinearLayoutManager.HORIZONTAL, false));
        catRecycler.setAdapter(categoryAdapter);

        TextInputEditText searchInput = view.findViewById(R.id.searchInput);
        if (searchInput != null) {
            searchInput.addTextChangedListener(new TextWatcher() {
                @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                    if (searchRunnable != null) searchHandler.removeCallbacks(searchRunnable);
                    searchRunnable = () -> viewModel.searchProducts(s != null ? s.toString() : "");
                    searchHandler.postDelayed(searchRunnable, 200L);
                }
                @Override public void afterTextChanged(Editable s) {}
            });
        }

        cartSummaryBar = view.findViewById(R.id.cartSummaryBar);
        cartItemCountText = view.findViewById(R.id.cartItemCountText);
        cartTotalText = view.findViewById(R.id.cartTotalText);
        if (cartSummaryBar != null) {
            cartSummaryBar.setOnClickListener(v -> showCheckoutDialog());
            cartSummaryBar.setOnLongClickListener(v -> { showClearCartConfirmation(); return true; });
        }

        viewModel.getProducts().observe(getViewLifecycleOwner(), list -> productAdapter.submitList(list));
        viewModel.getCategories().observe(getViewLifecycleOwner(), cats -> categoryAdapter.setCategories(cats));
        viewModel.getCartItemCount().observe(getViewLifecycleOwner(), count -> {
            int qty = count != null ? count : 0;
            if (cartSummaryBar != null) cartSummaryBar.setVisibility(qty > 0 ? View.VISIBLE : View.GONE);
            if (cartItemCountText != null) cartItemCountText.setText(qty + (qty == 1 ? " Item" : " Items"));
        });
        viewModel.getTotal().observe(getViewLifecycleOwner(), tot -> {
            if (cartTotalText != null) cartTotalText.setText(FormatUtils.formatCurrency(tot != null ? tot : 0.0));
        });
        viewModel.getCheckoutSuccess().observe(getViewLifecycleOwner(), ok -> {
            if (Boolean.TRUE.equals(ok)) {
                viewModel.consumeCheckoutSuccess();
                Toast.makeText(requireContext(), "Bill completed & stock updated", Toast.LENGTH_SHORT).show();
            }
        });
        viewModel.getLastInvoice().observe(getViewLifecycleOwner(), inv -> {
            if (inv != null) {
                viewModel.consumeLastInvoice();
                showInvoiceDialog(inv);
            }
        });
        viewModel.getCartError().observe(getViewLifecycleOwner(), err -> {
            if (err != null && !err.isEmpty()) Toast.makeText(requireContext(), err, Toast.LENGTH_SHORT).show();
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        if (viewModel != null) viewModel.loadProducts();
    }

    private void showClearCartConfirmation() {
        new AlertDialog.Builder(requireContext())
                .setTitle("Clear Cart")
                .setMessage("Remove all items from current bill?")
                .setPositiveButton("Clear", (d, w) -> viewModel.clearCart())
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override public void onProductClick(Product product) { viewModel.addToCart(product); Toast.makeText(requireContext(), "Added " + product.getName(), Toast.LENGTH_SHORT).show(); }
    @Override public void onAddToCartClick(Product product) { onProductClick(product); }
    @Override public void onCategorySelected(String category) { viewModel.filterByCategory(category); }

    private void showCheckoutDialog() {
        List<CartItem> items = viewModel.getCartItems().getValue();
        if (items == null || items.isEmpty()) return;
        View dv = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_checkout, null);
        AlertDialog dialog = new AlertDialog.Builder(requireContext()).setView(dv).create();
        LinearLayout container = dv.findViewById(R.id.invoiceItemsContainer);
        TextView subText = dv.findViewById(R.id.dialogSubtotal);
        TextView taxText = dv.findViewById(R.id.dialogTax);
        TextView totalText = dv.findViewById(R.id.dialogTotal);
        View discountRow = dv.findViewById(R.id.discountRow);
        TextView discountAmountText = dv.findViewById(R.id.dialogDiscountAmount);
        MaterialButtonToggleGroup discountToggle = dv.findViewById(R.id.discountTypeToggle);
        TextInputLayout discountLayout = dv.findViewById(R.id.discountInputLayout);
        TextInputEditText discountInput = dv.findViewById(R.id.discountValueInput);
        MaterialButtonToggleGroup paymentToggle = dv.findViewById(R.id.paymentMethodToggle);
        MaterialButton completeBtn = dv.findViewById(R.id.btnCompleteBilling);

        final Runnable[] renderAll = new Runnable[1];
        renderAll[0] = () -> {
            List<CartItem> latest = viewModel.getCartItems().getValue();
            if (latest == null || latest.isEmpty()) {
                dialog.dismiss();
                return;
            }
            if (container != null) {
                container.removeAllViews();
                for (CartItem item : latest) {
                    LinearLayout row = new LinearLayout(requireContext());
                    row.setOrientation(LinearLayout.HORIZONTAL);
                    row.setGravity(Gravity.CENTER_VERTICAL);
                    row.setPadding(0, 8, 0, 8);

                    TextView label = new TextView(requireContext());
                    label.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                    label.setText(item.getProduct().getName() + "\n" + FormatUtils.formatCurrency(item.getProduct().getPrice() * item.getQuantity()));
                    label.setTextColor(Color.parseColor("#0F172A"));
                    label.setTextSize(13f);

                    Button btnMinus = new Button(requireContext());
                    btnMinus.setText("-");
                    btnMinus.setMinimumWidth(0);
                    btnMinus.setMinWidth(84);
                    btnMinus.setOnClickListener(v -> {
                        viewModel.updateCartItemQuantity(item, item.getQuantity() - 1);
                        renderAll[0].run();
                    });

                    TextView qtyTxt = new TextView(requireContext());
                    qtyTxt.setText(" " + item.getQuantity() + " ");
                    qtyTxt.setTextColor(Color.parseColor("#0F172A"));
                    qtyTxt.setTextSize(14f);

                    Button btnPlus = new Button(requireContext());
                    btnPlus.setText("+");
                    btnPlus.setMinimumWidth(0);
                    btnPlus.setMinWidth(84);
                    btnPlus.setOnClickListener(v -> {
                        viewModel.updateCartItemQuantity(item, item.getQuantity() + 1);
                        renderAll[0].run();
                    });

                    row.addView(label);
                    row.addView(btnMinus);
                    row.addView(qtyTxt);
                    row.addView(btnPlus);
                    container.addView(row);
                }
            }
            if (subText != null) subText.setText(FormatUtils.formatCurrency(viewModel.getSubtotal().getValue() != null ? viewModel.getSubtotal().getValue() : 0.0));
            if (taxText != null) taxText.setText(FormatUtils.formatCurrency(viewModel.getTax().getValue() != null ? viewModel.getTax().getValue() : 0.0));
            if (totalText != null) totalText.setText(FormatUtils.formatCurrency(viewModel.getTotal().getValue() != null ? viewModel.getTotal().getValue() : 0.0));
            double disc = viewModel.getDiscountAmount().getValue() != null ? viewModel.getDiscountAmount().getValue() : 0.0;
            if (discountRow != null) discountRow.setVisibility(disc > 0 ? View.VISIBLE : View.GONE);
            if (discountAmountText != null) discountAmountText.setText("-" + FormatUtils.formatCurrency(disc));
        };

        if (discountToggle != null) {
            discountToggle.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
                if (!isChecked) return;
                if (checkedId == R.id.btnDiscountNone) {
                    if (discountLayout != null) discountLayout.setVisibility(View.GONE);
                    viewModel.removeDiscount();
                } else if (discountLayout != null) {
                    discountLayout.setVisibility(View.VISIBLE);
                }
                renderAll[0].run();
            });
        }

        if (discountInput != null) {
            discountInput.addTextChangedListener(new TextWatcher() {
                @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                    double val = 0.0;
                    try { val = Double.parseDouble(s.toString()); } catch (Exception ignored) {}
                    if (discountToggle != null && discountToggle.getCheckedButtonId() == R.id.btnDiscountPercent) viewModel.applyPercentageDiscount(val);
                    else if (discountToggle != null && discountToggle.getCheckedButtonId() == R.id.btnDiscountFixed) viewModel.applyFixedDiscount(val);
                    renderAll[0].run();
                }
                @Override public void afterTextChanged(Editable s) {}
            });
        }

        renderAll[0].run();

        if (completeBtn != null) {
            completeBtn.setOnClickListener(v -> {
                String method = "Cash";
                if (paymentToggle != null) {
                    int id = paymentToggle.getCheckedButtonId();
                    if (id == R.id.btnPayEasypaisa) method = "Easypaisa";
                    else if (id == R.id.btnPayJazzcash) method = "JazzCash";
                    else if (id == R.id.btnPayCard) method = "Card";
                }
                viewModel.checkout(method, sessionManager.getUserId(), sessionManager.getDisplayName());
                dialog.dismiss();
            });
        }
        dialog.show();
    }

    private void showInvoiceDialog(InvoiceData invoice) {
        View view = LayoutInflater.from(requireContext()).inflate(R.layout.dialog_invoice, null);
        TextView receiptText = view.findViewById(R.id.receiptText);
        ImageView logo = view.findViewById(R.id.receiptLogoImage);
        ShopSettingsManager settings = new ShopSettingsManager(requireContext());
        if (logo != null && settings.hasLogo() && settings.getLogoBitmap() != null) {
            logo.setVisibility(View.VISIBLE);
            logo.setImageBitmap(settings.getLogoBitmap());
        }
        if (receiptText != null) receiptText.setText(invoice.toPrintableReceipt());
        new AlertDialog.Builder(requireContext())
                .setTitle("Invoice Receipt")
                .setView(view)
                .setPositiveButton("Print", (d, w) -> printerHelper.printInvoice(invoice))
                .setNegativeButton("Done", (d, w) -> d.dismiss())
                .show();
    }
}