package com.pos.premium.utils;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.content.FileProvider;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.pos.premium.R;
import com.pos.premium.data.model.Transaction;
import com.pos.premium.data.repository.POSRepository;

import java.io.File;

public final class ReceiptViewer {

    private ReceiptViewer() {}

    public static void show(Context context, Transaction txn) {
        if (txn == null) return;

        String content = ReceiptArchive.load(context, txn.getTransactionId());
        if (content == null || content.isEmpty()) {
            content = buildFallbackSummary(txn);
        }
        final String initialContent = content;

        View dialogView = LayoutInflater.from(context)
                .inflate(R.layout.dialog_invoice, null);
        TextView receiptText = dialogView.findViewById(R.id.receiptText);
        receiptText.setText(initialContent);

        
        ImageView logoImage = dialogView.findViewById(R.id.receiptLogoImage);
        ShopSettingsManager shopSettings = new ShopSettingsManager(context);
        Bitmap logoBitmap = shopSettings.getLogoBitmap();
        if (logoBitmap != null && logoImage != null) {
            logoImage.setImageBitmap(logoBitmap);
            logoImage.setVisibility(View.VISIBLE);
        }

        File file = ReceiptArchive.getReceiptFile(context, txn.getTransactionId());
        String subtitle = (file != null && file.exists())
                ? "Saved at: " + file.getAbsolutePath()
                : "(Not archived — showing summary)";

        new MaterialAlertDialogBuilder(context,
                com.google.android.material.R.style.ThemeOverlay_Material3_MaterialAlertDialog)
                .setTitle("🧾 " + txn.getTransactionId())
                .setMessage(subtitle)
                .setView(dialogView)
                .setPositiveButton("Close", null)
                .setNeutralButton("Edit Items", (d, w) -> {
                    if (context instanceof Activity) {
                        POSRepository repository = new POSRepository(((Activity) context).getApplication());
                        ReceiptEditor.showEditor((Activity) context, txn, repository,
                                new ReceiptEditor.OnReceiptEditCompleteListener() {
                                    @Override
                                    public void onReceiptEdited(Transaction updatedTransaction) {
                                        
                                        show(context, updatedTransaction);
                                    }
                                    @Override
                                    public void onReceiptEditCancelled() {}
                                });
                    }
                })
                .setNegativeButton("Share", (d, w) -> shareReceipt(context, txn, initialContent))
                .show();
    }

    

    private static void showEditor(Context context, Transaction txn, String currentContent) {
        EditText editor = new EditText(context);
        editor.setInputType(InputType.TYPE_CLASS_TEXT
                | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        editor.setTypeface(android.graphics.Typeface.MONOSPACE);
        editor.setTextSize(11f);
        editor.setText(currentContent);
        int pad = (int) (context.getResources().getDisplayMetrics().density * 12);
        editor.setPadding(pad, pad, pad, pad);

        new MaterialAlertDialogBuilder(context,
                com.google.android.material.R.style.ThemeOverlay_Material3_MaterialAlertDialog)
                .setTitle("✏ Edit receipt — " + txn.getTransactionId())
                .setMessage("You can correct customer/doctor names or notes. Totals are not changed.")
                .setView(editor)
                .setPositiveButton("Save", (d, w) -> {
                    String edited = editor.getText() != null
                            ? editor.getText().toString() : "";
                    File saved = ReceiptArchive.save(context, txn.getTransactionId(), edited);
                    if (saved != null) {
                        Toast.makeText(context, "✓ Receipt updated",
                                Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(context, "Failed to save receipt",
                                Toast.LENGTH_LONG).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    

    private static void shareReceipt(Context context, Transaction txn, String content) {
        try {
            File file = ReceiptArchive.getReceiptFile(context, txn.getTransactionId());

            
            new MaterialAlertDialogBuilder(context,
                    com.google.android.material.R.style.ThemeOverlay_Material3_MaterialAlertDialog)
                    .setTitle("Share Receipt")
                    .setItems(new CharSequence[]{"WhatsApp", "Share to other apps"}, (dialog, which) -> {
                        if (which == 0) {
                            shareToWhatsApp(context, txn, content, file);
                        } else {
                            shareGeneral(context, txn, content, file);
                        }
                    })
                    .show();
        } catch (Exception e) {
            Toast.makeText(context, "Cannot share: " + e.getMessage(),
                    Toast.LENGTH_LONG).show();
        }
    }

    private static void shareToWhatsApp(Context context, Transaction txn, String content, File file) {
        try {
            Intent whatsappIntent = new Intent(Intent.ACTION_SEND);
            whatsappIntent.setType("text/plain");
            whatsappIntent.setPackage("com.whatsapp");

            whatsappIntent.putExtra(Intent.EXTRA_TEXT,
                    "🧾 *Receipt " + txn.getTransactionId() + "*\n\n" + content);

            if (file != null && file.exists()) {
                String authority = context.getPackageName() + ".fileprovider";
                android.net.Uri uri = FileProvider.getUriForFile(context, authority, file);
                whatsappIntent.putExtra(Intent.EXTRA_STREAM, uri);
                whatsappIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                whatsappIntent.setType("text/plain");
            }

            context.startActivity(whatsappIntent);
        } catch (Exception e) {
            
            Toast.makeText(context, "WhatsApp not installed. Using general share.",
                    Toast.LENGTH_SHORT).show();
            shareGeneral(context, txn, content, file);
        }
    }

    private static void shareGeneral(Context context, Transaction txn, String content, File file) {
        try {
            Intent share = new Intent(Intent.ACTION_SEND);
            share.setType("text/plain");
            if (file != null && file.exists()) {
                String authority = context.getPackageName() + ".fileprovider";
                android.net.Uri uri = FileProvider.getUriForFile(context, authority, file);
                share.putExtra(Intent.EXTRA_STREAM, uri);
                share.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            }
            share.putExtra(Intent.EXTRA_SUBJECT,
                    "Receipt " + txn.getTransactionId());
            share.putExtra(Intent.EXTRA_TEXT, content);
            context.startActivity(Intent.createChooser(share, "Share receipt"));
        } catch (Exception e) {
            Toast.makeText(context, "Cannot share: " + e.getMessage(),
                    Toast.LENGTH_LONG).show();
        }
    }

    

    private static String buildFallbackSummary(Transaction txn) {
        StringBuilder sb = new StringBuilder();
        sb.append("Invoice: ").append(txn.getTransactionId()).append('\n');
        sb.append("Date:    ").append(FormatUtils.formatDateTime(txn.getCreatedAt())).append('\n');
        sb.append("Cashier: ")
          .append(txn.getCashierName() != null ? txn.getCashierName() : "-")
          .append('\n');
        sb.append("--------------------------------\n");
        sb.append("Items:    ").append(txn.getItemCount()).append('\n');
        sb.append("Subtotal: ")
          .append(FormatUtils.formatCurrency(txn.getSubtotal())).append('\n');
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
          .append(txn.getPaymentMethod() != null ? txn.getPaymentMethod() : "-")
          .append('\n');
        if (txn.getWalletTid() != null && !txn.getWalletTid().isEmpty()) {
            sb.append("Txn Ref:  ").append(txn.getWalletTid()).append('\n');
        }
        sb.append("--------------------------------\n");
        sb.append("       Powered by Kryzora Solutions\n");
        sb.append("            Contact: 03202091747\n");
        return sb.toString();
    }
}
