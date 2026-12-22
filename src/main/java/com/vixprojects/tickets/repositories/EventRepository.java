package com.vixprojects.tickets.repositories;

import com.vixprojects.tickets.domain.entities.Event;
import com.vixprojects.tickets.domain.entities.EventStatusEnum;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface EventRepository extends JpaRepository<Event, UUID> {
    Page<Event> findByOrganizerId(UUID organizerId, Pageable pageable);
    Optional<Event> findByIdAndOrganizerId(UUID id, UUID organizerId);

    Page<Event> findByStatus(EventStatusEnum status, Pageable pageable);


    @Query(value = "SELECT * FROM events WHERE status = 'PUBLISHED' " +
            "AND (:searchTerm IS NULL OR (to_tsvector('english', COALESCE (name, '') || ' ' || COALESCE (venue, '')) @@ plainto_tsquery('english', :searchTerm))) " +
            "AND (:dateFrom IS NULL OR event_start >= CAST(:dateFrom AS DATE)) " +
            "AND (:dateTo IS NULL OR event_start < CAST(:dateTo AS DATE) + INTERVAL '1 day') ",
            countQuery = "SELECT count(*) FROM events WHERE status = 'PUBLISHED' " +
                    "AND (:searchTerm IS NULL OR (to_tsvector('english', COALESCE (name, '') || ' ' || COALESCE(venue, '')) @@ plainto_tsquery('english', :searchTerm))) " +
                    "AND (:dateFrom IS NULL OR event_start >= CAST(:dateFrom AS DATE)) " +
                    "AND (:dateTo IS NULL OR event_start < CAST(:dateTo AS DATE) + INTERVAL '1 day') ",
            nativeQuery = true)
    Page<Event> searchEvents(@Param("searchTerm") String searchTerm,
                             @Param("dateFrom") String dateFrom,
                             @Param("dateTo") String dateTo,
                             Pageable pageable);
    Optional<Event> findByIdAndStatus(UUID id, EventStatusEnum status);
}
