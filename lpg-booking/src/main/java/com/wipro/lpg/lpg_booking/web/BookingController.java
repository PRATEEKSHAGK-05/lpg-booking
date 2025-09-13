package com.wipro.lpg.lpg_booking.web;

import com.wipro.lpg.lpg_booking.bean.BookingBean;
import com.wipro.lpg.lpg_booking.service.LPGService;
import com.wipro.lpg.lpg_booking.util.EarlyBookingException;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Map;

@RestController
@RequestMapping("/api/bookings")
public class BookingController {

    @Autowired
    private LPGService service;

    @PostMapping
    public ResponseEntity<?> create(@RequestBody BookingBean bean) {
        try {
            String msg = service.bookGas(bean);
            return ResponseEntity.ok(Map.of(
                    "message", msg,
                    "status", bean.getStatus()
            ));
        } catch (EarlyBookingException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                                 .body(Map.of("error", e.toString()));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                                 .body(Map.of("error", "Something went wrong"));
        }
    }
}
