package com.pos.premium.ui.products;

import android.app.DatePickerDialog;
import android.content.Context;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Toast;

import androidx.annotation.Nullable;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.materialswitch.MaterialSwitch;
import com.google.android.material.textfield.TextInputEditText;
import com.pos.premium.R;
import com.pos.premium.data.db.POSDatabase;
import com.pos.premium.data.model.Product;
import com.pos.premium.data.repository.POSRepository;
import com.pos.premium.utils.FormatUtils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.List;

public final class ProductEditDialog {

    public interface OnProductSavedListener {
        void onProductSaved(Product product, boolean isNew);
    }

    private ProductEditDialog() {}

    public static void show(Context context, @Nullable Product existing,
                            OnProductSavedListener listener) {

        View view = LayoutInflater.from(context)
                .inflate(R.layout.dialog_edit_product, null);

        TextInputEditText name        = view.findViewById(R.id.inputMedName);
        TextInputEditText strength    = view.findViewById(R.id.inputMedStrength);
        TextInputEditText dosageForm  = view.findViewById(R.id.inputMedDosageForm);
        TextInputEditText manufacturer= view.findViewById(R.id.inputMedManufacturer);
        TextInputEditText price       = view.findViewById(R.id.inputMedPrice);
        TextInputEditText cost        = view.findViewById(R.id.inputMedCost);
        TextInputEditText stock       = view.findViewById(R.id.inputMedStock);
        TextInputEditText lowStock    = view.findViewById(R.id.inputMedLowStock);
        TextInputEditText batch       = view.findViewById(R.id.inputMedBatch);
        AutoCompleteTextView category = view.findViewById(R.id.inputMedCategory);
        TextInputEditText barcode     = view.findViewById(R.id.inputMedBarcode);
        MaterialButton    btnExpiry   = view.findViewById(R.id.btnPickExpiry);
        MaterialSwitch    rxSwitch    = view.findViewById(R.id.switchMedRx);

        
        setupCategoryDropdown(context, category, existing != null ? existing.getCategory() : null);

        final long[] pickedExpiry = {existing != null ? existing.getExpiryDate() : 0L};
        if (pickedExpiry[0] > 0) {
            btnExpiry.setText("📅  Expiry: " + FormatUtils.formatDate(pickedExpiry[0]));
        }

        if (existing != null) {
            name.setText(existing.getName());
            strength.setText(existing.getStrength());
            dosageForm.setText(existing.getDosageForm());
            manufacturer.setText(existing.getManufacturer());
            price.setText(String.valueOf(existing.getPrice()));
            cost.setText(String.valueOf(existing.getPurchasePrice()));
            stock.setText(String.valueOf(existing.getStock()));
            lowStock.setText(String.valueOf(existing.getLowStockThreshold()));
            batch.setText(existing.getBatchNumber());
            category.setText(existing.getCategory());
            barcode.setText(existing.getBarcode());
            rxSwitch.setChecked(existing.isRequiresPrescription());
        } else {
            lowStock.setText("10");
            category.setText("Analgesics");
        }

        btnExpiry.setOnClickListener(v -> {
            Calendar c = Calendar.getInstance();
            if (pickedExpiry[0] > 0) c.setTimeInMillis(pickedExpiry[0]);
            new DatePickerDialog(context, (picker, year, month, day) -> {
                Calendar picked = Calendar.getInstance();
                picked.set(year, month, day, 23, 59, 59);
                pickedExpiry[0] = picked.getTimeInMillis();
                btnExpiry.setText("📅  Expiry: " + FormatUtils.formatDate(pickedExpiry[0]));
            }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
        });

        String title = existing == null ? "💊  Add medicine" : "✏  Edit medicine";

        
        androidx.appcompat.app.AlertDialog dialog = new MaterialAlertDialogBuilder(context,
                com.google.android.material.R.style.ThemeOverlay_Material3_MaterialAlertDialog)
                .setTitle(title)
                .setView(view)
                .setPositiveButton("Save", null)
                .setNegativeButton("Cancel", null)
                .show();
        dialog.getButton(androidx.appcompat.app.AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String n = textOf(name);
            if (TextUtils.isEmpty(n)) {
                name.setError("Required");
                return;
            }
            double pr = parseDouble(textOf(price), -1);
            if (pr < 0) {
                price.setError("Required");
                return;
            }
            int st = parseInt(textOf(stock), -1);
            if (st < 0) {
                stock.setError("Required");
                return;
            }

            Product product = existing != null ? existing : new Product();
            product.setName(n);
            product.setStrength(textOf(strength));
            product.setDosageForm(textOf(dosageForm));
            product.setManufacturer(textOf(manufacturer));
            product.setPrice(pr);
            product.setPurchasePrice(parseDouble(textOf(cost), 0));
            product.setStock(st);
            product.setLowStockThreshold(parseInt(textOf(lowStock), 10));
            product.setBatchNumber(textOf(batch));
            String cat = category.getText() != null ? category.getText().toString().trim() : "";
            product.setCategory(TextUtils.isEmpty(cat) ? "Other" : cat);
            product.setBarcode(textOf(barcode));
            product.setExpiryDate(pickedExpiry[0]);
            product.setRequiresPrescription(rxSwitch.isChecked());
            product.setAvailable(true);
            product.setUpdatedAt(System.currentTimeMillis());

            listener.onProductSaved(product, existing == null);
            dialog.dismiss();
            Toast.makeText(context,
                    existing == null ? "✓ Medicine added" : "✓ Medicine updated",
                    Toast.LENGTH_SHORT).show();
        });
    }

    private static void setupCategoryDropdown(Context context, AutoCompleteTextView categoryView, String currentCategory) {
        
        List<String> defaultCategories = Arrays.asList(
                "Analgesics", "Antibiotics", "Antiseptics", "Cardiac", "Dermatology",
                "Diabetes", "Gastrointestinal", "Multivitamins", "Ophthalmic", "Respiratory",
                "Supplements", "Surgical", "Other"
        );

        
        POSRepository repo = new POSRepository(context.getApplicationContext());
        POSDatabase.databaseWriteExecutor.execute(() -> {
            List<String> dbCategories = repo.getAllCategories();
            List<String> allCategories = new ArrayList<>();

            
            allCategories.addAll(defaultCategories);

            
            for (String cat : dbCategories) {
                if (!allCategories.contains(cat)) {
                    allCategories.add(cat);
                }
            }

            
            java.util.Collections.sort(allCategories);

            
            if (context instanceof android.app.Activity) {
                ((android.app.Activity) context).runOnUiThread(() -> {
                    ArrayAdapter<String> adapter = new ArrayAdapter<>(
                            context, android.R.layout.simple_dropdown_item_1line, allCategories);
                    categoryView.setAdapter(adapter);

                    
                    if (currentCategory != null && !currentCategory.isEmpty()) {
                        categoryView.setText(currentCategory, false);
                    } else {
                        
                        if (!allCategories.isEmpty()) {
                            categoryView.setText(allCategories.get(0), false);
                        }
                    }
                });
            }
        });
    }

    private static String textOf(TextInputEditText e) {
        return e.getText() != null ? e.getText().toString().trim() : "";
    }
    private static double parseDouble(String s, double def) {
        try { return s.isEmpty() ? def : Double.parseDouble(s); }
        catch (NumberFormatException ex) { return def; }
    }
    private static int parseInt(String s, int def) {
        try { return s.isEmpty() ? def : Integer.parseInt(s); }
        catch (NumberFormatException ex) { return def; }
    }
}
