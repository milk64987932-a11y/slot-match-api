package com.slotmatch.request;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;
import com.slotmatch.member.Member;
import com.slotmatch.task.TaskRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

/** 실제 커밋 결과를 확인하려고 테스트에 @Transactional을 걸지 않는다. 데이터는 테스트마다 새로 만든다. */
@SpringBootTest
@AutoConfigureMockMvc
class AssignRequestIntegrationTest {

    @Autowired
    private MockMvc mockMvc;
    @Autowired
    private TaskRepository taskRepository;
    @Autowired
    private AssignRequestRepository assignRequestRepository;

    private long groupId;
    private long memberId;
    private long otherMemberId;
    private long taskId;
    private long requestId;

    @BeforeEach
    void setUp() throws Exception {
        groupId = create("/groups", "{\"name\":\"스터디\"}");
        memberId = createMember(groupId, "민지");
        otherMemberId = createMember(groupId, "준호");
        taskId = create("/groups/" + groupId + "/tasks", taskBody("10:00", "12:00"));
        requestId = create("/tasks/" + taskId + "/requests", "{\"memberId\":" + memberId + "}");
    }

    @Test
    @DisplayName("본인이 수락하면 요청은 ACCEPTED, 담당자는 본인이 된다")
    void accept() throws Exception {
        handle("accept", memberId)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.status").value("ACCEPTED"));

        assertStored(AssignRequestStatus.ACCEPTED, memberId);
    }

    @Test
    @DisplayName("본인이 거절하면 요청은 REJECTED, 담당자는 그대로다")
    void reject() throws Exception {
        handle("reject", memberId)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.status").value("REJECTED"));

        assertStored(AssignRequestStatus.REJECTED, null);
    }

    @Test
    @DisplayName("본인이 아닌 멤버가 수락하거나 거절하면 403이고 아무것도 바뀌지 않는다")
    void handledByOther() throws Exception {
        handle("accept", otherMemberId)
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").isNotEmpty());
        handle("reject", otherMemberId).andExpect(status().isForbidden());

        assertStored(AssignRequestStatus.PENDING, null);
    }

    @Test
    @DisplayName("이미 수락한 요청을 다시 처리하면 409이고 결과가 유지된다")
    void handleAcceptedAgain() throws Exception {
        handle("accept", memberId).andExpect(status().isOk());

        handle("accept", memberId).andExpect(status().isConflict());
        handle("reject", memberId).andExpect(status().isConflict());

        assertStored(AssignRequestStatus.ACCEPTED, memberId);
    }

    @Test
    @DisplayName("이미 거절한 요청을 수락하면 409이고 담당자가 생기지 않는다")
    void acceptRejected() throws Exception {
        handle("reject", memberId).andExpect(status().isOk());

        handle("accept", memberId).andExpect(status().isConflict());

        assertStored(AssignRequestStatus.REJECTED, null);
    }

    @Test
    @DisplayName("X-Member-Id 헤더가 없으면 400")
    void missingHeader() throws Exception {
        mockMvc.perform(post("/requests/" + requestId + "/accept")).andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("다른 그룹 멤버에게 요청하면 400")
    void requestToOtherGroup() throws Exception {
        long otherGroupId = create("/groups", "{\"name\":\"다른 그룹\"}");
        long outsiderId = createMember(otherGroupId, "서연");

        postJson("/tasks/" + taskId + "/requests", "{\"memberId\":" + outsiderId + "}")
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("시작 시각이 끝 시각보다 앞이 아니면 400")
    void invalidTime() throws Exception {
        postJson("/groups/" + groupId + "/tasks", taskBody("12:00", "12:00"))
                .andExpect(status().isBadRequest());
        postJson("/members/" + memberId + "/availabilities", availabilityBody("13:00", "12:00"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("추천 API는 같은 그룹에서 할 일 시간을 포함하는 멤버만 돌려준다")
    void recommendations() throws Exception {
        long otherGroupId = create("/groups", "{\"name\":\"다른 그룹\"}");
        long outsiderId = createMember(otherGroupId, "서연");
        create("/members/" + memberId + "/availabilities", availabilityBody("10:00", "12:00"));
        create("/members/" + otherMemberId + "/availabilities", availabilityBody("10:30", "12:00"));
        create("/members/" + outsiderId + "/availabilities", availabilityBody("09:00", "18:00"));

        mockMvc.perform(get("/tasks/" + taskId + "/recommendations"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].id").value(memberId));
    }

    private void assertStored(AssignRequestStatus expectedStatus, Long expectedAssigneeId) {
        assertThat(assignRequestRepository.findById(requestId).orElseThrow().getStatus()).isEqualTo(expectedStatus);
        Member assignee = taskRepository.findById(taskId).orElseThrow().getAssignee();
        assertThat(assignee == null ? null : assignee.getId()).isEqualTo(expectedAssigneeId);
    }

    private ResultActions handle(String action, long actorId) throws Exception {
        return mockMvc.perform(post("/requests/" + requestId + "/" + action).header("X-Member-Id", actorId));
    }

    private long createMember(long groupId, String name) throws Exception {
        return create("/groups/" + groupId + "/members", "{\"name\":\"" + name + "\"}");
    }

    private long create(String url, String body) throws Exception {
        String response = postJson(url, body)
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return ((Number) JsonPath.read(response, "$.data.id")).longValue();
    }

    private ResultActions postJson(String url, String body) throws Exception {
        return mockMvc.perform(post(url).contentType(MediaType.APPLICATION_JSON).content(body));
    }

    private static String taskBody(String start, String end) {
        return """
                {"name":"발표 준비","dayOfWeek":"MONDAY","startTime":"%s","endTime":"%s"}
                """.formatted(start, end);
    }

    private static String availabilityBody(String start, String end) {
        return """
                {"dayOfWeek":"MONDAY","startTime":"%s","endTime":"%s"}
                """.formatted(start, end);
    }
}
