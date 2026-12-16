package com.pos.premium.printer;

import com.pos.premium.data.model.InvoiceData;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

public class EscPosHelper {

    

    
    private static final byte[] INIT = {0x1B, 0x40};                     

    
    private static final byte[] ALIGN_LEFT = {0x1B, 0x61, 0x00};        
    private static final byte[] ALIGN_CENTER = {0x1B, 0x61, 0x01};      
    private static final byte[] ALIGN_RIGHT = {0x1B, 0x61, 0x02};       

    
    private static final byte[] BOLD_ON = {0x1B, 0x45, 0x01};           
    private static final byte[] BOLD_OFF = {0x1B, 0x45, 0x00};          
    private static final byte[] UNDERLINE_ON = {0x1B, 0x2D, 0x01};      
    private static final byte[] UNDERLINE_OFF = {0x1B, 0x2D, 0x00};     

    
    private static final byte[] DOUBLE_ON = {0x1B, 0x21, 0x30};         
    private static final byte[] DOUBLE_WIDTH = {0x1B, 0x21, 0x20};      
    private static final byte[] DOUBLE_HEIGHT = {0x1B, 0x21, 0x10};     
    private static final byte[] NORMAL = {0x1B, 0x21, 0x00};            

    
    private static final byte[] FONT_A = {0x1B, 0x4D, 0x00};            
    private static final byte[] FONT_B = {0x1B, 0x4D, 0x01};            

    
    private static final byte[] LINE_SPACING_DEFAULT = {0x1B, 0x32};     
    private static final byte[] LINE_SPACING_TIGHT = {0x1B, 0x33, 24};   

    
    private static final byte[] CUT_PAPER = {0x1D, 0x56, 0x42, 0x00};   
    private static final byte[] FULL_CUT = {0x1D, 0x56, 0x00};          
    private static final byte[] FEED_LINES_3 = {0x1B, 0x64, 0x03};      
    private static final byte[] FEED_LINES_5 = {0x1B, 0x64, 0x05};      

    
    private static final byte[] BEEP = {0x1B, 0x42, 0x03, 0x02};        

    
    private static final byte[] CHARSET_PC437 = {0x1B, 0x74, 0x00};     

    
    private static final int LINE_WIDTH = 48;

    

    private final ByteArrayOutputStream buffer;

