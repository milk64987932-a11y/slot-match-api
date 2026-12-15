package com.slotmatch.request;

import com.slotmatch.global.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AssignRequestController {

    private static final String MEMBER_ID_HEADER = "X-Member-Id";

    private final AssignRequestService assignRequestService;

    public AssignRequestController(AssignRequestService assignRequestService) {
        this.assignRequestService = assignRequestService;
    }

    @PostMapping("/tasks/{taskId}/requests")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<AssignRequestResponse> create(@PathVariable Long taskId,
                                                     @Valid @RequestBody AssignRequestCreateRequest request) {
        return ApiResponse.ok(assignRequestService.create(taskId, request));
    }

    @PostMapping("/requests/{requestId}/accept")
    public ApiResponse<AssignRequestResponse> accept(@PathVariable Long requestId,
                                                     @RequestHeader(MEMBER_ID_HEADER) Long memberId) {
        return ApiResponse.ok(assignRequestService.accept(requestId, memberId));
    }

    @PostMapping("/requests/{requestId}/reject")
    public ApiResponse<AssignRequestResponse> reject(@PathVariable Long requestId,
                                                     @RequestHeader(MEMBER_ID_HEADER) Long memberId) {
        return ApiResponse.ok(assignRequestService.reject(requestId, memberId));
    }
}
