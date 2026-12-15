package com.slotmatch.global;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import java.time.DayOfWeek;
import java.time.LocalTime;

/** 요일 + 시작 시각 + 끝 시각. 시작이 끝보다 앞인 상태로만 만들어진다. */
@Embeddable
public class TimeSlot {

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DayOfWeek dayOfWeek;

    @Column(nullable = false)
    private LocalTime startTime;

    @Column(nullable = false)
    private LocalTime endTime;

    protected TimeSlot() {
    }

    public TimeSlot(DayOfWeek dayOfWeek, LocalTime startTime, LocalTime endTime) {
        if (!startTime.isBefore(endTime)) {
            throw BusinessException.badRequest("시작 시각은 끝 시각보다 앞이어야 합니다.");
        }
        this.dayOfWeek = dayOfWeek;
        this.startTime = startTime;
        this.endTime = endTime;
    }

    /** 같은 요일이고 other의 시간을 통째로 포함하는지. 경계가 같아도 포함으로 본다. */
    public boolean covers(TimeSlot other) {
        return dayOfWeek == other.dayOfWeek
                && !startTime.isAfter(other.startTime)
                && !endTime.isBefore(other.endTime);
    }

    public DayOfWeek getDayOfWeek() {
        return dayOfWeek;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }
}
