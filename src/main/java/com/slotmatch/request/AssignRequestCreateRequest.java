package com.slotmatch.request;

import jakarta.validation.constraints.NotNull;

public record AssignRequestCreateRequest(@NotNull Long memberId) {
}
