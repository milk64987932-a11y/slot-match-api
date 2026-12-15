package com.slotmatch.member;

public record MemberResponse(Long id, Long groupId, String name) {

    public static MemberResponse from(Member member) {
        return new MemberResponse(member.getId(), member.getGroup().getId(), member.getName());
    }
}
