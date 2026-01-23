package com.onework.meeting_room_demo.repository;

import com.onework.meeting_room_demo.entity.Room;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoomRepository extends JpaRepository<Room, Long> {
}

