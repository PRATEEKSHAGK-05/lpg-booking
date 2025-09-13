package com.wipro.lpg.lpg_booking.web;

import com.wipro.lpg.lpg_booking.bean.BookingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.PdfWriter;

import java.io.ByteArrayOutputStream;
import java.util.Map;

@RestController
@RequestMapping("/api/bill")
public class BillController {

    @Autowired
    private MongoTemplate mongoTemplate;

    /**
     * Generate a bill PDF for a confirmed booking.
     * Query params: customerId and bookingDate (YYYY-MM-DD)
     *
     * Example: GET /api/bill/generate?customerId=C101&bookingDate=2025-08-29
     */
    @GetMapping("/generate")
    public ResponseEntity<?> generateBill(@RequestParam String customerId,
                                          @RequestParam String bookingDate) {
        // Find confirmed booking in 'bookings' collection
        Query query = new Query();
        query.addCriteria(Criteria.where("customerId").is(customerId)
                                  .and("bookingDate").is(bookingDate)
                                  .and("status").is("CONFIRMED"));

        BookingBean booking = mongoTemplate.findOne(query, BookingBean.class, "bookings");

        if (booking == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Confirmed booking not found for given customer/date"));
        }

        try {
            // Prepare PDF in memory
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            Document document = new Document(PageSize.A4, 40, 40, 50, 50);
            PdfWriter.getInstance(document, out);
            document.open();

            Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18);
            Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12);
            Font normalFont = FontFactory.getFont(FontFactory.HELVETICA, 12);

            document.add(new Paragraph("LPG Booking Bill", titleFont));
            document.add(Chunk.NEWLINE);

            document.add(new Paragraph("Booking Details", headerFont));
            document.add(new Paragraph("Booking ID: " + (booking.getId() == null ? "-" : booking.getId()), normalFont));
            document.add(new Paragraph("Customer ID: " + booking.getCustomerId(), normalFont));
            document.add(new Paragraph("Booking Date: " + booking.getBookingDate(), normalFont));
            document.add(new Paragraph("Last Booking Date: " + booking.getLastBookingDate(), normalFont));
            document.add(Chunk.NEWLINE);

            // Billing details (you can change the price logic later)
            String cylinderType = "14.2 Kg Domestic LPG";
            double amount = 950.00; // INR amount (displayed with ₹)

            document.add(new Paragraph("Billing", headerFont));
            document.add(new Paragraph("Cylinder Type: " + cylinderType, normalFont));
            document.add(new Paragraph(String.format("Amount: ₹ %.2f", amount), normalFont));
            document.add(Chunk.NEWLINE);

            document.add(new Paragraph("------------------------------------------------------", normalFont));
            document.add(new Paragraph("Thank you for your booking!", normalFont));

            document.close();

            // Prepare response headers to force download
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            ContentDisposition cd = ContentDisposition.builder("attachment")
                    .filename("LPG_Bill_" + (booking.getId() == null ? booking.getCustomerId() : booking.getId()) + ".pdf")
                    .build();
            headers.setContentDisposition(cd);

            return new ResponseEntity<>(out.toByteArray(), headers, HttpStatus.OK);

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                                 .body(Map.of("error", "Failed to generate bill"));
        }
    }
}
