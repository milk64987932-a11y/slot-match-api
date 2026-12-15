package com.slotmatch.task;

import com.slotmatch.availability.Availability;
import com.slotmatch.global.TimeSlot;
import com.slotmatch.member.Member;
import java.util.List;
import org.springframework.stereotype.Component;

/** 가능 시간 목록에서 할 일을 맡을 수 있는 멤버를 고른다. DB를 모르는 순수 로직이다. */
@Component
public class TaskRecommender {

    public List<Member> recommend(TimeSlot taskSlot, List<Availability> availabilities) {
        return availabilities.stream()
                .filter(availability -> availability.getTimeSlot().covers(taskSlot))
                .map(Availability::getMember)
                .distinct() // 조건을 만족하는 가능 시간이 여러 개여도 멤버는 한 번만
                .toList();
    }
}
