package com.wipro.lpg.lpg_booking.dao;

import com.wipro.lpg.lpg_booking.bean.BookingBean;
import org.springframework.stereotype.Repository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;

@Repository
public class LPGDao {

    @Autowired
    private MongoTemplate mongoTemplate;

    public String createBooking(BookingBean bean) {
        mongoTemplate.insert(bean, "bookings");
        return "Booking Confirmed";
    }
}