    public EscPosHelper() {
        buffer = new ByteArrayOutputStream(4096);
    }

    
    public EscPosHelper init() {
        write(INIT);
        write(FONT_A);
        write(CHARSET_PC437);
        write(LINE_SPACING_DEFAULT);
        return this;
    }

    
    public EscPosHelper text(String text) {
        if (text != null) {
            write(text.getBytes(StandardCharsets.US_ASCII));
        }
        return this;
    }

    
    public EscPosHelper line(String text) {
        text(text);
        write("\n".getBytes());
        return this;
    }

    
    public EscPosHelper emptyLine() {
        write("\n".getBytes());
        return this;
    }

    
    public EscPosHelper centerLine(String text) {
        write(ALIGN_CENTER);
        line(text);
        write(ALIGN_LEFT);
        return this;
    }

    
    public EscPosHelper boldLine(String text) {
        write(BOLD_ON);
        line(text);
        write(BOLD_OFF);
        return this;
    }

    
    public EscPosHelper boldCenterLine(String text) {
        write(ALIGN_CENTER);
        write(BOLD_ON);
        line(text);
        write(BOLD_OFF);
        write(ALIGN_LEFT);
        return this;
    }

    
    public EscPosHelper doubleSizeLine(String text) {
        write(ALIGN_CENTER);
        write(DOUBLE_ON);
        line(text);
        write(NORMAL);
        write(ALIGN_LEFT);
        return this;
    }

    
    public EscPosHelper twoColumnLine(String left, String right) {
        int spaces = LINE_WIDTH - left.length() - right.length();
        if (spaces < 1) spaces = 1;
        StringBuilder sb = new StringBuilder(left);
        for (int i = 0; i < spaces; i++) sb.append(' ');
        sb.append(right);
        line(sb.toString());
        return this;
    }

    
    public EscPosHelper threeColumnLine(String col1, String col2, String col3) {
        int col1Width = 28;
        int col2Width = 6;
        int col3Width = 14;

        String c1 = padRight(col1, col1Width);
        String c2 = padRight(col2, col2Width);
        String c3 = padLeft(col3, col3Width);

        line(c1 + c2 + c3);
        return this;
    }

    
    public EscPosHelper divider() {
        line(repeat('=', LINE_WIDTH));
        return this;
    }

    
    public EscPosHelper dottedLine() {
        line(repeat('-', LINE_WIDTH));
        return this;
    }

    
    public EscPosHelper feedAndCut() {
        write(FEED_LINES_5);
        write(CUT_PAPER);
        return this;
    }

    
    public EscPosHelper feedLines(int n) {
        byte[] cmd = {0x1B, 0x64, (byte) Math.min(n, 255)};
        write(cmd);
        return this;
    }

    
    public EscPosHelper beep() {
        write(BEEP);
        return this;
    }

    
    public EscPosHelper setBold(boolean on) {
        write(on ? BOLD_ON : BOLD_OFF);
        return this;
    }

    
    public EscPosHelper setAlign(int align) {
        switch (align) {
            case 0: write(ALIGN_LEFT); break;
            case 1: write(ALIGN_CENTER); break;
            case 2: write(ALIGN_RIGHT); break;
        }
        return this;
    }

    
    public byte[] getBytes() {
        return buffer.toByteArray();
    }

    
    public void reset() {
        buffer.reset();
    }

    

    
    public static byte[] buildInvoiceBytes(InvoiceData invoice) {
        EscPosHelper esc = new EscPosHelper();

        esc.init();

        
        esc.emptyLine();
        String storeName = invoice.getStoreName() != null ? invoice.getStoreName() : "KryzoraMedPOS";
        esc.doubleSizeLine(storeName);

        if (invoice.getStoreAddress() != null && !invoice.getStoreAddress().isEmpty()) {
            esc.centerLine(invoice.getStoreAddress());
        }
        if (invoice.getStorePhone() != null && !invoice.getStorePhone().isEmpty()) {
            esc.centerLine("Ph: " + invoice.getStorePhone());
        }
        if (invoice.getStoreLicense() != null && !invoice.getStoreLicense().isEmpty()) {
            esc.centerLine("License: " + invoice.getStoreLicense());
        }
        if (invoice.getStoreGst() != null && !invoice.getStoreGst().isEmpty()) {
            esc.centerLine("NTN: " + invoice.getStoreGst());
        }

        esc.divider();

        
        esc.twoColumnLine("Invoice:", invoice.getInvoiceNumber() != null ? invoice.getInvoiceNumber() : "N/A");

        String dateTime = "";
        if (invoice.getInvoiceDate() != null) dateTime += invoice.getInvoiceDate();
        if (invoice.getInvoiceTime() != null) dateTime += " " + invoice.getInvoiceTime();
        esc.twoColumnLine("Date:", dateTime.trim());

        esc.twoColumnLine("Cashier:", invoice.getCashierName() != null ? invoice.getCashierName() : "N/A");

        if (invoice.getPatientName() != null && !invoice.getPatientName().isEmpty()) {
            esc.twoColumnLine("Patient:", invoice.getPatientName());
        }
        if (invoice.getDoctorName() != null && !invoice.getDoctorName().isEmpty()) {
            esc.twoColumnLine("Doctor:", invoice.getDoctorName());
        }
        if (invoice.getPrescriptionRef() != null && !invoice.getPrescriptionRef().isEmpty()) {
            esc.twoColumnLine("Rx Ref:", invoice.getPrescriptionRef());
        }

        esc.divider();

        
        esc.setBold(true);
        esc.threeColumnLine("Item", "Qty", "Amount");
        esc.setBold(false);
        esc.dottedLine();

        
        for (InvoiceData.InvoiceLineItem item : invoice.getLineItems()) {
            String name = item.getProductName();
            if (name.length() > 28) name = name.substring(0, 27) + ".";

            esc.threeColumnLine(
                    name,
                    String.valueOf(item.getQuantity()),
                    com.pos.premium.utils.FormatUtils.formatCurrency(item.getLineTotal())
            );

            
            StringBuilder subLine = new StringBuilder("  @" + com.pos.premium.utils.FormatUtils.formatCurrency(item.getUnitPrice()));
            if (item.getBatchNumber() != null && !item.getBatchNumber().isEmpty()) {
                subLine.append("  B:").append(item.getBatchNumber());
            }
            if (item.getExpiryDate() != null && !item.getExpiryDate().isEmpty()) {
                subLine.append("  Exp:").append(item.getExpiryDate());
            }
            esc.line(subLine.toString());
        }

        esc.dottedLine();

        
        esc.twoColumnLine("Subtotal:", com.pos.premium.utils.FormatUtils.formatCurrency(invoice.getSubtotal()));

        if (invoice.getDiscountAmount() > 0) {
            String discLabel = invoice.getDiscountLabel() != null ? invoice.getDiscountLabel() : "Discount";
            esc.twoColumnLine(discLabel + ":", com.pos.premium.utils.FormatUtils.formatNegativeCurrency(invoice.getDiscountAmount()));
        }

        
        if (invoice.getTaxRate() > 0) {
            esc.twoColumnLine(
                    String.format("GST (%.0f%%):", invoice.getTaxRate() * 100),
                    com.pos.premium.utils.FormatUtils.formatCurrency(invoice.getTaxAmount())
            );
        }

        esc.divider();

        
        esc.setBold(true);
        esc.twoColumnLine("TOTAL:", com.pos.premium.utils.FormatUtils.formatCurrency(invoice.getTotalAmount()));
        esc.setBold(false);

        esc.divider();

        
        esc.twoColumnLine("Payment:", prettyPayment(invoice.getPaymentMethod()));

        if (invoice.getShopWalletNumber() != null && !invoice.getShopWalletNumber().isEmpty()
                && ("EASYPAISA".equals(invoice.getPaymentMethod())
                        || "JAZZCASH".equals(invoice.getPaymentMethod()))) {
            esc.twoColumnLine("Pay To:", invoice.getShopWalletNumber());
        }
        if (invoice.getWalletTid() != null && !invoice.getWalletTid().isEmpty()) {
            esc.twoColumnLine("Txn Ref:", invoice.getWalletTid());
        }

        if (invoice.getAmountPaid() > 0) {
            esc.twoColumnLine("Paid:", com.pos.premium.utils.FormatUtils.formatCurrency(invoice.getAmountPaid()));
            if (invoice.getChangeAmount() > 0) {
                esc.twoColumnLine("Change:", com.pos.premium.utils.FormatUtils.formatCurrency(invoice.getChangeAmount()));
            }
        }

        esc.dottedLine();
        esc.centerLine(String.format("Items: %d | Qty: %d",
                invoice.getTotalItemCount(), invoice.getTotalQuantity()));
        esc.dottedLine();

        
        esc.emptyLine();
        esc.boldCenterLine("Shukriya! Get well soon.");
        esc.dottedLine();
        esc.centerLine("Powered by Kryzora Solutions");
        esc.centerLine("Contact: 03202091747");
        esc.emptyLine();

        
        esc.feedAndCut();

        return esc.getBytes();
    }

    
    private static String prettyPayment(String method) {
        if (method == null) return "N/A";
        switch (method) {
            case "CASH":      return "Cash";
            case "EASYPAISA": return "Easypaisa";
            case "JAZZCASH":  return "JazzCash";
            default:          return method;
        }
    }

    

    private void write(byte[] data) {
        try {
            buffer.write(data);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static String padRight(String text, int width) {
        if (text == null) text = "";
        if (text.length() >= width) return text.substring(0, width);
        StringBuilder sb = new StringBuilder(text);
        while (sb.length() < width) sb.append(' ');
        return sb.toString();
    }

    private static String padLeft(String text, int width) {
        if (text == null) text = "";
        if (text.length() >= width) return text.substring(0, width);
        StringBuilder sb = new StringBuilder();
        while (sb.length() + text.length() < width) sb.append(' ');
        sb.append(text);
        return sb.toString();
    }

    private static String repeat(char c, int count) {
        StringBuilder sb = new StringBuilder(count);
        for (int i = 0; i < count; i++) sb.append(c);
        return sb.toString();
    }
}
