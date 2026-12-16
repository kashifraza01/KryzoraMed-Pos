package com.pos.premium.utils;

import android.app.Activity;
import android.content.Context;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.pos.premium.R;
import com.pos.premium.data.db.POSDatabase;
import com.pos.premium.data.model.Transaction;
import com.pos.premium.data.repository.POSRepository;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class ReceiptEditor {

    public interface OnReceiptEditCompleteListener {
        void onReceiptEdited(Transaction updatedTransaction);
        void onReceiptEditCancelled();
    }

    public static void showEditor(Activity activity, Transaction transaction,
                                   POSRepository repository, OnReceiptEditCompleteListener listener) {
        if (transaction == null) {
            Toast.makeText(activity, "No transaction to edit", Toast.LENGTH_SHORT).show();
            return;
        }

        
        List<ReceiptItem> items = parseItemsFromTransaction(transaction);
        if (items.isEmpty()) {
            Toast.makeText(activity, "No items to edit", Toast.LENGTH_SHORT).show();
            return;
        }

        View dialogView = LayoutInflater.from(activity)
                .inflate(R.layout.dialog_receipt_editor, null);
        LinearLayout itemsContainer = dialogView.findViewById(R.id.itemsContainer);
        TextView tvTransactionInfo = dialogView.findViewById(R.id.tvTransactionInfo);
        Button btnAddMoreItems = dialogView.findViewById(R.id.btnAddMoreItems);

        tvTransactionInfo.setText("Transaction: " + transaction.getTransactionId() +
                "\nDate: " + FormatUtils.formatDateTime(transaction.getCreatedAt()) +
                "\nTap 'Add Items' to add more medicines");

        
        List<EditText> quantityInputs = new ArrayList<>();
        List<ReceiptItem> visibleItems = new ArrayList<>();
        List<Button> removeButtons = new ArrayList<>();
        List<TextView> itemInfoTexts = new ArrayList<>();
        List<View> itemRows = new ArrayList<>();

        
        final Runnable[] refreshItemsHolder = new Runnable[1];
        refreshItemsHolder[0] = () -> {
            itemsContainer.removeAllViews();
            quantityInputs.clear();
            visibleItems.clear();
            removeButtons.clear();
            itemInfoTexts.clear();
            itemRows.clear();

            for (int i = 0; i < items.size(); i++) {
                ReceiptItem item = items.get(i);
                if (item.isNewItem() && item.isRemoved()) continue; 

                View itemRow = LayoutInflater.from(activity)
                        .inflate(R.layout.item_receipt_editor_row, null);
                itemRows.add(itemRow);

                TextView tvItemName = itemRow.findViewById(R.id.tvItemName);
                EditText etQuantity = itemRow.findViewById(R.id.etQuantity);
                TextView tvPriceInfo = itemRow.findViewById(R.id.tvPriceInfo);
                Button btnRemove = itemRow.findViewById(R.id.btnRemove);

                tvItemName.setText(item.getProductName() + (item.isNewItem() ? " (NEW)" : ""));
                etQuantity.setText(String.valueOf(item.getQuantity()));
                tvPriceInfo.setText(FormatUtils.formatCurrency(item.getUnitPrice()) + " x " +
                        item.getQuantity() + " = " + FormatUtils.formatCurrency(item.getLineTotal()));

                quantityInputs.add(etQuantity);
                visibleItems.add(item);
                removeButtons.add(btnRemove);
                itemInfoTexts.add(tvPriceInfo);

                
                btnRemove.setOnClickListener(v -> {
                    if (item.isNewItem()) {
                        
                        items.remove(item);
                        refreshItemsHolder[0].run();
                        Toast.makeText(activity, item.getProductName() + " removed",
                                Toast.LENGTH_SHORT).show();
                    } else {
                        
                        item.setRemoved(true);
                        itemRow.setAlpha(0.4f);
                        etQuantity.setEnabled(false);
                        btnRemove.setText("Removed");
                        btnRemove.setEnabled(false);
                        Toast.makeText(activity, item.getProductName() + " marked for removal",
                                Toast.LENGTH_SHORT).show();
                    }
                });

                
                etQuantity.setOnFocusChangeListener((v, hasFocus) -> {
                    if (!hasFocus) {
                        updateItemInfo(item, etQuantity, tvPriceInfo, activity);
                    }
                });

                itemsContainer.addView(itemRow);
            }
        };

        
        refreshItemsHolder[0].run();

        
        btnAddMoreItems.setOnClickListener(v -> {
            showAddItemDialog(activity, repository, newItem -> {
                if (newItem != null) {
                    items.add(newItem);
                    refreshItemsHolder[0].run();
                    Toast.makeText(activity, newItem.getProductName() + " added to receipt",
                            Toast.LENGTH_SHORT).show();
                }
            });
        });

        
        MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(activity,
                com.google.android.material.R.style.ThemeOverlay_Material3_MaterialAlertDialog)
                .setTitle("Edit Receipt Items")
                .setView(dialogView)
                .setPositiveButton("Save Changes", null)
                .setNegativeButton("Cancel", (d, w) -> {
                    if (listener != null) listener.onReceiptEditCancelled();
                });

        AlertDialog dialog = builder.show();

        
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            
            for (int i = 0; i < quantityInputs.size(); i++) {
                EditText et = quantityInputs.get(i);
                ReceiptItem item = visibleItems.get(i);
                if (!item.isRemoved()) {
                    try {
                        int newQty = Integer.parseInt(et.getText().toString().trim());
                        if (newQty <= 0) {
                            et.setError("Quantity must be at least 1");
                            return;
                        }
                        item.setQuantity(newQty);
                    } catch (NumberFormatException e) {
                        et.setError("Invalid quantity");
                        return;
                    }
                }
            }

            
            processReceiptEdit(activity, transaction, items, repository, listener, dialog);
        });
    }

    private static void showAddItemDialog(Activity activity, POSRepository repository,
                                          OnNewItemAddedListener listener) {
        
        POSDatabase.databaseWriteExecutor.execute(() -> {
            try {
                List<com.pos.premium.data.model.Product> products = repository.getAllProducts();
                List<com.pos.premium.data.model.Product> availableProducts = new ArrayList<>();

                
                for (com.pos.premium.data.model.Product p : products) {
                    if (p.getStock() > 0 && p.isAvailable()) {
                        availableProducts.add(p);
                    }
                }

                
                activity.runOnUiThread(() -> {
                    if (availableProducts.isEmpty()) {
                        Toast.makeText(activity, "No products available in stock", Toast.LENGTH_LONG).show();
                        return;
                    }

                    
                    String[] productNames = new String[availableProducts.size()];
                    for (int i = 0; i < availableProducts.size(); i++) {
                        com.pos.premium.data.model.Product p = availableProducts.get(i);
                        productNames[i] = p.getName() + " (Stock: " + p.getStock() + ") - " +
                                FormatUtils.formatCurrency(p.getPrice());
                    }

                    
                    new MaterialAlertDialogBuilder(activity)
                            .setTitle("Select Medicine to Add")
                            .setItems(productNames, (dialog, which) -> {
                                com.pos.premium.data.model.Product selected = availableProducts.get(which);

                                
                                EditText etQty = new EditText(activity);
                                etQty.setInputType(InputType.TYPE_CLASS_NUMBER);
                                etQty.setHint("Enter quantity (max " + selected.getStock() + ")");
                                etQty.setText("1");
                                int pad = (int) (activity.getResources().getDisplayMetrics().density * 16);
                                etQty.setPadding(pad, pad, pad, pad);

                                new MaterialAlertDialogBuilder(activity)
                                        .setTitle("Quantity for " + selected.getName())
                                        .setMessage("Available stock: " + selected.getStock())
                                        .setView(etQty)
                                        .setPositiveButton("Add", (d2, w2) -> {
                                            try {
                                                int qty = Integer.parseInt(etQty.getText().toString().trim());
                                                if (qty <= 0) {
                                                    Toast.makeText(activity, "Quantity must be at least 1",
                                                            Toast.LENGTH_SHORT).show();
                                                    return;
                                                }
                                                if (qty > selected.getStock()) {
                                                    Toast.makeText(activity, "Not enough stock. Available: " +
                                                            selected.getStock(), Toast.LENGTH_SHORT).show();
                                                    return;
                                                }

                                                
                                                ReceiptItem newItem = new ReceiptItem(
                                                        selected.getId(),
                                                        selected.getName(),
                                                        qty,
                                                        selected.getPrice(),
                                                        selected.getPurchasePrice()
                                                );
                                                newItem.setNewItem(true);
                                                listener.onNewItemAdded(newItem);

                                            } catch (NumberFormatException e) {
                                                Toast.makeText(activity, "Invalid quantity",
                                                        Toast.LENGTH_SHORT).show();
                                            }
                                        })
                                        .setNegativeButton("Cancel", null)
                                        .show();
                            })
                            .setNegativeButton("Cancel", null)
                            .show();
                });
            } catch (Exception e) {
                activity.runOnUiThread(() ->
                        Toast.makeText(activity, "Error loading products: " + e.getMessage(),
                                Toast.LENGTH_LONG).show());
            }
        });
    }

    private interface OnNewItemAddedListener {
        void onNewItemAdded(ReceiptItem newItem);
    }

    private static void updateItemInfo(ReceiptItem item, EditText etQuantity,
                                        TextView tvPriceInfo, Context context) {
        try {
            int newQty = Integer.parseInt(etQuantity.getText().toString().trim());
            if (newQty > 0) {
                item.setQuantity(newQty);
                tvPriceInfo.setText(FormatUtils.formatCurrency(item.getUnitPrice()) + " x " +
                        item.getQuantity() + " = " + FormatUtils.formatCurrency(item.getLineTotal()));
            }
        } catch (NumberFormatException e) {
            Toast.makeText(context, "Invalid quantity", Toast.LENGTH_SHORT).show();
        }
    }

    private static List<ReceiptItem> parseItemsFromTransaction(Transaction transaction) {
        List<ReceiptItem> items = new ArrayList<>();
        String itemsJson = transaction.getItemsSummary();

        if (itemsJson == null || itemsJson.isEmpty()) {
            return items;
        }

        try {
            JSONArray jsonArray = new JSONArray(itemsJson);
            for (int i = 0; i < jsonArray.length(); i++) {
                JSONObject obj = jsonArray.getJSONObject(i);
                
                int productId = obj.optInt("productId", 0);
                String productName = obj.has("productName") ? obj.optString("productName", "Unknown")
                        : obj.optString("name", "Unknown");
                int quantity = obj.has("quantity") ? obj.optInt("quantity", 1)
                        : obj.optInt("qty", 1);
                double unitPrice = obj.has("unitPrice") ? obj.optDouble("unitPrice", 0)
                        : obj.optDouble("price", 0);
                double unitCost = obj.has("unitCost") ? obj.optDouble("unitCost", 0)
                        : obj.optDouble("cost", 0);

                items.add(new ReceiptItem(productId, productName, quantity, unitPrice, unitCost));
            }
        } catch (JSONException e) {
            e.printStackTrace();
        }

        return items;
    }

    private static void processReceiptEdit(Context context, Transaction transaction,
                                           List<ReceiptItem> items, POSRepository repository,
                                           OnReceiptEditCompleteListener listener, AlertDialog dialog) {
        
        List<ReceiptItem> activeItems = new ArrayList<>();
        List<ReceiptItem> removedItems = new ArrayList<>();

        for (ReceiptItem item : items) {
            if (item.isRemoved() || item.getQuantity() <= 0) {
                removedItems.add(item);
            } else {
                activeItems.add(item);
            }
        }

        if (activeItems.isEmpty()) {
            Toast.makeText(context, "Cannot save: No items remaining",
                    Toast.LENGTH_LONG).show();
            return;
        }

        
        List<ReceiptItem> originalItems = parseItemsFromTransaction(transaction);

        
        POSDatabase.databaseWriteExecutor.execute(() -> {
            try {
                
                
                for (ReceiptItem original : originalItems) {
                    ReceiptItem updated = findItemById(activeItems, original.getProductId());

                    if (updated == null || updated.isRemoved()) {
                        
                        restoreStock(repository, original.getProductId(), original.getQuantity());
                    } else if (updated.getQuantity() < original.getQuantity()) {
                        
                        int diff = original.getQuantity() - updated.getQuantity();
                        restoreStock(repository, original.getProductId(), diff);
                    } else if (updated.getQuantity() > original.getQuantity()) {
                        
                        int diff = updated.getQuantity() - original.getQuantity();
                        deductStock(repository, original.getProductId(), diff);
                    }
                }

                
                for (ReceiptItem item : activeItems) {
                    if (item.isNewItem()) {
                        
                        deductStock(repository, item.getProductId(), item.getQuantity());
                    }
                }

                
                JSONArray newItemsJson = new JSONArray();
                double newSubtotal = 0;
                double newCostTotal = 0;
                int newItemCount = 0;

                for (ReceiptItem item : activeItems) {
                    JSONObject obj = new JSONObject();
                    obj.put("productId", item.getProductId());
                    obj.put("productName", item.getProductName());
                    obj.put("quantity", item.getQuantity());
                    obj.put("unitPrice", item.getUnitPrice());
                    obj.put("unitCost", item.getUnitCost());
                    obj.put("lineTotal", item.getLineTotal());
                    obj.put("lineProfit", item.getLineProfit());
                    newItemsJson.put(obj);

                    newSubtotal += item.getLineTotal();
                    newCostTotal += item.getLineCost();
                    newItemCount += item.getQuantity();
                }

                
                double discountAmount = transaction.getDiscountAmount();
                ShopSettingsManager shopMgr = new ShopSettingsManager(context);
                double taxRate = shopMgr.getTaxRate();
                double taxableAmount = Math.max(0, newSubtotal - discountAmount);
                double taxAmount = taxableAmount * taxRate;
                double newTotal = taxableAmount + taxAmount;
                double newProfit = newSubtotal - newCostTotal - discountAmount;

                
                transaction.setItemsSummary(newItemsJson.toString());
                transaction.setSubtotal(newSubtotal);
                transaction.setCostTotal(newCostTotal);
                transaction.setProfitAmount(newProfit);
                transaction.setTaxAmount(taxAmount);
                transaction.setTotalAmount(newTotal);
                transaction.setItemCount(newItemCount);

                
                repository.updateTransaction(transaction);

                
                String newReceiptContent = generateUpdatedReceiptContent(context, transaction, activeItems);
                ReceiptArchive.save(context, transaction.getTransactionId(), newReceiptContent);

                
                if (context instanceof Activity) {
                    ((Activity) context).runOnUiThread(() -> {
                        Toast.makeText(context, "✓ Receipt updated successfully",
                                Toast.LENGTH_SHORT).show();
                        dialog.dismiss();
                        if (listener != null) {
                            listener.onReceiptEdited(transaction);
                        }
                    });
                }

            } catch (Exception e) {
                e.printStackTrace();
                if (context instanceof Activity) {
                    ((Activity) context).runOnUiThread(() -> {
                        Toast.makeText(context, "Error updating receipt: " + e.getMessage(),
                                Toast.LENGTH_LONG).show();
                    });
                }
            }
        });
    }

    private static ReceiptItem findItemById(List<ReceiptItem> items, int productId) {
        for (ReceiptItem item : items) {
            if (item.getProductId() == productId) {
                return item;
            }
        }
        return null;
    }

    private static void restoreStock(POSRepository repository, int productId, int quantity) {
        try {
            com.pos.premium.data.model.Product product = repository.getProductById(productId);
            if (product != null) {
                product.setStock(product.getStock() + quantity);
                repository.updateProduct(product);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void deductStock(POSRepository repository, int productId, int quantity) {
        try {
            com.pos.premium.data.model.Product product = repository.getProductById(productId);
            if (product != null) {
                int newStock = Math.max(0, product.getStock() - quantity);
                product.setStock(newStock);
                repository.updateProduct(product);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static String generateUpdatedReceiptContent(Context context, Transaction txn,
                                                          List<ReceiptItem> items) {
        StringBuilder sb = new StringBuilder();
        sb.append("════════════════════════════════\n");
        sb.append("     KRYZORA MED POS\n");
        sb.append("      (EDITED RECEIPT)\n");
        sb.append("════════════════════════════════\n");
        sb.append("Invoice: ").append(txn.getTransactionId()).append('\n');
        sb.append("Date:    ").append(FormatUtils.formatDateTime(txn.getCreatedAt())).append('\n');
        sb.append("Cashier: ")
                .append(txn.getCashierName() != null ? txn.getCashierName() : "-").append('\n');
        sb.append("────────────────────────────────\n");

        sb.append("ITEMS:\n");
        for (ReceiptItem item : items) {
            sb.append(item.getProductName()).append('\n');
            sb.append("  ").append(FormatUtils.formatCurrency(item.getUnitPrice()))
                    .append(" x ").append(item.getQuantity())
                    .append(" = ").append(FormatUtils.formatCurrency(item.getLineTotal()))
                    .append('\n');
        }

        sb.append("────────────────────────────────\n");
        sb.append("Items:    ").append(items.size()).append(" types\n");
        sb.append("Total Qty: ").append(calculateTotalQuantity(items)).append('\n');
        sb.append("Subtotal: ").append(FormatUtils.formatCurrency(txn.getSubtotal())).append('\n');

        if (txn.getDiscountAmount() > 0) {
            sb.append("Discount: ")
                    .append(FormatUtils.formatNegativeCurrency(txn.getDiscountAmount()))
                    .append('\n');
        }
        if (txn.getTaxAmount() > 0) {
            sb.append("GST:      ")
                    .append(FormatUtils.formatCurrency(txn.getTaxAmount())).append('\n');
        }
        sb.append("TOTAL:    ")
                .append(FormatUtils.formatCurrency(txn.getTotalAmount())).append('\n');
        sb.append("Payment:  ")
                .append(txn.getPaymentMethod() != null ? txn.getPaymentMethod() : "-").append('\n');
        if (txn.getWalletTid() != null && !txn.getWalletTid().isEmpty()) {
            sb.append("Phone:    ").append(txn.getWalletTid()).append('\n');
        }
        sb.append("════════════════════════════════\n");
        sb.append("     Powered by Kryzora\n");
        sb.append("      Contact: 03202091747\n");
        sb.append("════════════════════════════════\n");

        return sb.toString();
    }

    private static int calculateTotalQuantity(List<ReceiptItem> items) {
        int total = 0;
        for (ReceiptItem item : items) {
            total += item.getQuantity();
        }
        return total;
    }
}
