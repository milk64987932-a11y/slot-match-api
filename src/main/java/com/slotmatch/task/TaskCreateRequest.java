package com.slotmatch.task;

import com.slotmatch.global.TimeSlot;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.DayOfWeek;
import java.time.LocalTime;

public record TaskCreateRequest(
        @NotBlank @Size(max = 255) String name,
        @NotNull DayOfWeek dayOfWeek,
        @NotNull LocalTime startTime,
        @NotNull LocalTime endTime
) {

    public TimeSlot toTimeSlot() {
        return new TimeSlot(dayOfWeek, startTime, endTime);
    }
}
