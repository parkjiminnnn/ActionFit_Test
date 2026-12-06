# ActionFit Test — 할 일 관리 앱

Kotlin Multiplatform + Compose Multiplatform으로 만든 할 일(Task) 관리 앱입니다.
서버 없이 앱 내장 Mock API로 동작하며, 설정 변경만으로 실서버로 전환할 수 있는 구조를 목표로 합니다.

> 문서는 작업 진행에 따라 계속 채워집니다. 현재는 도메인 계층 설계까지 작성되어 있습니다.

---

## 아키텍처

### 계층 구조

클린 아키텍처를 따르며, 의존성은 항상 바깥에서 안쪽(domain)으로만 향합니다.

```mermaid
flowchart LR
    P["presentation<br/>(화면, ViewModel)"] --> D["domain<br/>(모델, 규칙, Repository 인터페이스)"]
    DA["data<br/>(API 클라이언트, Mock 서버, Repository 구현)"] --> D
    DI["di<br/>(조립)"] --> P
    DI --> DA
```

| 계층 | 역할 | 의존 가능 대상 |
|---|---|---|
| `domain` | 비즈니스 모델, 입력 규칙, Repository 인터페이스 | Kotlin 표준 라이브러리, `kotlinx-datetime` |
| `data` | HTTP 통신, DTO ↔ 도메인 변환, 앱 내장 Mock 서버 | `domain` |
| `presentation` | Compose 화면, ViewModel, 화면 상태(UiState) | `domain` |
| `di` | 각 계층의 구현체를 연결 | 전체 |

모든 계층은 `shared` 모듈의 `commonMain` 안에서 **패키지**로 분리합니다.

```
shared/src/commonMain/kotlin/io/github/parkjiminnnn/actionfit_test/
  domain/
    model/        엔티티, 열거형, 조회 조건
    validation/   입력 규칙
    error/        도메인 에러
    repository/   Repository 인터페이스
    usecase/      로직이 있는 동작
  data/
  presentation/
  di/
```

---

## 도메인 계층

도메인은 HTTP, JSON, 화면을 알지 못합니다. API 응답 형식이나 에러 코드는 `data` 계층이 도메인 타입으로 변환해서 전달합니다.

### 1. 모델

#### `User` / `UserRole`

| 필드 | 타입 | 설명 |
|---|---|---|
| `id` | `String` | 유저 ID |
| `email` | `String` | 이메일 |
| `name` | `String` | 이름 |
| `role` | `UserRole` | `USER` / `ADMIN` |

#### `AuthSession`

| 필드 | 타입 | 설명 |
|---|---|---|
| `accessToken` | `String` | 이후 요청의 `Authorization` 헤더에 사용 |
| `expiresAt` | `Instant` | 만료 시각. API의 `expiresIn`(초)을 로그인 시점 기준으로 변환 |
| `user` | `User` | 로그인한 유저 |

#### `Task`

| 필드 | 타입 | 설명 |
|---|---|---|
| `id` | `String` | 할 일 ID |
| `userId` | `String` | 소유 유저 ID |
| `title` | `String` | 제목 (1~50자) |
| `description` | `String` | 상세 내용 (최대 500자). 없으면 빈 문자열 |
| `status` | `TaskStatus` | `TODO` / `DOING` / `DONE` |
| `priority` | `TaskPriority` | `LOW` / `MEDIUM` / `HIGH` |
| `dueDate` | `LocalDate?` | 마감일 (날짜만, 선택) |
| `createdAt` | `Instant` | 생성 시각 |
| `updatedAt` | `Instant` | 수정 시각 |

- `TaskStatus.next()`: `TODO → DOING → DONE → TODO` 순서로 순환합니다. 목록에서 빠른 상태 변경에 사용합니다.
- `TaskPriority.weight`: `LOW(0) < MEDIUM(1) < HIGH(2)`. 우선순위 정렬 기준입니다.

### 2. 조회 조건과 페이지

#### `TaskQuery`

| 필드 | 타입 | 기본값 | 설명 |
|---|---|---|---|
| `status` | `TaskStatus?` | `null` | `null`이면 전체 |
| `sort` | `TaskSort` | `CREATED_AT` | `DUE_DATE` / `PRIORITY` / `CREATED_AT` |
| `order` | `SortOrder` | `DESC` | `ASC` / `DESC` |
| `page` | `Int` | `1` | 1부터 시작 |
| `limit` | `Int` | `20` | 최대 50 |

#### `Page<T>`

| 필드 | 타입 | 설명 |
|---|---|---|
| `items` | `List<T>` | 현재 페이지 항목 |
| `page` | `Int` | 현재 페이지 번호 |
| `total` | `Int` | 전체 항목 수 |
| `hasNext` | `Boolean` | 다음 페이지 존재 여부 (무한 스크롤 판단) |

### 3. 입력과 검증

#### `TaskDraft`

생성 화면과 수정 화면이 함께 사용하는 입력 모델입니다. `title`, `description`, `status`, `priority`, `dueDate`를 가집니다.

#### `TaskValidator`

