package com.slotmatch.member;

import com.slotmatch.group.Group;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

@Entity
public class Member {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "group_id", nullable = false)
    private Group group;

    @Column(nullable = false)
    private String name;

    protected Member() {
    }

    public Member(Group group, String name) {
        this.group = group;
        this.name = name;
    }

    public boolean belongsTo(Group other) {
        return group.getId().equals(other.getId());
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
}
