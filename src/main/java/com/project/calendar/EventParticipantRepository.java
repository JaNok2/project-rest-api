package com.project.calendar;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import com.project.calendar.dto.ParticipantAttendanceRowDto;

// repository for participants of an event
public interface EventParticipantRepository extends JpaRepository<EventParticipant, EventParticipantId> {

    List<EventParticipant> findByEvent_Id(String eventId);
    void deleteByEvent_Id(String eventId);
    boolean existsByEvent_IdAndUser_Id(String eventId, String userId);

    Optional<EventParticipant> findByEvent_IdAndUser_Id(String eventId, String userId);

    @Query("""
        select ep from EventParticipant ep
        join fetch ep.user u
        where ep.event.id = :eventId
    """)
    List<EventParticipant> findByEventIdWithUser(@Param("eventId") String eventId);

    @Query("""
        select ep from EventParticipant ep
        join fetch ep.user u
        where ep.event.id = :eventId and u.id = :userId
    """)
    Optional<EventParticipant> findByEventIdAndUserIdWithUser(
            @Param("eventId") String eventId,
            @Param("userId") String userId
    );

    // ✅ нужно для полного удаления пользователя
    @Modifying
    @Query(value = "delete from event_participants where user_id = :userId", nativeQuery = true)
    void deleteByUserId(@Param("userId") String userId);

    // bulk attendance updates
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
        update EventParticipant ep
        set ep.attendanceStatus = :status,
            ep.attendanceMarkedAt = :markedAt
        where ep.event.id = :eventId
          and (:includeOrganizer = true or ep.role <> com.project.calendar.ParticipantRole.ORGANIZER)
    """)
    int updateAttendanceForAll(
            @Param("eventId") String eventId,
            @Param("status") AttendanceStatus status,
            @Param("markedAt") Instant markedAt,
            @Param("includeOrganizer") boolean includeOrganizer
    );

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
        update EventParticipant ep
        set ep.attendanceStatus = :status,
            ep.attendanceMarkedAt = :markedAt
        where ep.event.id = :eventId
          and ep.user.id in :userIds
    """)
    int updateAttendanceForUsers(
            @Param("eventId") String eventId,
            @Param("userIds") List<String> userIds,
            @Param("status") AttendanceStatus status,
            @Param("markedAt") Instant markedAt
    );

    @Query("""
        select new com.project.calendar.dto.ParticipantAttendanceRowDto(
            ep.event.id,
            ep.event.title,
            ep.event.startAt,
            ep.event.endAt,
            ep.event.status,
            ep.attendanceStatus,
            ep.attendanceMarkedAt
        )
        from EventParticipant ep
        where ep.user.id = :userId
        order by ep.event.startAt desc
    """)
    List<ParticipantAttendanceRowDto> findAttendanceHistoryForUser(@Param("userId") String userId);
}
