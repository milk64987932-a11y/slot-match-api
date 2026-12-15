package com.slotmatch.availability;

import com.slotmatch.global.TimeSlot;
import java.time.DayOfWeek;
import java.time.LocalTime;

public record AvailabilityResponse(
        Long id,
        Long memberId,
        DayOfWeek dayOfWeek,
        LocalTime startTime,
        LocalTime endTime
) {

    public static AvailabilityResponse from(Availability availability) {
        TimeSlot slot = availability.getTimeSlot();
        return new AvailabilityResponse(availability.getId(), availability.getMember().getId(),
                slot.getDayOfWeek(), slot.getStartTime(), slot.getEndTime());
    }
}
