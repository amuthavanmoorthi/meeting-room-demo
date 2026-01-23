package com.onework.meeting_room_demo.controller;

import com.onework.meeting_room_demo.dto.RoomDto;
import com.onework.meeting_room_demo.entity.Room;
import com.onework.meeting_room_demo.repository.RoomRepository;
import org.springframework.web.bind.annotation.*;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/rooms")
@CrossOrigin(origins = "http://localhost:3000")
public class RoomController {

    private final RoomRepository roomRepository;

    public RoomController(RoomRepository roomRepository) {
        this.roomRepository = roomRepository;
    }

    // GET /api/rooms
    @GetMapping
    public List<RoomDto> getAllRooms() {
        return roomRepository.findAll()
                .stream()
                .sorted(Comparator.comparing(Room::getId))
                .map(RoomDto::from)
                .collect(Collectors.toList());
    }
}
