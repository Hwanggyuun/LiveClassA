# Live Class Assignment

## 프로젝트 개요

강의 수강 신청 시스템입니다. 강사는 강의를 등록하고 모집 상태를 변경할 수 있으며, 수강생은 열린 강의에 수강 신청할 수 있습니다.

핵심 목표는 정원이 제한된 강의에 여러 사용자가 동시에 신청하는 상황을 안전하게 처리하는 것입니다. 이를 위해 Spring Boot 애플리케이션 2개를 Nginx 뒤에 두고, 두 인스턴스가 공통 Redis를 바라보며 분산 락을 사용하도록 구성했습니다.

## 기술 스택

- Java 17
- Spring Boot 3.3.5
- Spring Web
- Spring Data JPA
- Spring Data Redis
- MySQL 8.4
- Redis 7.4
- Nginx
- Docker Compose
- springdoc-openapi Swagger UI
- k6
- Gradle

원래는 EC2 인스턴스를 Auto Scaling으로 구성하고, RDS와 ElastiCache를 바라보는 인프라 구조를 생각했습니다. 다만 과제 구현과 로컬 테스트 편의성을 위해 Docker Compose로 Nginx, Spring Boot 2개 인스턴스, MySQL, Redis를 로컬에서 구성했습니다.

## 실행 방법

전체 실행:

```bash
docker compose up --build
```

중지:

```bash
docker compose down
```

DB 볼륨까지 초기화:

```bash
docker compose down -v
```

Swagger UI:

```text
http://localhost/swagger-ui/index.html
```

로컬 빌드 확인:

```bash
./gradlew test
```

## API 목록 및 예시

### Auth

`POST /auth/login`

email만 입력하면 서버가 수강생인지 강사인지 자동 판별하고 Bearer 토큰을 발급합니다.

```json
{
  "email": "student@test.com"
}
```

### Classmate

`POST /classmates`

수강생 생성.

```json
{
  "name": "홍길동",
  "email": "student@test.com"
}
```

`GET /classmates/{classmateId}/enrollments?cursorId=10&size=20`

수강생 본인의 신청 내역을 cursor 방식으로 조회합니다. `CLASSMATE` 토큰이 필요합니다.

### Creater

`POST /creaters`

강사 생성.

```json
{
  "name": "김강사",
  "email": "teacher@test.com"
}
```

### Classes

`POST /classes`

강의 등록. `CREATER` 토큰이 필요합니다.

```json
{
  "title": "Spring Boot 실전",
  "description": "수강 신청 시스템 만들기",
  "price": 10000,
  "capacity": 10,
  "enrollmentStartDate": "2026-01-01",
  "enrollmentEndDate": "2026-12-31"
}
```

`GET /classes?status=OPEN`

강의 목록 조회. 상태 필터는 선택입니다.

`GET /classes/{classId}`

강의 상세 조회. 현재 신청 인원 포함.

`GET /classes/{classId}/enrollments?cursorId=10&size=20`

강의별 수강생 목록 조회. 해당 강의를 만든 `CREATER` 토큰이 필요합니다.

`PATCH /classes/{classId}/open`

강의 모집 시작.

`PATCH /classes/{classId}/close`

강의 모집 마감.

### Enrollment

`POST /enrollment/classes/{classId}`

수강 신청. `CLASSMATE` 토큰이 필요합니다. 정원이 남아 있으면 신청되고, 정원이 꽉 차면 waitlist에 등록됩니다.

`PATCH /enrollment/{enrollmentId}/confirm`

수강 신청 확정. 외부 결제 시스템은 구현하지 않고 상태 변경으로 대체했습니다.

`PATCH /enrollment/{enrollmentId}/cancel`

수강 취소. 신청 후 7일 이내에만 취소할 수 있습니다. 취소로 자리가 생기면 waitlist 1순위 수강생이 자동으로 `PENDING` 신청 상태로 승격됩니다.

### Waitlist

`POST /waitlist/classes/{classId}`

대기열 등록. `CLASSMATE` 토큰이 필요합니다.

`GET /waitlist/classes/{classId}/me`

내 대기 번호 조회.

`DELETE /waitlist/classes/{classId}/me`

대기열 취소.

## 데이터 모델 설명

- `Creater`: 강사입니다. 여러 강의를 열 수 있습니다.
- `Classmate`: 수강생입니다. 여러 강의에 신청할 수 있습니다.
- `LiveClass`: 강의입니다. 제목, 설명, 가격, 정원, 수강 기간, 상태를 가집니다.
- `Enrollment`: 수강 신청입니다. 수강생과 강의를 연결하며 `PENDING`, `CONFIRMED`, `CANCELLED` 상태를 가집니다.
- `Waitlist`: DB Entity가 아니라 Redis ZSET으로 관리합니다. 강의별 key에 수강생 ID를 member로 저장하고 신청 시간을 score로 사용합니다.

주요 관계:

```text
Creater 1 : N LiveClass
Classmate 1 : N Enrollment
LiveClass 1 : N Enrollment
```

## 요구사항 해석 및 가정

