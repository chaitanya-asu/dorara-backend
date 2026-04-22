package com.dorara.application.service;

import com.dorara.application.entity.Order;
import com.dorara.application.entity.OrderItem;
import com.dorara.application.repository.OrderRepository;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;

import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;

@Service
public class InvoiceService {

    private final OrderRepository orderRepository;

    public InvoiceService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    public byte[] generateInvoice(Long orderId) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));

        ByteArrayOutputStream out = new ByteArrayOutputStream();

        try {
            PdfWriter writer = new PdfWriter(out);
            PdfDocument pdf = new PdfDocument(writer);
            Document document = new Document(pdf);

            // 🧾 Title
            document.add(new Paragraph("INVOICE").setBold().setFontSize(20));

            // 🧾 Order details
            document.add(new Paragraph("Order ID: " + order.getId()));
            document.add(new Paragraph("Status: " + order.getStatus()));
            document.add(new Paragraph("Total: ₹" + order.getTotalAmount()));

            document.add(new Paragraph("\nItems:\n"));

            // 🧾 Table
            Table table = new Table(4);
            table.addCell("Product");
            table.addCell("Qty");
            table.addCell("Price");
            table.addCell("Total");

            for (OrderItem item : order.getItems()) {
                table.addCell(item.getProduct().getTitle());
                table.addCell(item.getQuantity().toString());
                table.addCell(item.getPrice().toString());
                table.addCell(String.valueOf(item.getPrice() * item.getQuantity()));
            }

            document.add(table);

            document.close();

        } catch (Exception e) {
            throw new RuntimeException("Error generating invoice");
        }

        return out.toByteArray();
    }
}