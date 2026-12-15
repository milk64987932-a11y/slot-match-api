package com.slotmatch.task;

import com.slotmatch.global.TimeSlot;
import com.slotmatch.member.Member;
import java.time.DayOfWeek;
import java.time.LocalTime;

public record TaskResponse(
        Long id,
        Long groupId,
        String name,
        DayOfWeek dayOfWeek,
        LocalTime startTime,
        LocalTime endTime,
        Long assigneeId
) {

    public static TaskResponse from(Task task) {
        TimeSlot slot = task.getTimeSlot();
        Member assignee = task.getAssignee();
        return new TaskResponse(task.getId(), task.getGroup().getId(), task.getName(),
                slot.getDayOfWeek(), slot.getStartTime(), slot.getEndTime(),
                assignee == null ? null : assignee.getId());
    }
}
