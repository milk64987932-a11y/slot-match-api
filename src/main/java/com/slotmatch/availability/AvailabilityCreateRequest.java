package com.slotmatch.availability;

import com.slotmatch.global.TimeSlot;
import jakarta.validation.constraints.NotNull;
import java.time.DayOfWeek;
import java.time.LocalTime;

public record AvailabilityCreateRequest(
        @NotNull DayOfWeek dayOfWeek,
        @NotNull LocalTime startTime,
        @NotNull LocalTime endTime
) {

    public TimeSlot toTimeSlot() {
        return new TimeSlot(dayOfWeek, startTime, endTime);
    }
}
