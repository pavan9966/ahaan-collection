package com.ahaancollection.service;

import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.ahaancollection.config.AppProperties;
import com.ahaancollection.entity.Order;
import com.ahaancollection.entity.OrderItem;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * NFR-23 & FR-13.11: Generates GST-compliant Tax Invoices and Packing Slips as PDF.
 */
@Service
public class InvoiceService {

    private final AppProperties props;

    public InvoiceService(AppProperties props) {
        this.props = props;
    }

    public byte[] generateGstInvoicePdf(Order order) {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Document doc = new Document(PageSize.A4, 36, 36, 36, 36);
            PdfWriter.getInstance(doc, out);
            doc.open();

            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16);
            Font boldFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10);
            Font normalFont = FontFactory.getFont(FontFactory.HELVETICA, 10);

            doc.add(new Paragraph(props.getStore().getName(), titleFont));
            doc.add(new Paragraph("TAX INVOICE (GSTIN: " + props.getStore().getGstin() + ")", boldFont));
            doc.add(new Paragraph(props.getStore().getAddress(), normalFont));
            doc.add(new Paragraph(" "));

            doc.add(new Paragraph("Invoice / Order No: " + order.getOrderNumber(), boldFont));
            doc.add(new Paragraph("Order Date: " + order.getCreatedAt().toLocalDate(), normalFont));
            doc.add(new Paragraph("Payment Method: " + order.getPaymentMethod() + " (" + order.getPaymentStatus() + ")", normalFont));
            doc.add(new Paragraph("Billing Address: " + order.getBillingAddressJson(), normalFont));
            doc.add(new Paragraph("Shipping Address: " + order.getShippingAddressJson(), normalFont));
            doc.add(new Paragraph(" "));

            PdfPTable table = new PdfPTable(6);
            table.setWidthPercentage(100);
            addHeader(table, "Item & SKU", boldFont);
            addHeader(table, "HSN", boldFont);
            addHeader(table, "Qty", boldFont);
            addHeader(table, "Taxable (Rs.)", boldFont);
            addHeader(table, "GST (Rs.)", boldFont);
            addHeader(table, "Total (Rs.)", boldFont);

            for (OrderItem item : order.getItems()) {
                BigDecimal lineTotal = item.isBogoFree() && item.getQuantity() == 1
                        ? BigDecimal.ZERO
                        : item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity()));
                BigDecimal taxable = item.isBogoFree() && item.getQuantity() == 1
                        ? BigDecimal.ZERO
                        : lineTotal.subtract(item.getTaxAmount()).setScale(2, RoundingMode.HALF_UP);
                String nameLabel = item.getProductName() + " (" + item.getSku() + ")"
                        + (item.isBogoFree() ? " [FREE (BOGO)]" : "");
                table.addCell(new Phrase(nameLabel, normalFont));
                table.addCell(new Phrase(item.getVariant().getProduct().getHsnCode(), normalFont));
                table.addCell(new Phrase(String.valueOf(item.getQuantity()), normalFont));
                table.addCell(new Phrase(taxable.toString(), normalFont));
                table.addCell(new Phrase(item.isBogoFree() && item.getQuantity() == 1 ? "0.00" : item.getTaxAmount().toString(), normalFont));
                table.addCell(new Phrase(item.isBogoFree() && item.getQuantity() == 1 ? "0.00 (FREE)" : lineTotal.toString(), normalFont));
            }
            doc.add(table);
            doc.add(new Paragraph(" "));

            doc.add(new Paragraph("Subtotal (incl. GST): Rs. " + order.getSubtotal(), normalFont));
            doc.add(new Paragraph("Discount: - Rs. " + order.getDiscountAmount(), normalFont));
            doc.add(new Paragraph("Customisation / Add-ons: Rs. " + order.getAddonFee(), normalFont));
            doc.add(new Paragraph("Shipping & COD Fee: Rs. " + order.getShippingFee().add(order.getCodFee()), normalFont));
            doc.add(new Paragraph("Total GST Included (5%): Rs. " + order.getGstAmount(), normalFont));
            doc.add(new Paragraph("Grand Total Paid/Payable: Rs. " + order.getTotalAmount(), boldFont));

            doc.close();
            return out.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate GST invoice PDF", e);
        }
    }

    private void addHeader(PdfPTable table, String text, Font font) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setPadding(6);
        table.addCell(cell);
    }

    public byte[] generatePackingSlipPdf(Order order) {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Document doc = new Document(PageSize.A4, 36, 36, 36, 36);
            PdfWriter.getInstance(doc, out);
            doc.open();
            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 15);
            Font boldFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10);
            Font normalFont = FontFactory.getFont(FontFactory.HELVETICA, 10);

            doc.add(new Paragraph(props.getStore().getName() + " — PACKING SLIP", titleFont));
            doc.add(new Paragraph("Order No: " + order.getOrderNumber() + " | Date: " + order.getCreatedAt().toLocalDate(), boldFont));
            doc.add(new Paragraph("Ship To: " + order.getShippingAddressJson(), normalFont));
            if (order.isGiftWrap()) {
                doc.add(new Paragraph("GIFT WRAP: YES | Message: " + (order.getGiftMessage() != null ? order.getGiftMessage() : ""), boldFont));
            }
            doc.add(new Paragraph(" "));
            for (OrderItem item : order.getItems()) {
                doc.add(new Paragraph("• " + item.getQuantity() + "x " + item.getProductName()
                        + " [" + item.getSku() + "] (" + item.getColour() + ", " + item.getSize() + ")", normalFont));
            }
            doc.close();
            return out.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate packing slip PDF", e);
        }
    }

    public byte[] generateShippingLabelPdf(Order order) {
        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Document doc = new Document(PageSize.A5, 24, 24, 24, 24);
            PdfWriter.getInstance(doc, out);
            doc.open();
            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14);
            Font boldFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10);
            Font normalFont = FontFactory.getFont(FontFactory.HELVETICA, 10);

            doc.add(new Paragraph("AHAAN COLLECTION EXPRESS SHIPPING LABEL", titleFont));
            doc.add(new Paragraph("Order #: " + order.getOrderNumber(), boldFont));
            doc.add(new Paragraph("Payment: " + order.getPaymentMethod() + ( "COD".equals(order.getPaymentMethod()) ? " — Collect Rs. " + order.getTotalAmount() : " (PREPAID)" ), boldFont));
            doc.add(new Paragraph(" "));
            doc.add(new Paragraph("DELIVER TO:", boldFont));
            doc.add(new Paragraph(order.getShippingAddressJson(), normalFont));
            doc.add(new Paragraph(" "));
            doc.add(new Paragraph("FROM: " + props.getStore().getName() + ", " + props.getStore().getAddress(), normalFont));
            doc.close();
            return out.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate shipping label PDF", e);
        }
    }
}
