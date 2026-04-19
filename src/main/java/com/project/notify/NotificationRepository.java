package com.project.notify;

import com.project.user.User;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Long> {

    @Query("""
        select n from Notification n
        where n.user = :user
        order by n.createdAt desc
    """)
    List<Notification> findAllFor(@Param("user") User user);

    @Query("""
        select n from Notification n
        where n.user = :user and n.readAt is null
        order by n.createdAt desc
    """)
    List<Notification> findUnreadFor(@Param("user") User user);

    @Query("select count(n) from Notification n where n.user = :user and n.readAt is null")
    long countUnread(@Param("user") User user);

    @Modifying
    @Query("update Notification n set n.readAt = CURRENT_TIMESTAMP where n.user = :user and n.readAt is null")
    int markAllRead(@Param("user") User user);

    // ✅ нужно для полного удаления пользователя
    @Modifying
    @Query(value = "delete from notifications where user_id = :userId", nativeQuery = true)
    void deleteByUserId(@Param("userId") String userId);
}
