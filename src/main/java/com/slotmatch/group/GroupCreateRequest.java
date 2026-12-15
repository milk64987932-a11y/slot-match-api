package com.slotmatch.group;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record GroupCreateRequest(@NotBlank @Size(max = 255) String name) {
}
