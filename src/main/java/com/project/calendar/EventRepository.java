package com.project.calendar;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

// repository for Event entity with range query for a given user
public interface EventRepository extends JpaRepository<Event, String> {

    // find events that overlap [from,to) for a given user (as participant)
    @Query("""
        SELECT DISTINCT e
        FROM Event e
          JOIN e.participants ep
        WHERE ep.user.id = :userId
          AND e.startAt < :to
          AND e.endAt   > :from
        """)
    List<Event> findForUserBetween(@Param("userId") String userId,
                                   @Param("from") Instant from,
                                   @Param("to")   Instant to);

    // load event with participants and their users (and creator) to avoid N+1
    @EntityGraph(attributePaths = {"participants", "participants.user", "creator"})
    @Query("""
        SELECT e
        FROM Event e
        WHERE e.id = :id
        """)
    Optional<Event> findWithParticipantsAndUsersById(@Param("id") String id);

    @EntityGraph(attributePaths = {"participants", "participants.user", "creator"})
    @Query("""
        SELECT DISTINCT e
        FROM Event e
        LEFT JOIN e.participants ep
        WHERE e.startAt < :to AND e.endAt > :from
          AND (
            e.creator.id = :userId
            OR ep.user.id = :userId
          )
        """)
    List<Event> findForUserBetweenFull(@Param("userId") String userId,
                                       @Param("from") Instant from,
                                       @Param("to")   Instant to);

    boolean existsByIdAndCreator_Id(String eventId, String creatorId);

    @Query("""
        SELECT (COUNT(ep) > 0)
        FROM EventParticipant ep
        WHERE ep.event.id = :eventId AND ep.user.id = :userId
        """)
    boolean isParticipant(@Param("eventId") String eventId,
                          @Param("userId")  String userId);

    @Query(value = """
        SELECT ep.user_id, ep.event_id
        FROM event_participants ep
        JOIN events e ON e.id = ep.event_id
        WHERE e.status = 'ACTIVE'
          AND COALESCE(ep.remind_before_minutes, e.remind_before_minutes) IS NOT NULL
          AND ep.notified_at IS NULL
          AND TIMESTAMPADD(MINUTE,
                           -COALESCE(ep.remind_before_minutes, e.remind_before_minutes),
                           e.start_at) <= NOW()
          AND TIMESTAMPADD(MINUTE,
                           -COALESCE(ep.remind_before_minutes, e.remind_before_minutes),
                           e.start_at) >  DATE_SUB(NOW(), INTERVAL 120 SECOND)
        """, nativeQuery = true)
    List<Object[]> findParticipantsDueToRemind();

    @Modifying
    @Query(value = """
        UPDATE event_participants
        SET notified_at = :when
        WHERE event_id = :eventId AND user_id = :userId AND notified_at IS NULL
        """, nativeQuery = true)
    int markParticipantNotified(@Param("eventId") String eventId,
                                @Param("userId")  String userId,
                                @Param("when")    Instant when);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
        update Event e
        set e.creator.id = :newCreatorId
        where e.creator.id = :oldCreatorId
    """)
    int reassignCreator(@Param("oldCreatorId") String oldCreatorId,
                        @Param("newCreatorId") String newCreatorId);

}
