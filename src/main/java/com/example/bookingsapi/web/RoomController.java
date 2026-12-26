package com.example.bookingsapi.web;

import com.example.bookingsapi.data.BookingRepository;
import com.example.bookingsapi.data.RoomRepository;
import com.example.bookingsapi.model.Room;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import tools.jackson.databind.JsonNode;

@RestController
@RequestMapping("/rooms")
public class RoomController {
    record RoomOut(String number, int capacity, @JsonProperty("nightly_rate") String nightlyRate, String description, int id) {
        static RoomOut of(Room r) {
            return new RoomOut(r.getNumber(), r.getCapacity(), r.getNightlyRate().toPlainString(), r.getDescription(), r.getId());
        }
    }

    private final RoomRepository rooms;
    private final BookingRepository bookings;

    RoomController(RoomRepository rooms, BookingRepository bookings) {
        this.rooms = rooms;
        this.bookings = bookings;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    RoomOut create(@RequestBody(required = false) JsonNode body) {
        Input in = new Input().body(body);
        String number = in.text("number", true, 1, 10, null);
        Integer capacity = in.integer("capacity", null, 1, 10);
        BigDecimal rate = in.money("nightly_rate", true);
        String description = in.text("description", false, 0, 200, null);
        in.check();
        try {
            return RoomOut.of(rooms.saveAndFlush(new Room(number, capacity, rate, description)));
        } catch (DataIntegrityViolationException e) {
            throw new ApiException(409, "Room " + number + " already exists");
        }
    }

    @GetMapping
    List<RoomOut> list(@RequestParam(required = false) String page, @RequestParam(required = false) String size,
            @RequestParam(name = "min_capacity", required = false) String minCapacity) {
        Input in = new Input();
        Integer number = in.query("page", page, 1, 1, null);
        Integer count = in.query("size", size, 20, 1, 100);
        Integer min = in.query("min_capacity", minCapacity, null, 1, null);
        in.check();
        PageRequest request = PageRequest.of(number - 1, count, Sort.by("number"));
        List<Room> found = min == null ? rooms.findAllBy(request) : rooms.findByCapacityGreaterThanEqual(min, request);
        return found.stream().map(RoomOut::of).toList();
    }

    @GetMapping("/{id}")
    RoomOut get(@PathVariable String id) {
        return RoomOut.of(find(readId(id)));
    }

    @PatchMapping("/{id}")
    RoomOut update(@PathVariable String id, @RequestBody(required = false) JsonNode body) {
        Input in = new Input().body(body);
        Integer roomId = in.pathId("room_id", id);
        BigDecimal rate = in.money("nightly_rate", false);
        String description = in.text("description", false, 0, 200, null);
        in.check();
        Room room = find(roomId);
        if (in.has("nightly_rate")) {
            if (rate == null) {
                throw new ApiException(400, "nightly_rate cannot be null");
            }
            room.setNightlyRate(rate);
        }
        if (in.has("description")) {
            room.setDescription(description);
        }
        rooms.saveAndFlush(room);
        return RoomOut.of(room);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@PathVariable String id) {
        Room room = find(readId(id));
        if (bookings.existsByRoomId(room.getId())) {
            throw new ApiException(409, "Room has bookings");
        }
        rooms.delete(room);
    }

    private static Integer readId(String raw) {
        Input in = new Input();
        Integer id = in.pathId("room_id", raw);
        in.check();
        return id;
    }

    private Room find(Integer id) {
        return rooms.findById(id).orElseThrow(() -> new ApiException(404, "Room not found"));
    }
}
