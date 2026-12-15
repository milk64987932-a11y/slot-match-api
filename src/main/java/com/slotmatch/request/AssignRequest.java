package com.slotmatch.request;

import com.slotmatch.global.BusinessException;
import com.slotmatch.member.Member;
import com.slotmatch.task.Task;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Version;

@Entity
public class AssignRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "task_id", nullable = false)
    private Task task;

    /** 요청받은 멤버 */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "member_id", nullable = false)
    private Member member;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AssignRequestStatus status;

    /** 같은 요청의 수락과 거절이 동시에 들어와도 하나만 성공하게 한다. */
    @Version
    private Long version;

    protected AssignRequest() {
    }

    public AssignRequest(Task task, Member member) {
        if (!member.belongsTo(task.getGroup())) {
            throw BusinessException.badRequest("같은 그룹의 멤버에게만 요청할 수 있습니다.");
        }
        this.task = task;
        this.member = member;
        this.status = AssignRequestStatus.PENDING;
    }

    public void accept(Long actorId) {
        changeStatus(actorId, AssignRequestStatus.ACCEPTED);
        task.assignTo(member);
    }

    public void reject(Long actorId) {
        changeStatus(actorId, AssignRequestStatus.REJECTED);
    }

    private void changeStatus(Long actorId, AssignRequestStatus next) {
        if (!member.getId().equals(actorId)) {
            throw BusinessException.forbidden("요청받은 본인만 처리할 수 있습니다.");
        }
        if (status != AssignRequestStatus.PENDING) {
            throw BusinessException.conflict("이미 처리된 요청입니다.");
        }
        this.status = next;
    }

    public Long getId() {
        return id;
    }

    public Task getTask() {
        return task;
    }

    public Member getMember() {
        return member;
    }

    public AssignRequestStatus getStatus() {
        return status;
    }
}