| 필드 | 규칙 | 에러 |
|---|---|---|
| `title` | 앞뒤 공백 제거 후 1자 이상 | `FieldError.Required` |
| `title` | 50자 이하 | `FieldError.TooLong(50)` |
| `description` | 500자 이하 | `FieldError.TooLong(500)` |

- 결과는 `Map<TaskField, FieldError>`이며, 비어 있으면 통과입니다.
- 같은 검증기를 **생성·수정 화면**(즉시 에러 표시)과 **앱 내장 Mock 서버**(`400 VALIDATION_ERROR` 응답)가 함께 사용합니다. 규칙이 한 곳에만 있으므로 화면과 서버의 판단이 어긋나지 않습니다.

### 4. 에러

모든 실패는 `DomainError`(sealed 예외)로 표현합니다.

| `DomainError` | 의미 | 대응하는 API 에러 | 화면 처리 |
|---|---|---|---|
| `InvalidCredentials` | 로그인 정보 불일치 | `401 INVALID_CREDENTIALS` | 로그인 화면에 에러 메시지 |
| `Unauthorized` | 토큰 없음 / 만료 | `401 UNAUTHORIZED` | 로그인 화면으로 이동 |
| `Forbidden` | 권한 없음 | `403 FORBIDDEN` | 에러 메시지 |
| `NotFound` | 리소스 없음 | `404 NOT_FOUND` | "삭제되었거나 없는 할 일" 안내 후 목록으로 |
| `Validation(fields)` | 입력값 검증 실패 | `400 VALIDATION_ERROR` | 필드별 에러 메시지 |
| `Network` | 연결 실패, 시간 초과 | (응답 없음) | 재시도 UI |
| `Server(code)` | 서버 오류, 알 수 없는 에러 | `500 INTERNAL_ERROR` 등 | 에러 메시지 + 재시도 |

### 5. Repository 인터페이스

구현은 `data` 계층이 담당합니다. 도메인은 데이터가 실서버에서 오는지 Mock에서 오는지 알지 못합니다.

```kotlin
interface AuthRepository {
    suspend fun login(email: String, password: String): AuthSession
    suspend fun logout()
    suspend fun currentUser(): User
}

interface TaskRepository {
    suspend fun getTasks(query: TaskQuery): Page<Task>
    suspend fun getTask(id: String): Task
    suspend fun createTask(draft: TaskDraft): Task
    suspend fun updateTask(id: String, draft: TaskDraft): Task
    suspend fun changeStatus(id: String, status: TaskStatus): Task
    suspend fun deleteTask(id: String)
}
```

### 6. UseCase

로직이 있는 동작에만 UseCase를 둡니다.

| UseCase | 하는 일 |
|---|---|
| `SaveTaskUseCase` | 입력값 정리(앞뒤 공백 제거) → `TaskValidator` 검증 → 실패 시 `DomainError.Validation`, 성공 시 생성 또는 수정 |
| `ToggleTaskStatusUseCase` | 현재 상태의 `next()`를 계산해 `changeStatus` 호출 |

단순 조회·삭제·로그인은 ViewModel이 Repository를 직접 호출합니다.

---

## 설계 판단과 이유

| 판단 | 이유 |
|---|---|
| 단일 모듈 + 패키지로 계층 분리 | 과제 기간(3일) 안에서 KMP 모듈별 Gradle 설정 비용을 줄이기 위함. 계층 경계를 지켜 두면 나중에 멀티모듈로 나누는 작업은 파일 이동 수준으로 끝남 |
| 실패를 예외(`DomainError`)로 전달 | 호출부 코드가 가장 단순함. 결과 타입(`Result`/`Outcome`)은 모든 호출부에서 분기가 필요함. `runCatching`은 코루틴 취소(`CancellationException`)까지 잡아버리므로 사용하지 않음 |
| UseCase는 로직이 있는 곳에만 | Repository 호출만 전달하는 클래스를 CRUD마다 만들면 보일러플레이트만 늘어남. 검증·상태 순환처럼 규칙이 있는 동작만 UseCase로 분리 |
| 수정은 전체 필드 전송, 상태 변경은 `status`만 전송 | PATCH에서 `dueDate: null`이 "변경 안 함"인지 "마감일 삭제"인지 구분할 수 없는 문제를 피하기 위함. 수정 화면은 모든 필드를 편집하므로 전체 전송이 자연스러움 |
| `description`은 null 대신 빈 문자열 | 없음을 나타내는 방법을 하나로 통일해 화면과 검증 코드의 분기를 줄임 |
| 검증 규칙을 도메인에 둠 | 화면과 Mock 서버가 같은 규칙을 공유하도록 하기 위함 |
| ID는 `String` 그대로 사용 | `value class`로 감싸면 타입 안전성은 높아지지만, 과제 규모에서는 코드 증가 대비 이점이 작다고 판단 |

---

## 빌드 및 실행

- Android 앱 (Debug): `./gradlew :androidApp:assembleDebug`
- 테스트: `./gradlew :shared:testAndroidHostTest`
