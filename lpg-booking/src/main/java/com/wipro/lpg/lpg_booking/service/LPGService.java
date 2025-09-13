package com.wipro.lpg.lpg_booking.service;

import com.wipro.lpg.lpg_booking.bean.BookingBean;
import com.wipro.lpg.lpg_booking.dao.LPGDao;
import com.wipro.lpg.lpg_booking.util.EarlyBookingException;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

@Service
public class LPGService {

    private static final DateTimeFormatter ISO = DateTimeFormatter.ISO_DATE;

    @Autowired
    private LPGDao dao;

    public String bookGas(BookingBean bean) throws EarlyBookingException {
        if (bean.getLastBookingDate() == null || bean.getBookingDate() == null) {
            throw new EarlyBookingException("Missing dates. Provide lastBookingDate and bookingDate (YYYY-MM-DD).");
        }

        LocalDate last = LocalDate.parse(bean.getLastBookingDate(), ISO);
        LocalDate booking = LocalDate.parse(bean.getBookingDate(), ISO);
        long days = ChronoUnit.DAYS.between(last, booking);

        if (days < 20) {
            throw new EarlyBookingException();
        }

        bean.setStatus("CONFIRMED");
        return dao.createBooking(bean);
    }
}
