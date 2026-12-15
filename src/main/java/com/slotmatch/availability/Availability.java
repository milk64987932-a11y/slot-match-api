package com.slotmatch.availability;

import com.slotmatch.global.TimeSlot;
import com.slotmatch.member.Member;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

@Entity
public class Availability {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "member_id", nullable = false)
    private Member member;

    @Embedded
    private TimeSlot timeSlot;

    protected Availability() {
    }

    public Availability(Member member, TimeSlot timeSlot) {
        this.member = member;
        this.timeSlot = timeSlot;
    }

    public Long getId() {
        return id;
    }

    public Member getMember() {
        return member;
    }

    public TimeSlot getTimeSlot() {
        return timeSlot;
    }
}
