package com.quickbite.service;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.time.format.DateTimeFormatter;
import java.util.List;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import com.quickbite.entity.Address;
import com.quickbite.entity.Order;
import com.quickbite.entity.OrderItem;
import com.quickbite.entity.Payment;
import com.quickbite.entity.User;
import com.quickbite.repository.OrderItemRepository;
import com.quickbite.repository.OrderRepository;
import com.quickbite.repository.PaymentRepository;
import com.quickbite.repository.UserRepository;

@Service
public class InvoiceService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final PaymentRepository paymentRepository;
    private final UserRepository userRepository;

    public InvoiceService(OrderRepository orderRepository,
                          OrderItemRepository orderItemRepository,
                          PaymentRepository paymentRepository,
                          UserRepository userRepository) {
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.paymentRepository = paymentRepository;
        this.userRepository = userRepository;
    }

    public byte[] generateInvoicePdf(int orderId) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User currentUser = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Logged-in user not found"));

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found with id: " + orderId));

        boolean isAdminOrPartner = "ADMIN".equalsIgnoreCase(currentUser.getRole())
                || "RESTAURANT_OWNER".equalsIgnoreCase(currentUser.getRole());

        if (!isAdminOrPartner && order.getUser().getId() != currentUser.getId()) {
            throw new RuntimeException("Access denied: you can only download your own invoices.");
        }

        List<OrderItem> items = orderItemRepository.findAll().stream()
                .filter(i -> i.getOrder() != null && i.getOrder().getId() == orderId)
                .toList();

        Payment payment = paymentRepository.findAll().stream()
                .filter(p -> p.getOrder() != null && p.getOrder().getId() == orderId)
                .findFirst()
                .orElse(null);

        try (ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            Document doc = new Document(PageSize.A4, 36, 36, 36, 36);
            PdfWriter.getInstance(doc, out);
            doc.open();

            Color brandOrange = new Color(255, 90, 54);
            Color darkSlate = new Color(32, 43, 59);
            Color mutedGray = new Color(100, 116, 139);
            Color lightBg = new Color(248, 250, 252);

            Font brandFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 24, brandOrange);
            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 14, darkSlate);
            Font labelFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, darkSlate);
            Font bodyFont = FontFactory.getFont(FontFactory.HELVETICA, 10, darkSlate);
            Font mutedFont = FontFactory.getFont(FontFactory.HELVETICA, 9, mutedGray);
            Font whiteBold = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, Color.WHITE);
            Font totalFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 13, brandOrange);

            // HEADER BANNER
            PdfPTable headerTable = new PdfPTable(2);
            headerTable.setWidthPercentage(100);
            headerTable.setWidths(new float[] { 60f, 40f });

            PdfPCell brandCell = new PdfPCell();
            brandCell.setBorder(Rectangle.NO_BORDER);
            brandCell.addElement(new Paragraph("QuickBite", brandFont));
            brandCell.addElement(new Paragraph("Fresh Food Delivery • Raichur, Karnataka", mutedFont));
            brandCell.addElement(new Paragraph("https://quickbite-app.duckdns.org", mutedFont));
            headerTable.addCell(brandCell);

            PdfPCell metaCell = new PdfPCell();
            metaCell.setBorder(Rectangle.NO_BORDER);
            metaCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
            Paragraph invTitle = new Paragraph("TAX INVOICE", titleFont);
            invTitle.setAlignment(Element.ALIGN_RIGHT);
            metaCell.addElement(invTitle);

            Paragraph invNum = new Paragraph("Invoice #: INV-QB-" + order.getId(), labelFont);
            invNum.setAlignment(Element.ALIGN_RIGHT);
            metaCell.addElement(invNum);

            String dateStr = order.getOrderDate() != null
                    ? order.getOrderDate().format(DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a"))
                    : "N/A";
            Paragraph invDate = new Paragraph("Date: " + dateStr, mutedFont);
            invDate.setAlignment(Element.ALIGN_RIGHT);
            metaCell.addElement(invDate);

            Paragraph statusP = new Paragraph("Status: " + order.getStatus().name().replace("_", " "), mutedFont);
            statusP.setAlignment(Element.ALIGN_RIGHT);
            metaCell.addElement(statusP);

            headerTable.addCell(metaCell);
            doc.add(headerTable);

            doc.add(new Paragraph(" "));

            // CUSTOMER & PAYMENT INFO BOX
            PdfPTable infoTable = new PdfPTable(2);
            infoTable.setWidthPercentage(100);
            infoTable.setSpacingAfter(18f);

            PdfPCell billTo = new PdfPCell();
            billTo.setBackgroundColor(lightBg);
            billTo.setBorderColor(new Color(226, 232, 240));
            billTo.setPadding(12f);
            billTo.addElement(new Paragraph("BILLED & DELIVERED TO", mutedFont));
            billTo.addElement(new Paragraph(order.getUser().getName(), labelFont));
            billTo.addElement(new Paragraph(order.getUser().getEmail(), bodyFont));

            Address addr = order.getAddress();
            if (addr != null) {
                String fullAddr = (addr.getAddressLine() != null ? addr.getAddressLine() : "")
                        + (addr.getCity() != null ? ", " + addr.getCity() : "")
                        + (addr.getState() != null ? ", " + addr.getState() : "")
                        + (addr.getPincode() != null ? " - " + addr.getPincode() : "");
                billTo.addElement(new Paragraph(fullAddr, mutedFont));
            }
            infoTable.addCell(billTo);

            PdfPCell payBox = new PdfPCell();
            payBox.setBackgroundColor(lightBg);
            payBox.setBorderColor(new Color(226, 232, 240));
            payBox.setPadding(12f);
            payBox.addElement(new Paragraph("ORDER & PAYMENT DETAILS", mutedFont));

            String restName = !items.isEmpty() && items.get(0).getFood() != null
                    && items.get(0).getFood().getRestaurant() != null
                    ? items.get(0).getFood().getRestaurant().getName()
                    : "QuickBite Partner Kitchen";
            payBox.addElement(new Paragraph("Restaurant: " + restName, labelFont));
            payBox.addElement(new Paragraph(
                    "Payment Method: " + (payment != null ? payment.getPaymentMethod() : "Confirmed"),
                    bodyFont
            ));
            payBox.addElement(new Paragraph(
                    "Payment Status: " + (payment != null && payment.getStatus() != null ? payment.getStatus() : "PAID"),
                    mutedFont
            ));
            infoTable.addCell(payBox);
            doc.add(infoTable);

            // ITEMS TABLE
            PdfPTable table = new PdfPTable(4);
            table.setWidthPercentage(100);
            table.setWidths(new float[] { 48f, 14f, 19f, 19f });
            table.setSpacingAfter(16f);

            String[] headers = { "Item Description", "Qty", "Unit Price", "Amount" };
            for (int i = 0; i < headers.length; i++) {
                PdfPCell hCell = new PdfPCell(new Phrase(headers[i], whiteBold));
                hCell.setBackgroundColor(darkSlate);
                hCell.setPadding(9f);
                hCell.setHorizontalAlignment(i == 0 ? Element.ALIGN_LEFT : Element.ALIGN_RIGHT);
                hCell.setBorder(Rectangle.NO_BORDER);
                table.addCell(hCell);
            }

            double subtotal = 0.0;
            for (OrderItem item : items) {
                String foodName = item.getFood() != null ? item.getFood().getName() : "Menu Item";
                double unitPrice = (item.getFood() != null && item.getFood().getPrice() != null)
                        ? item.getFood().getPrice()
                        : 0.0;
                int qty = item.getQuantity();
                double lineTotal = unitPrice * qty;
                subtotal += lineTotal;

                addRowCell(table, foodName, bodyFont, Element.ALIGN_LEFT);
                addRowCell(table, String.valueOf(qty), bodyFont, Element.ALIGN_RIGHT);
                addRowCell(table, String.format("Rs. %.2f", unitPrice), bodyFont, Element.ALIGN_RIGHT);
                addRowCell(table, String.format("Rs. %.2f", lineTotal), labelFont, Element.ALIGN_RIGHT);
            }
            doc.add(table);

            // SUMMARY TOTALS
            PdfPTable summary = new PdfPTable(2);
            summary.setWidthPercentage(45);
            summary.setHorizontalAlignment(Element.ALIGN_RIGHT);

            addSummaryRow(summary, "Subtotal", String.format("Rs. %.2f", subtotal), bodyFont, bodyFont);
            addSummaryRow(summary, "Delivery Fee", "FREE", bodyFont, bodyFont);

            double discount = order.getDiscountAmount() != null ? order.getDiscountAmount() : 0.0;
            if (discount > 0) {
                String promoLabel = order.getCouponCode() != null
                        ? "Promo (" + order.getCouponCode() + ")"
                        : "Promo Discount";
                addSummaryRow(summary, promoLabel, String.format("- Rs. %.2f", discount), bodyFont, bodyFont);
            }

            addSummaryRow(
                    summary,
                    "Total Paid",
                    String.format("Rs. %.2f", order.getTotalAmount()),
                    totalFont,
                    totalFont
            );
            doc.add(summary);

            // FOOTER
            Paragraph footer = new Paragraph(
                    "\n\nThank you for ordering with QuickBite! This is a computer-generated invoice and does not require a signature.",
                    mutedFont
            );
            footer.setAlignment(Element.ALIGN_CENTER);
            doc.add(footer);

            doc.close();
            return out.toByteArray();
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate PDF invoice: " + e.getMessage(), e);
        }
    }

    private void addRowCell(PdfPTable table, String text, Font font, int align) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setPadding(8f);
        cell.setHorizontalAlignment(align);
        cell.setBorderColor(new Color(226, 232, 240));
        table.addCell(cell);
    }

    private void addSummaryRow(PdfPTable table, String label, String value, Font labelFont, Font valueFont) {
        PdfPCell lCell = new PdfPCell(new Phrase(label, labelFont));
        lCell.setBorder(Rectangle.NO_BORDER);
        lCell.setPadding(5f);
        table.addCell(lCell);

        PdfPCell vCell = new PdfPCell(new Phrase(value, valueFont));
        vCell.setBorder(Rectangle.NO_BORDER);
        vCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
        vCell.setPadding(5f);
        table.addCell(vCell);
    }
}