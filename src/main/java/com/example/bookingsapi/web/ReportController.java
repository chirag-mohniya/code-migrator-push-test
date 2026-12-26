package com.example.bookingsapi.web;

import com.example.bookingsapi.data.BookingRepository;
import com.example.bookingsapi.model.Booking;
import com.example.bookingsapi.model.BookingStatus;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ReportController {
    record Line(@JsonProperty("room_number") String roomNumber, int bookings, long nights, String revenue) {}

    record Report(List<Line> lines, String total) {}

    private final BookingRepository bookings;

    ReportController(BookingRepository bookings) {
        this.bookings = bookings;
    }

    @GetMapping("/reports/revenue")
    Report revenue() {
        Map<String, List<Booking>> byRoom = new TreeMap<>();
        for (Booking b : bookings.findWithRoom(BookingStatus.confirmed)) {
            byRoom.computeIfAbsent(b.getRoom().getNumber(), n -> new ArrayList<>()).add(b);
        }
        BigDecimal total = new BigDecimal("0.00");
        List<Line> lines = new ArrayList<>();
        for (var entry : byRoom.entrySet()) {
            List<Booking> items = entry.getValue();
            BigDecimal revenue = items.stream().map(Booking::getTotal).reduce(BigDecimal.ZERO, BigDecimal::add);
            long nights = items.stream().mapToLong(b -> ChronoUnit.DAYS.between(b.getCheckIn(), b.getCheckOut())).sum();
            lines.add(new Line(entry.getKey(), items.size(), nights, revenue.toPlainString()));
            total = total.add(revenue);
        }
        return new Report(lines, total.toPlainString());
    }
}
