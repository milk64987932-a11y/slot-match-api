package com.slotmatch.task;

import com.slotmatch.availability.Availability;
import com.slotmatch.availability.AvailabilityRepository;
import com.slotmatch.global.BusinessException;
import com.slotmatch.group.GroupService;
import com.slotmatch.member.MemberResponse;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class TaskService {

    private final TaskRepository taskRepository;
    private final AvailabilityRepository availabilityRepository;
    private final GroupService groupService;
    private final TaskRecommender taskRecommender;

    public TaskService(TaskRepository taskRepository, AvailabilityRepository availabilityRepository,
                       GroupService groupService, TaskRecommender taskRecommender) {
        this.taskRepository = taskRepository;
        this.availabilityRepository = availabilityRepository;
        this.groupService = groupService;
        this.taskRecommender = taskRecommender;
    }

    @Transactional
    public TaskResponse create(Long groupId, TaskCreateRequest request) {
        Task task = new Task(groupService.getGroup(groupId), request.name(), request.toTimeSlot());
        return TaskResponse.from(taskRepository.save(task));
    }

    public List<MemberResponse> recommend(Long taskId) {
        Task task = getTask(taskId);
        List<Availability> candidates = availabilityRepository.findByGroupAndDay(
                task.getGroup().getId(), task.getTimeSlot().getDayOfWeek());
        return taskRecommender.recommend(task.getTimeSlot(), candidates).stream()
                .map(MemberResponse::from)
                .toList();
    }

    public Task getTask(Long taskId) {
        return taskRepository.findById(taskId)
                .orElseThrow(() -> BusinessException.notFound("할 일을 찾을 수 없습니다."));
    }
}
