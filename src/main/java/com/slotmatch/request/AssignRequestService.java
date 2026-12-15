package com.slotmatch.request;

import com.slotmatch.global.BusinessException;
import com.slotmatch.member.MemberService;
import com.slotmatch.task.TaskService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AssignRequestService {

    private final AssignRequestRepository assignRequestRepository;
    private final TaskService taskService;
    private final MemberService memberService;

    public AssignRequestService(AssignRequestRepository assignRequestRepository, TaskService taskService,
                                MemberService memberService) {
        this.assignRequestRepository = assignRequestRepository;
        this.taskService = taskService;
        this.memberService = memberService;
    }

    @Transactional
    public AssignRequestResponse create(Long taskId, AssignRequestCreateRequest request) {
        AssignRequest assignRequest = new AssignRequest(
                taskService.getTask(taskId), memberService.getMember(request.memberId()));
        return AssignRequestResponse.from(assignRequestRepository.save(assignRequest));
    }

    /** 요청 상태와 할 일 담당자를 한 트랜잭션에서 함께 바꾼다. */
    @Transactional
    public AssignRequestResponse accept(Long requestId, Long actorId) {
        AssignRequest assignRequest = getRequest(requestId);
        assignRequest.accept(actorId);
        return AssignRequestResponse.from(assignRequest);
    }

    @Transactional
    public AssignRequestResponse reject(Long requestId, Long actorId) {
        AssignRequest assignRequest = getRequest(requestId);
        assignRequest.reject(actorId);
        return AssignRequestResponse.from(assignRequest);
    }

    private AssignRequest getRequest(Long requestId) {
        return assignRequestRepository.findById(requestId)
                .orElseThrow(() -> BusinessException.notFound("담당 요청을 찾을 수 없습니다."));
    }
}
