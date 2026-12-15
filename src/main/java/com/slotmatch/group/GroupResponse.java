package com.slotmatch.group;

public record GroupResponse(Long id, String name) {

    public static GroupResponse from(Group group) {
        return new GroupResponse(group.getId(), group.getName());
    }
}
