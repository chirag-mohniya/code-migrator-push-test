package com.example.bookingsapi.web;

import com.example.bookingsapi.data.GuestRepository;
import com.example.bookingsapi.model.Guest;
import java.util.Locale;
import java.util.regex.Pattern;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import tools.jackson.databind.JsonNode;

@RestController
@RequestMapping("/guests")
public class GuestController {
    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+\\z");

    record GuestOut(String name, String email, int id) {
        static GuestOut of(Guest g) {
            return new GuestOut(g.getName(), g.getEmail(), g.getId());
        }
    }

    private final GuestRepository guests;

    GuestController(GuestRepository guests) {
        this.guests = guests;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    GuestOut create(@RequestBody(required = false) JsonNode body) {
        Input in = new Input().body(body);
        String name = in.text("name", true, 1, 100, null);
        String email = in.text("email", true, 0, 200, EMAIL);
        in.check();
        email = email.toLowerCase(Locale.ROOT);
        if (guests.existsByEmailIgnoreCase(email)) {
            throw new ApiException(409, "Email is already registered");
        }
        return GuestOut.of(guests.save(new Guest(name.strip(), email)));
    }

    @GetMapping("/{id}")
    GuestOut get(@PathVariable String id) {
        Input in = new Input();
        Integer guestId = in.pathId("guest_id", id);
        in.check();
        return GuestOut.of(guests.findById(guestId).orElseThrow(() -> new ApiException(404, "Guest not found")));
    }
}
