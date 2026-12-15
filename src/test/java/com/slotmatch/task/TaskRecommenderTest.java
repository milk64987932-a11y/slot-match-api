package com.slotmatch.task;

import static org.assertj.core.api.Assertions.assertThat;

import com.slotmatch.availability.Availability;
import com.slotmatch.global.TimeSlot;
import com.slotmatch.group.Group;
import com.slotmatch.member.Member;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class TaskRecommenderTest {

    private final TaskRecommender recommender = new TaskRecommender();
    private final Member member = new Member(new Group("스터디"), "민지");
    private final TimeSlot task = slot(DayOfWeek.MONDAY, "10:00", "12:00");

    @Test
    @DisplayName("가능 시간이 할 일 시간과 딱 맞으면 추천한다")
    void exactMatch() {
        assertThat(recommend(slot(DayOfWeek.MONDAY, "10:00", "12:00"))).containsExactly(member);
    }

    @Test
    @DisplayName("가능 시간이 할 일 시간보다 넓으면 추천한다")
    void widerThanTask() {
        assertThat(recommend(slot(DayOfWeek.MONDAY, "09:00", "13:00"))).containsExactly(member);
    }

    @Test
    @DisplayName("시작이 1분 늦으면 추천하지 않는다")
    void startsTooLate() {
        assertThat(recommend(slot(DayOfWeek.MONDAY, "10:01", "12:00"))).isEmpty();
    }

    @Test
    @DisplayName("끝이 1분 이르면 추천하지 않는다")
    void endsTooEarly() {
        assertThat(recommend(slot(DayOfWeek.MONDAY, "10:00", "11:59"))).isEmpty();
    }

    @Test
    @DisplayName("시간이 맞아도 요일이 다르면 추천하지 않는다")
    void differentDay() {
        assertThat(recommend(slot(DayOfWeek.TUESDAY, "10:00", "12:00"))).isEmpty();
    }

    @Test
    @DisplayName("조건을 만족하는 가능 시간이 여러 개여도 멤버는 한 번만 나온다")
    void noDuplicateMembers() {
        assertThat(recommend(
                slot(DayOfWeek.MONDAY, "09:00", "12:00"),
                slot(DayOfWeek.MONDAY, "10:00", "13:00"))).containsExactly(member);
    }

    private List<Member> recommend(TimeSlot... slots) {
        List<Availability> availabilities = Arrays.stream(slots)
                .map(slot -> new Availability(member, slot))
                .toList();
        return recommender.recommend(task, availabilities);
    }

    private static TimeSlot slot(DayOfWeek day, String start, String end) {
        return new TimeSlot(day, LocalTime.parse(start), LocalTime.parse(end));
    }
}