학원에서 강의를 개설하고 수강생이 해당 강의에 신청하는 상황을 기준으로 해석했습니다.

강사는 강의를 등록하고 모집 상태를 관리합니다. 수강생은 모집 중인 강의에 신청할 수 있으며, 정원이 초과되면 바로 거절하기보다 대기열에 들어갈 수 있도록 선택 구현을 추가했습니다. 물론 수동으로도 들어갈 수 있습니다.

결제 확정은 외부 결제 시스템 연동 없이 `PENDING -> CONFIRMED` 상태 변경으로 대체했습니다.

## 설계 결정과 이유

가장 중요한 설계 결정은 Redis 분산 락입니다.

정원 초과를 막기 위해 DB 자체의 락을 사용할 수도 있었습니다. 하지만 여러 사용자가 여러 강의를 동시에 신청하는 상황에서 동시성 제어 책임을 DB가 전부 맡으면 DB 부하가 커지고 성능이 낮아질 수 있다고 판단했습니다. 그래서 동시성 제어 책임을 Redis로 분리하고, 강의별 Redis lock key를 사용하는 분산 락 방식을 선택했습니다.

수강 신청 시에는 `class:{classId}:enroll` 키로 락을 잡습니다. 같은 강의 신청은 직렬화되지만, 다른 강의 신청은 서로 다른 key를 사용하므로 동시에 처리될 수 있습니다.

또한 waitlist도 Redis를 사용하는 김에 Redis Sorted Set(ZSET) 기반 방식을 차용했습니다. ZSET은 score 기준 정렬을 제공하므로 신청 시간을 score로 저장하면 대기 순서를 자연스럽게 관리할 수 있습니다. `ZRANK`로 내 앞에 몇 명이 있는지도 빠르게 조회할 수 있고, 같은 수강생 ID를 member로 사용하기 때문에 중복 대기열 등록도 방지할 수 있습니다.

Redis의 다양한 자료구조를 실제 요구사항에 맞게 쓸 수 있다는 점을 경험해보고 싶었고, 이번에 처음 적용해보는 내용이라 공부하면서 진행했습니다.

## 테스트 실행 방법

### Swagger 기능 테스트

Swagger UI에서 기본 기능을 순서대로 테스트할 수 있습니다.

```text
http://localhost/swagger-ui/index.html
```

권한이 필요한 API는 `/auth/login` 응답의 `accessToken`을 Swagger 우측 상단 `Authorize`에 넣고 호출합니다.

추천 테스트 순서:

1. 강사 생성
2. 수강생 생성
3. 강사 로그인
4. 강의 생성
5. 강의 OPEN
6. 수강생 로그인
7. 수강 신청
8. 수강 신청 확정/취소
9. waitlist 조회
10. 강의별 수강생 목록 조회

### k6 동시성 테스트

동시성 처리는 k6를 사용했습니다. k6 스크립트는 AI가 제공한 테스트 케이스를 그대로 활용했습니다.

실행 전 애플리케이션을 먼저 띄웁니다.

```bash
docker compose up --build
```

다른 터미널에서 k6 실행:

```bash
docker compose --profile test run --rm k6
```

기본 시나리오:

- 강사 1명 생성
- 정원 10명 강의 생성 및 OPEN
- 수강생 50명 생성 및 로그인
- 50명이 동시에 수강 신청

예상 결과:

```text
Enrollment concurrency result
- capacity: 10
- classmates: 50
- enrolled: 10
- waitlisted: 40
- unexpected: 0
```

테스트 값 변경:

```bash
CLASS_CAPACITY=5 CLASSMATE_COUNT=30 docker compose --profile test run --rm k6
```

## 미구현 / 제약사항

- 실제 JWT 서명/검증은 구현하지 않았습니다. 현재 Bearer 토큰은 테스트용 간단 토큰입니다.
- 비밀번호 기반 로그인은 구현하지 않았습니다.
- 결제 시스템은 외부 연동 없이 상태 변경으로 대체했습니다.
- Redis는 휘발성 저장소이므로 장애나 데이터 유실 시 waitlist 복구가 어렵습니다. 운영 환경이라면 Redis persistence 설정, RDB/AOF, 또는 S3 등 외부 백업 전략을 함께 고려해야 합니다.
- 현재 로컬 환경에서는 `app1`만 DDL update를 수행하고 `app2`는 `none`으로 설정했습니다.

## AI 활용 범위

AI를 활용해 다음 작업을 진행했습니다.

- Docker Compose 구조 설계
- Spring Boot 도메인 구조 설계
- Entity, Controller, Service, Repository 기본 구현
- Redis 분산 락 적용 방향 검토
- Redis ZSET 기반 waitlist 구현
- Swagger 문서화
- k6 동시성 테스트 스크립트 작성
- 에러 코드 및 전역 예외 처리 구조 정리

구현 과정에서 AI가 제안한 코드를 그대로 사용한 부분도 있고, 요구사항에 맞게 수정하며 반영한 부분도 있습니다. 특히 Redis 분산 락과 waitlist, k6 테스트는 처음 적용해보는 내용이라 AI의 설명과 예시를 참고하면서 학습 및 구현했습니다.
