package com.onework.meeting_room_demo.repository;

import com.onework.meeting_room_demo.entity.Reservation;
import com.onework.meeting_room_demo.entity.Status;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.time.OffsetDateTime;
import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    // 1) No overlap check: overlap exists if (start < existingEnd) AND (end > existingStart)
    // We check against APPROVED reservations only
    @Query(""" 
SELECT (COUNT(r) > 0) FROM Reservation r
    WHERE r.room.id = :roomId
      AND r.status = com.onework.meeting_room_demo.entity.Status.approved
      AND r.id <> :reservationId
      AND r.startTime < :end
      AND r.endTime > :start
""")
    boolean existsApprovedOverlapExcludingSelf(@Param("roomId") Long roomId,
                                               @Param("reservationId") Long reservationId,
                                               @Param("start") OffsetDateTime start,
                                               @Param("end") OffsetDateTime end);


    // 2) Join query by roomId (room + user included)
    @Query("""
        SELECT r FROM Reservation r
        JOIN FETCH r.room
        JOIN FETCH r.user
        WHERE r.room.id = :roomId
        ORDER BY r.startTime
    """)
    List<Reservation> findAllByRoomIdWithJoin(@Param("roomId") Long roomId);

    // 3) Daily schedule: approved reservations within day range
    @Query("""
        SELECT r FROM Reservation r
        JOIN FETCH r.room
        JOIN FETCH r.user
        WHERE r.status = com.onework.meeting_room_demo.entity.Status.approved
          AND r.startTime >= :dayStart
          AND r.startTime < :dayEnd
        ORDER BY r.startTime
    """)
    List<Reservation> findApprovedByDay(@Param("dayStart") OffsetDateTime dayStart,
                                        @Param("dayEnd") OffsetDateTime dayEnd);

    // 4) Monthly status summary
    @Query("""
        SELECT r.status, COUNT(r) FROM Reservation r
        WHERE r.startTime >= :monthStart AND r.startTime < :monthEnd
        GROUP BY r.status
    """)
    List<Object[]> countByStatusInRange(@Param("monthStart") OffsetDateTime monthStart,
                                        @Param("monthEnd") OffsetDateTime monthEnd);

    @Query("""
    SELECT r FROM Reservation r
    JOIN FETCH r.room
    JOIN FETCH r.user
    ORDER BY r.startTime DESC
""")
    List<Reservation> findAllWithJoin();

}
