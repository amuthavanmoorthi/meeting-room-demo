package com.onework.meeting_room_demo.service;

import com.onework.meeting_room_demo.dto.UserSummaryDto;
import com.onework.meeting_room_demo.dto.UserUpdateRequest;
import com.onework.meeting_room_demo.entity.User;
import com.onework.meeting_room_demo.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public User getUser(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + id));
    }

    @Transactional
    public User updateUser(Long id, UserUpdateRequest req) {
        if (req == null) throw new IllegalArgumentException("Request body is required");

        User u = userRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + id));

        if (req.jobNumber != null) {
            String v = req.jobNumber.trim();
            u.setJobNumber(v.isEmpty() ? null : v);
        }

        if (req.phone != null) {
            String v = req.phone.trim();
            u.setPhone(v.isEmpty() ? null : v);
        }

        return userRepository.save(u);
    }

    @Transactional(readOnly = true)
    public List<UserSummaryDto> listUsers() {
        return userRepository.findAll()
                .stream()
                .map(UserSummaryDto::from)
                .toList();
    }
}
