package com.slotmatch.task;

import com.slotmatch.global.TimeSlot;
import com.slotmatch.group.Group;
import com.slotmatch.member.Member;
import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

@Entity
public class Task {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "group_id", nullable = false)
    private Group group;

    @Column(nullable = false)
    private String name;

    @Embedded
    private TimeSlot timeSlot;

    /** 담당자가 정해지기 전에는 null */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assignee_id")
    private Member assignee;

    protected Task() {
    }

    public Task(Group group, String name, TimeSlot timeSlot) {
        this.group = group;
        this.name = name;
        this.timeSlot = timeSlot;
    }

    public void assignTo(Member member) {
        this.assignee = member;
    }

    public Long getId() {
        return id;
    }

    public Group getGroup() {
        return group;
    }

    public String getName() {
        return name;
    }

    public TimeSlot getTimeSlot() {
        return timeSlot;
    }

    public Member getAssignee() {
        return assignee;
    }
}
