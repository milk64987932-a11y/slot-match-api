package com.slotmatch.availability;

import com.slotmatch.member.MemberService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AvailabilityService {

    private final AvailabilityRepository availabilityRepository;
    private final MemberService memberService;

    public AvailabilityService(AvailabilityRepository availabilityRepository, MemberService memberService) {
        this.availabilityRepository = availabilityRepository;
        this.memberService = memberService;
    }

    @Transactional
    public AvailabilityResponse create(Long memberId, AvailabilityCreateRequest request) {
        Availability availability = new Availability(memberService.getMember(memberId), request.toTimeSlot());
        return AvailabilityResponse.from(availabilityRepository.save(availability));
    }
}
