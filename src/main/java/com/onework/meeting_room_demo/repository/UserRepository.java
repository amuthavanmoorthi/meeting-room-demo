package com.onework.meeting_room_demo.repository;

import com.onework.meeting_room_demo.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {
}
