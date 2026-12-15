package com.slotmatch.group;

import com.slotmatch.global.BusinessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class GroupService {

    private final GroupRepository groupRepository;

    public GroupService(GroupRepository groupRepository) {
        this.groupRepository = groupRepository;
    }

    @Transactional
    public GroupResponse create(GroupCreateRequest request) {
        return GroupResponse.from(groupRepository.save(new Group(request.name())));
    }

    public Group getGroup(Long groupId) {
        return groupRepository.findById(groupId)
                .orElseThrow(() -> BusinessException.notFound("그룹을 찾을 수 없습니다."));
    }
}
