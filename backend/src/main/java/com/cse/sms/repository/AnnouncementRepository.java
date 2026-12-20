package com.cse.sms.repository;

import com.cse.sms.entity.Announcement;
import com.cse.sms.entity.AnnouncementStatus;
import com.cse.sms.entity.AnnouncementTarget;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.List;

@Repository
public interface AnnouncementRepository extends JpaRepository<Announcement, Long> {

    List<Announcement> findByStatusOrderByPublishedAtDesc(AnnouncementStatus status);

    List<Announcement> findByTargetRoleAndStatusOrderByPublishedAtDesc(
            AnnouncementTarget targetRole, AnnouncementStatus status
    );

    List<Announcement> findByCourse_IdOrderByPublishedAtDesc(Long courseId);

    long countByStatus(AnnouncementStatus status);

    /** Admin view: every status, with an optional course filter. */
    @Query("""
            SELECT a FROM Announcement a
            WHERE (:courseId IS NULL OR a.course.id = :courseId)
              AND (:search IS NULL OR :search = ''
                   OR LOWER(a.title) LIKE LOWER(CONCAT('%', :search, '%')))
            """)
    Page<Announcement> searchAll(
            @Param("search") String search, @Param("courseId") Long courseId, Pageable pageable
    );

    /** Non-admin view: published, in date, role-targeted and course-relevant only. */
    @Query("""
            SELECT a FROM Announcement a
            WHERE a.status = :status
              AND (a.publishedAt IS NULL OR a.publishedAt <= :now)
              AND (a.expiresAt IS NULL OR a.expiresAt > :now)
              AND (a.targetRole = :allTarget OR a.targetRole = :roleTarget)
              AND (a.course IS NULL OR a.course.id IN :courseIds)
              AND (:search IS NULL OR :search = ''
                   OR LOWER(a.title) LIKE LOWER(CONCAT('%', :search, '%')))
            """)
    Page<Announcement> findVisible(
            @Param("status") AnnouncementStatus status,
            @Param("now") LocalDateTime now,
            @Param("allTarget") AnnouncementTarget allTarget,
            @Param("roleTarget") AnnouncementTarget roleTarget,
            @Param("courseIds") Collection<Long> courseIds,
            @Param("search") String search,
            Pageable pageable
    );
}
