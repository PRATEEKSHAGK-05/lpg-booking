package com.wipro.lpg.lpg_booking.bean;

//package com.wipro.lpg.bean;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "bookings")
public class BookingBean {

    @Id
    private String id;

    private String customerId;     // e.g., "C123"
    private String bookingDate;    // "YYYY-MM-DD"
    private String lastBookingDate;// "YYYY-MM-DD"
    private String status;         // "CONFIRMED" or "REJECTED"

    public BookingBean() {}

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getCustomerId() { return customerId; }
    public void setCustomerId(String customerId) { this.customerId = customerId; }

    public String getBookingDate() { return bookingDate; }
    public void setBookingDate(String bookingDate) { this.bookingDate = bookingDate; }

    public String getLastBookingDate() { return lastBookingDate; }
    public void setLastBookingDate(String lastBookingDate) { this.lastBookingDate = lastBookingDate; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
