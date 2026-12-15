package com.slotmatch.availability;

import java.time.DayOfWeek;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface AvailabilityRepository extends JpaRepository<Availability, Long> {

    @Query("""
            select a from Availability a
            join fetch a.member m
            where m.group.id = :groupId and a.timeSlot.dayOfWeek = :dayOfWeek
            order by m.id, a.id
            """)
    List<Availability> findByGroupAndDay(Long groupId, DayOfWeek dayOfWeek);
}
