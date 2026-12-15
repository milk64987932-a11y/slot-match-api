package com.slotmatch.request;

public record AssignRequestResponse(Long id, Long taskId, Long memberId, AssignRequestStatus status) {

    public static AssignRequestResponse from(AssignRequest request) {
        return new AssignRequestResponse(request.getId(), request.getTask().getId(),
                request.getMember().getId(), request.getStatus());
    }
}
