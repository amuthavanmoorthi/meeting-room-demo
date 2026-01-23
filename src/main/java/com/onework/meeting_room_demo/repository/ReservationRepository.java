package com.onework.meeting_room_demo.repository;

import com.onework.meeting_room_demo.entity.Reservation;
import com.onework.meeting_room_demo.entity.Status;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.time.OffsetDateTime;
import java.util.List;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    // Overlap exists if (start < existingEnd) AND (end > existingStart)
    // Checks APPROVED only (used for approval validation)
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

    /**
     * FIX 3: Block conflicts at creation time.
     * Rule: new reservation cannot overlap with any reservation in same room
     * that is still active (processing or approved).
     */
    @Query("""
        SELECT (COUNT(r) > 0) FROM Reservation r
        WHERE r.room.id = :roomId
          AND r.status IN (
              com.onework.meeting_room_demo.entity.Status.processing,
              com.onework.meeting_room_demo.entity.Status.approved
          )
          AND r.startTime < :end
          AND r.endTime > :start
    """)
    boolean existsActiveOverlap(@Param("roomId") Long roomId,
                                @Param("start") OffsetDateTime start,
                                @Param("end") OffsetDateTime end);

    // Daily schedule: approved reservations within day range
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

    // Monthly status summary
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

    /**
     * FIX 1 + FIX 5 + FIX 6:
     * Filtered overview for reservations page / calendar.
     *
     * IMPORTANT (Fix 6):
     * Range filtering uses OVERLAP logic so calendar does not miss cross-boundary events:
     *   r.startTime < end  AND  r.endTime > start
     *
     * Null-safe:
     * - if start is null => ignore lower bound
     * - if end is null => ignore upper bound
     */
    @Query("""
        SELECT r FROM Reservation r
        JOIN FETCH r.room
        JOIN FETCH r.user
        WHERE (:roomId IS NULL OR r.room.id = :roomId)
          AND (:status IS NULL OR r.status = :status)
          AND (:roomName IS NULL OR LOWER(r.room.name) LIKE LOWER(CONCAT('%', :roomName, '%')))
          AND (:start IS NULL OR r.endTime > :start)
          AND (:end IS NULL OR r.startTime < :end)
        ORDER BY r.startTime DESC
    """)
    List<Reservation> findAllFilteredWithJoin(@Param("start") OffsetDateTime start,
                                              @Param("end") OffsetDateTime end,
                                              @Param("status") Status status,
                                              @Param("roomId") Long roomId,
                                              @Param("roomName") String roomName);

    /**
     * FIX 5: Get reservations by roomId (JOIN room + user).
     */
    @Query("""
        SELECT r FROM Reservation r
        JOIN FETCH r.room
        JOIN FETCH r.user
        WHERE r.room.id = :roomId
        ORDER BY r.startTime DESC
    """)
    List<Reservation> findAllByRoomIdWithJoin(@Param("roomId") Long roomId);

    /**
     * FIX 5: Search by room name (JOIN room + user).
     */
    @Query("""
        SELECT r FROM Reservation r
        JOIN FETCH r.room
        JOIN FETCH r.user
        WHERE LOWER(r.room.name) LIKE LOWER(CONCAT('%', :roomName, '%'))
        ORDER BY r.startTime DESC
    """)
    List<Reservation> findAllByRoomNameWithJoin(@Param("roomName") String roomName);
}
