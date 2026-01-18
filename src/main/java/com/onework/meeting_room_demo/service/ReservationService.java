package com.onework.meeting_room_demo.service;

import com.onework.meeting_room_demo.dto.ReservationCreateRequest;
import com.onework.meeting_room_demo.dto.ReservationOverviewResponse;
import com.onework.meeting_room_demo.entity.*;
import com.onework.meeting_room_demo.repository.ReservationRepository;
import com.onework.meeting_room_demo.repository.RoomRepository;
import com.onework.meeting_room_demo.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.*;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final RoomRepository roomRepository;
    private final UserRepository userRepository;

    public ReservationService(ReservationRepository reservationRepository,
                              RoomRepository roomRepository,
                              UserRepository userRepository) {
        this.reservationRepository = reservationRepository;
        this.roomRepository = roomRepository;
        this.userRepository = userRepository;
    }

    /**
     * Why: Create reservation always starts as "processing".
     * Also: We DON'T block overlaps at creation time if the business allows processing queue.
     * If they want strict blocking at creation, you can enforce overlap here too.
     */
    @Transactional
    public Reservation createReservation(ReservationCreateRequest req) {
        Room room = roomRepository.findById(req.roomId)
                .orElseThrow(() -> new IllegalArgumentException("Room not found: " + req.roomId));
        User user = userRepository.findById(req.userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + req.userId));

        if (req.startTime == null || req.endTime == null || !req.endTime.isAfter(req.startTime)) {
            throw new IllegalArgumentException("Invalid time range");
        }

        Reservation r = new Reservation();
        r.setRoom(room);
        r.setUser(user);
        r.setStartTime(req.startTime);
        r.setEndTime(req.endTime);
        r.setStatus(Status.processing);

        // screenshot fields
        r.setParticipantGroups(req.participantGroups);
        r.setMeetingPurpose(req.meetingPurpose);
        r.setAttendeeCount(req.attendeeCount);

        return reservationRepository.save(r);
    }

    /**
     * Why: Approval must enforce "no overlap with approved reservations".
     * This is the critical backend skill test.
     */
    @Transactional
    public Reservation updateStatus(Long reservationId, Status newStatus) {
        Reservation r = reservationRepository.findById(reservationId)
                .orElseThrow(() -> new IllegalArgumentException("Reservation not found: " + reservationId));

        if (newStatus == Status.approved) {
            boolean overlap = reservationRepository.existsApprovedOverlapExcludingSelf(
                    r.getRoom().getId(), r.getId(), r.getStartTime(), r.getEndTime()
            );
            if (overlap) {
                throw new IllegalStateException("Cannot approve: time slot overlaps an approved reservation");
            }
        }

        r.setStatus(newStatus);
        return reservationRepository.save(r);
    }

    @Transactional(readOnly = true)
    public List<ReservationOverviewResponse> getOverview() {
        return reservationRepository.findAllWithJoin()
                .stream()
                .map(r -> ReservationOverviewResponse.of(
                        r.getId(),
                        r.getStartTime(),
                        r.getEndTime(),
                        r.getRoom().getId(),
                        r.getRoom().getName(),
                        r.getRoom().getCapacity(),
                        r.getUser().getId(),
                        r.getUser().getJobNumber(),
                        r.getUser().getUsername(),
                        r.getUser().getPhone(),
                        r.getParticipantGroups(),
                        r.getMeetingPurpose(),
                        r.getAttendeeCount(),
                        r.getStatus()
                ))
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<Reservation> getDailySchedule(LocalDate date, ZoneId zoneId) {
        OffsetDateTime start = date.atStartOfDay(zoneId).toOffsetDateTime();
        OffsetDateTime end = date.plusDays(1).atStartOfDay(zoneId).toOffsetDateTime();
        return reservationRepository.findApprovedByDay(start, end);
    }

    /**
     * Returns map: status -> count (processing/approved/rejected)
     */
    @Transactional(readOnly = true)
    public Map<Status, Long> getMonthlyStats(YearMonth ym, ZoneId zoneId) {
        OffsetDateTime start = ym.atDay(1).atStartOfDay(zoneId).toOffsetDateTime();
        OffsetDateTime end = ym.plusMonths(1).atDay(1).atStartOfDay(zoneId).toOffsetDateTime();

        Map<Status, Long> result = new EnumMap<>(Status.class);
        for (Object[] row : reservationRepository.countByStatusInRange(start, end)) {
            Status status = (Status) row[0];
            Long count = (Long) row[1];
            result.put(status, count);
        }
        // ensure missing statuses show as 0
        for (Status s : Status.values()) result.putIfAbsent(s, 0L);
        return result;
    }
}
