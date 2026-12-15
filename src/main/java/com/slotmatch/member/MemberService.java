package com.slotmatch.member;

import com.slotmatch.global.BusinessException;
import com.slotmatch.group.GroupService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class MemberService {

    private final MemberRepository memberRepository;
    private final GroupService groupService;

    public MemberService(MemberRepository memberRepository, GroupService groupService) {
        this.memberRepository = memberRepository;
        this.groupService = groupService;
    }

    @Transactional
    public MemberResponse create(Long groupId, MemberCreateRequest request) {
        Member member = new Member(groupService.getGroup(groupId), request.name());
        return MemberResponse.from(memberRepository.save(member));
    }

    public Member getMember(Long memberId) {
        return memberRepository.findById(memberId)
                .orElseThrow(() -> BusinessException.notFound("멤버를 찾을 수 없습니다."));
    }
}
