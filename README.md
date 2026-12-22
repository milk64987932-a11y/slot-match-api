# slot-match-api

공유된 가능 시간으로 담당자를 추천하고, 요청·수락으로 역할을 나누는 API

## 기술 스택

Java 21, Spring Boot 3.5, Spring Web, Spring Data JPA, Validation, H2(인메모리), Gradle

## 실행

```powershell
.\gradlew.bat bootRun   # http://localhost:8080
.\gradlew.bat test
```

## API

| 메서드 | 경로 | 설명 | 요청 | 주요 실패 |
|---|---|---|---|---|
| POST | `/groups` | 그룹 생성 | `name` | 400 |
| POST | `/groups/{groupId}/members` | 그룹에 멤버 추가 | `name` | 400, 404 |
| POST | `/members/{memberId}/availabilities` | 가능 시간 등록 | `dayOfWeek`, `startTime`, `endTime` | 400, 404 |
| POST | `/groups/{groupId}/tasks` | 할 일 생성 | `name`, `dayOfWeek`, `startTime`, `endTime` | 400, 404 |
| GET | `/tasks/{taskId}/recommendations` | 담당 가능한 멤버 추천 | - | 404 |
| POST | `/tasks/{taskId}/requests` | 멤버에게 담당 요청 | `memberId` | 400(다른 그룹), 404 |
| POST | `/requests/{requestId}/accept` | 요청 수락 | 헤더 `X-Member-Id` | 400, 403, 404, 409 |
| POST | `/requests/{requestId}/reject` | 요청 거절 | 헤더 `X-Member-Id` | 400, 403, 404, 409 |

생성 API는 201, 나머지는 200을 돌려준다. 요일은 `MONDAY`, 시각은 `10:00` 형식이다.

모든 응답은 같은 형태다.

```json
{ "success": true, "data": { "id": 1, "taskId": 1, "memberId": 1, "status": "ACCEPTED" }, "message": null }
```

```json
{ "success": false, "data": null, "message": "이미 처리된 요청입니다." }
```

## 설계하면서 고민한 점

### 추천 조건

- 조금이라도 겹치는 멤버가 아니라, 할 일을 **처음부터 끝까지** 맡을 수 있는 멤버만 추천한다. 조건은 요일이 같고 `availability.start <= task.start`, `availability.end >= task.end`인 것이다. 경계가 딱 맞는 경우도 포함한다.
- 그룹과 요일은 DB 쿼리로 먼저 좁히고, 시간 포함 여부는 `TimeSlot.covers()`에서 판단한다. 핵심 조건이 순수 자바 코드라서 DB 없이 단위 테스트할 수 있다.
- 시작 시각이 끝 시각보다 앞이어야 한다는 규칙은 `TimeSlot` 생성자에 두었다. 가능 시간과 할 일이 같은 검증을 공유한다.
- 가능 시간 하나가 할 일 전체를 포함해야 한다. 10~11시와 11~12시로 나눠 등록하면 10~12시 할 일에는 추천되지 않는다. 자정을 넘기는 시간도 지원하지 않는다.

### 상태 전환 규칙

- 가능한 전환은 `PENDING → ACCEPTED`, `PENDING → REJECTED` 두 가지뿐이다. 한 번 처리한 요청은 되돌릴 수 없다.
- 본인 확인(403)을 상태 확인(409)보다 먼저 한다. 요청받은 본인이 아니면 요청이 이미 처리됐는지도 알 수 없다.
- 규칙을 서비스가 아니라 `AssignRequest` 엔티티 안에 두어, 검사를 건너뛰고 상태를 바꿀 방법이 없게 했다.
- 한 할 일에 요청을 여러 개 보낼 수 있고, 나중에 수락한 멤버가 담당자가 된다.
- `X-Member-Id`는 요청자를 구분하는 값일 뿐 인증이 아니다. 실제로 운영하려면 로그인 같은 인증이 필요하다.

### 트랜잭션

- 수락하면 요청 상태와 할 일 담당자가 함께 바뀐다. 하나만 저장되면 "수락했는데 담당자가 없는" 상태가 생기므로 하나의 트랜잭션으로 묶었다.
- 같은 요청에 수락과 거절이 동시에 들어오면 둘 다 `PENDING`을 읽고 통과할 수 있다. `AssignRequest`에 `@Version`(낙관적 락)을 두어 먼저 커밋한 쪽만 성공하고, 늦은 쪽은 롤백된 뒤 409를 받는다.
Git 브랜치와 PR 연습중입니다.