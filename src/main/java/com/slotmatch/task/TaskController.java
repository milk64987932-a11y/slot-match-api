package com.slotmatch.task;

import com.slotmatch.global.ApiResponse;
import com.slotmatch.member.MemberResponse;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @PostMapping("/groups/{groupId}/tasks")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<TaskResponse> create(@PathVariable Long groupId,
                                            @Valid @RequestBody TaskCreateRequest request) {
        return ApiResponse.ok(taskService.create(groupId, request));
    }

    @GetMapping("/tasks/{taskId}/recommendations")
    public ApiResponse<List<MemberResponse>> recommend(@PathVariable Long taskId) {
        return ApiResponse.ok(taskService.recommend(taskId));
    }
}
