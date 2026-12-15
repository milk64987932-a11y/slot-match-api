package com.slotmatch.availability;

import com.slotmatch.global.ApiResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class AvailabilityController {

    private final AvailabilityService availabilityService;

    public AvailabilityController(AvailabilityService availabilityService) {
        this.availabilityService = availabilityService;
    }

    @PostMapping("/members/{memberId}/availabilities")
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<AvailabilityResponse> create(@PathVariable Long memberId,
                                                    @Valid @RequestBody AvailabilityCreateRequest request) {
        return ApiResponse.ok(availabilityService.create(memberId, request));
    }
}
