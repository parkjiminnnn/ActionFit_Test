# ActionFit Test — 할 일 관리 앱

Kotlin Multiplatform + Compose Multiplatform으로 만든 할 일(Task) 관리 앱입니다.
서버 없이 앱 내장 Mock API로 동작하며, 설정 변경만으로 실서버로 전환할 수 있는 구조를 목표로 합니다.

## 목차

1. [사용한 프레임워크 / 주요 라이브러리와 선택 이유](#1-사용한-프레임워크--주요-라이브러리와-선택-이유)
2. [프로젝트 구조 및 아키텍처](#2-프로젝트-구조-및-아키텍처)
3. [API 명세](#3-api-명세)
4. [빌드 및 실행 방법](#4-빌드-및-실행-방법)
5. [구현한 항목 체크리스트](#5-구현한-항목-체크리스트)
6. [과제 중 스스로 내린 판단과 그 이유](#6-과제-중-스스로-내린-판단과-그-이유)
7. [AI 도구 사용 내역](#7-ai-도구-사용-내역)
8. [아쉬운 점 / 개선할 부분](#8-아쉬운-점--개선할-부분)

---

## 1. 사용한 프레임워크 / 주요 라이브러리와 선택 이유

| 구분       | 라이브러리 (버전)                                                            | 선택 이유                                                                                                                                                                                                  |
|----------|-----------------------------------------------------------------------|--------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| 프레임워크    | Kotlin Multiplatform 2.4.21 + Compose Multiplatform 1.13.0            | 화면·상태관리·데이터 계층을 `commonMain` 한 곳에 작성해 Android 외 플랫폼(iOS)으로 확장할 수 있습니다. Kotlin 하나로 공통 로직부터 Android 네이티브 기능(Kotlin 코드)까지 다룰 수 있습니다.                                                                      |
| UI       | Material3 (Compose Multiplatform)                                     | 입력칸, 칩, 다이얼로그, 날짜 선택 등 과제 화면에 필요한 컴포넌트를 기본 제공합니다.                                                                                                                                                      |
| 화면 이동    | Navigation Compose 2.10.0 (JetBrains KMP)                             | `@Serializable` 경로로 화면과 인자를 타입 안전하게 전달하고, 뒤로 가기·화면 회전 시 상태 보존·화면별 ViewModel 범위를 기본 지원합니다.                                                                                                              |
| 상태 관리    | Lifecycle ViewModel 2.11.0 (JetBrains KMP), kotlinx-coroutines `Flow` | 화면 상태를 `commonMain`의 ViewModel에 두어 화면 회전에도 유지합니다. 상태는 `StateFlow`로 내보내고 화면은 `collectAsStateWithLifecycle`로 받아, 앱이 백그라운드에 있을 때는 받지 않습니다.                                                                |
| 뒤로 가기 처리 | NavigationEvent Compose 1.1.0 (JetBrains KMP)                         | 저장·삭제 요청 중에 시스템 뒤로 가기를 막는 데 사용합니다. `commonMain`에서 쓸 수 있는 뒤로 가기 API이며, Navigation Compose도 내부에서 이 라이브러리를 사용합니다.                                                                                         |
| 로컬 저장    | Room 2.8.5 (KMP), KSP 2.3.15                                          | 앱을 다시 실행해도 남아야 하는 데이터(로그인 세션, Mock 서버의 사용자·할 일·토큰)를 SQLite에 저장합니다. DB 정의를 `commonMain`에 둘 수 있고, Android Studio의 Database Inspector로 저장된 값을 바로 확인할 수 있습니다. KSP는 Room이 DB·DAO 구현 코드를 컴파일할 때 만드는 데 사용합니다. |
| 네트워크     | Ktor Client 3.6.2 (core, content-negotiation, OkHttp 엔진, Mock 엔진)     | `commonMain`에서 쓸 수 있는 HTTP 클라이언트입니다(Retrofit은 JVM 전용이라 공통 코드에서 쓸 수 없음). 요청을 만드는 코드는 공통으로 두고, 실제 송수신만 엔진에 맡깁니다. Android는 OkHttp 엔진으로 실서버와 통신하고, Mock 모드와 테스트는 Mock 엔진을 넣어 앱 내장 Mock 서버로 보냅니다.           |
| 직렬화      | kotlinx-serialization 1.13.0                                          | 화면 경로 직렬화와 API 요청·응답(JSON) 변환에 같은 라이브러리를 사용합니다. Ktor의 content-negotiation과 연결해 요청 본문을 JSON으로 보냅니다.                                                                                                     |
| 날짜       | kotlinx-datetime 0.8.0                                                | 마감일(`LocalDate`)과 날짜 표시 형식을 플랫폼 구분 없이 다룹니다. 시각은 Kotlin 표준 라이브러리 `kotlin.time.Instant`를 사용합니다.                                                                                                          |
| 테스트      | kotlin-test, kotlinx-coroutines-test 1.11.0                           | 공통 코드(`commonTest`)에서 도메인 규칙, UseCase, 데이터 계층을 테스트합니다. 데이터 계층은 실제 `ApiClient`로 Mock 서버에 요청을 보내 HTTP 요청·응답·에러 변환까지 확인합니다.                                                                               |

---

## 2. 프로젝트 구조 및 아키텍처

### 계층 구조

클린 아키텍처를 따르며, 의존성은 항상 바깥에서 안쪽(domain)으로만 향합니다.

```mermaid
flowchart LR
    P["presentation<br/>(화면, ViewModel)"] --> D["domain<br/>(모델, 규칙, Repository 인터페이스)"]
    DA["data<br/>(API 클라이언트, Mock 서버, Repository 구현)"] --> D
    DI["di<br/>(조립)"] --> P
    DI --> DA
```

| 계층             | 역할                                    | 의존 가능 대상                                                          |
|----------------|---------------------------------------|-------------------------------------------------------------------|
| `domain`       | 비즈니스 모델, 입력 규칙, Repository 인터페이스      | Kotlin 표준 라이브러리, `kotlinx-datetime`, `kotlinx-coroutines`(`Flow`) |
| `data`         | HTTP 통신, DTO ↔ 도메인 변환, 앱 내장 Mock 서버   | `domain`                                                          |
| `presentation` | Compose 화면, ViewModel, 화면 상태(UiState) | `domain`                                                          |
| `di`           | 각 계층의 구현체를 연결                         | 전체                                                                |

모든 계층은 `shared` 모듈의 `commonMain` 안에서 **패키지**로 분리합니다. Android에서만 동작하는 코드(Keystore 암호화, DB 생성)만
`shared`의 `androidMain`에 둡니다. `androidApp` 모듈은 Android 진입점만 가집니다.

- `ActionFitApplication`: 의존성 컨테이너(`AppContainer`)를 앱 프로세스당 하나만 만듭니다. 빌드 설정(`BuildConfig.USE_MOCK`)에
  따라 Mock 서버와 실서버 중 하나를 고릅니다. 로그인 세션은 Keystore로 암호화해 앱 DB에 저장하는 저장소(`encryptedSessionStorage`)를
  넣습니다. Mock 모드에서는 Mock 서버 데이터를 Mock 서버 DB에 저장하는 저장소(`roomMockStore`)도 넣습니다.
- `MainActivity`: 화면(`App()`)을 띄웁니다.

```
shared/src/commonMain/
  kotlin/io/github/parkjiminnnn/actionfit_test/
    App.kt          앱 진입 Composable (테마 + 화면 이동)
    domain/
      model/        엔티티, 열거형, 조회 조건
      validation/   입력 규칙
      error/        도메인 에러
      repository/   Repository 인터페이스
      usecase/      로직이 있는 동작
    data/
      remote/       HTTP 클라이언트(ApiClient)
        dto/request/    보내는 본문 (~Request)
        dto/response/   받는 본문 (~Response)
        mapper/     DTO ↔ 도메인 변환, 실패 응답 → DomainError
      session/      로그인 세션 보관(메모리, 암호화 저장)
      local/        앱 로컬 DB(Room)
      repository/   Repository 구현
      mock/         앱 내장 Mock 서버
        local/      Mock 서버 DB(Room)
    presentation/
      theme/        색상, 테마
      navigation/   화면 경로, 화면 이동, 첫 화면 결정
      component/    공통 UI 컴포넌트
      login/        로그인 화면, ViewModel, 화면 상태, 화면 전용 컴포넌트
      tasklist/     할 일 목록 화면, ViewModel, 화면 상태, 화면 전용 컴포넌트
      taskdetail/   할 일 상세 화면, ViewModel, 화면 상태, 화면 전용 컴포넌트
      taskform/     할 일 생성·수정 화면, ViewModel, 화면 상태, 화면 전용 컴포넌트
      format/       날짜 표시 형식, 달력 날짜 변환
      error/        에러 → 화면 문구 변환
    di/             의존성 컨테이너(AppContainer)
  composeResources/
    values/strings.xml   화면 문구
    drawable/            아이콘

shared/src/androidMain/   Android 전용 구현
  data/session/KeystoreSessionCipher.kt   Keystore AES-GCM 암호화
  di/EncryptedSessionStorageFactory.kt    앱 DB와 암호화 세션 저장소 생성
  di/MockStoreFactory.kt                  Mock 서버 DB와 저장소 생성(Mock 모드만)

shared/schemas/            Room DB 구조(버전별 JSON)
```

### 도메인 계층

도메인은 HTTP, JSON, 화면을 알지 못합니다. API 응답 형식이나 에러 코드는 `data` 계층이 도메인 타입으로 변환해서 전달합니다.

#### 모델

**`User` / `UserRole`**

| 필드      | 타입         | 설명               |
|---------|------------|------------------|
| `id`    | `String`   | 유저 ID            |
| `email` | `String`   | 이메일              |
| `name`  | `String`   | 이름               |
| `role`  | `UserRole` | `USER` / `ADMIN` |

**`AuthSession`**

| 필드            | 타입        | 설명                                         |
|---------------|-----------|--------------------------------------------|
| `accessToken` | `String`  | 이후 요청의 `Authorization` 헤더에 사용              |
| `expiresAt`   | `Instant` | 만료 시각. API의 `expiresIn`(초)을 로그인 시점 기준으로 변환 |
| `user`        | `User`    | 로그인한 유저                                    |

**`Task`**

| 필드            | 타입             | 설명                         |
|---------------|----------------|----------------------------|
| `id`          | `String`       | 할 일 ID                     |
| `userId`      | `String`       | 소유 유저 ID                   |
| `title`       | `String`       | 제목 (1~50자)                 |
| `description` | `String`       | 상세 내용 (최대 500자). 없으면 빈 문자열 |
| `status`      | `TaskStatus`   | `TODO` / `DOING` / `DONE`  |
| `priority`    | `TaskPriority` | `LOW` / `MEDIUM` / `HIGH`  |
| `dueDate`     | `LocalDate?`   | 마감일 (날짜만, 선택)              |
| `createdAt`   | `Instant`      | 생성 시각                      |
| `updatedAt`   | `Instant`      | 수정 시각                      |

- `TaskStatus.next()`: `TODO → DOING → DONE → TODO` 순서로 순환합니다. 목록에서 빠른 상태 변경에 사용합니다.
- `TaskPriority.weight`: `LOW(0) < MEDIUM(1) < HIGH(2)`. 우선순위 정렬 기준입니다.

**`TaskChange`**: 할 일이 바뀐 내용입니다. 한 화면에서 바꾼 결과를 다른 화면(목록, 상세)이 다시 요청하지 않고 반영할 때 씁니다.

| 값               | 언제                      |
|-----------------|-------------------------|
| `Created(task)` | 생성 성공                   |
| `Updated(task)` | 수정 또는 상태 변경 성공. 바뀐 뒤의 값 |
| `Deleted(id)`   | 삭제 성공                   |

#### 조회 조건과 페이지

**`TaskQuery`**

| 필드       | 타입            | 기본값          | 설명                                     |
|----------|---------------|--------------|----------------------------------------|
| `status` | `TaskStatus?` | `null`       | `null`이면 전체                            |
| `sort`   | `TaskSort`    | `CREATED_AT` | `DUE_DATE` / `PRIORITY` / `CREATED_AT` |
| `order`  | `SortOrder`   | `DESC`       | `ASC` / `DESC`                         |
| `page`   | `Int`         | `1`          | 1부터 시작                                 |
| `limit`  | `Int`         | `20`         | 최대 50                                  |

잘못된 `page`·`limit`은 생성 시점에 거부합니다. `nextPage()`는 조건을 유지한 채 페이지만 올립니다(무한 스크롤).

**`Page<T>`**

| 필드        | 타입        | 설명                       |
|-----------|-----------|--------------------------|
| `items`   | `List<T>` | 현재 페이지 항목                |
| `page`    | `Int`     | 현재 페이지 번호                |
| `total`   | `Int`     | 전체 항목 수                  |
| `hasNext` | `Boolean` | 다음 페이지 존재 여부 (무한 스크롤 판단) |

#### 입력과 검증

**`TaskForm`**: 생성 화면과 수정 화면이 함께 사용하는 입력 모델입니다. `title`, `description`, `status`, `priority`,
`dueDate`를 가집니다.

**`TaskValidator`**

| 필드            | 규칙               | 에러                        |
|---------------|------------------|---------------------------|
| `title`       | 앞뒤 공백 제거 후 1자 이상 | `FieldError.Required`     |
| `title`       | 50자 이하           | `FieldError.TooLong(50)`  |
| `description` | 500자 이하          | `FieldError.TooLong(500)` |

- 결과는 `Map<TaskField, FieldError>`이며, 비어 있으면 통과입니다.
- 같은 `Validator`를 **저장 시 `SaveTaskUseCase`**(실패하면 요청을 보내지 않음)와 **앱 내장 Mock 서버**(
  `400 VALIDATION_ERROR` 응답)가
  함께 사용합니다. 규칙이 한 곳에만
  있으므로 화면과 서버의 판단이 어긋나지 않습니다.
- 글자 수 제한은 입력 칸에서도 막습니다(최대 길이를 넘는 입력은 무시). 그래도 빈 제목·공백만 있는 제목은 입력 칸이 막을 수 없으므로, 최종 판단은 `Validator`가
  합니다.

#### 에러

모든 실패는 `DomainError`(sealed 예외)로 표현합니다.

| `DomainError`        | 의미               | 대응하는 API 에러               | 화면 처리                                                     |
|----------------------|------------------|---------------------------|-----------------------------------------------------------|
| `InvalidCredentials` | 로그인 정보 불일치       | `401 INVALID_CREDENTIALS` | 로그인 화면에 에러 메시지                                            |
| `Unauthorized`       | 토큰 없음 / 만료       | `401 UNAUTHORIZED`        | 보관한 토큰을 지우고 로그인 화면으로 이동                                   |
| `Forbidden`          | 권한 없음            | `403 FORBIDDEN`           | 에러 메시지                                                    |
| `NotFound`           | 리소스 없음           | `404 NOT_FOUND`           | "삭제되었거나 없는 할 일" 안내(재시도 없음). 삭제 요청이면 이미 지워진 것으로 보고 이전 화면으로 |
| `Validation(fields)` | 입력값 검증 실패        | `400 VALIDATION_ERROR`    | 필드별 에러 메시지. 필드 정보가 없으면 스낵바로 "입력값을 확인해 주세요."               |
| `Network`            | 연결 실패, 시간 초과     | (응답 없음)                   | 재시도 UI                                                    |
| `Server(code)`       | 서버 오류, 알 수 없는 에러 | `500 INTERNAL_ERROR` 등    | 에러 메시지 + 재시도                                              |

#### Repository 인터페이스

구현은 `data` 계층이 담당합니다. 도메인은 데이터가 실서버에서 오는지 Mock에서 오는지 알지 못합니다.

```kotlin
interface AuthRepository {
    suspend fun login(email: String, password: String): AuthSession
    suspend fun restoreSession(): Boolean   // 앱 시작 때 저장된 세션 복원. 없거나 만료면 지우고 false
    suspend fun logout()
    suspend fun currentUser(): User
    val isLoggedIn: Flow<Boolean>      // 로그인·로그아웃·토큰 만료 시 바뀜
}

interface TaskRepository {
    suspend fun getTasks(query: TaskQuery): Page<Task>
    suspend fun getTask(id: String): Task
    suspend fun createTask(form: TaskForm): Task
    suspend fun updateTask(id: String, form: TaskForm): Task
    suspend fun changeStatus(id: String, status: TaskStatus): Task
    suspend fun deleteTask(id: String)
    val changes: Flow<TaskChange>      // 생성·수정·상태 변경·삭제 성공 시 알림
}
```

#### UseCase

로직이 있는 동작에만 UseCase를 둡니다.

| UseCase                   | 하는 일                                                                                 |
|---------------------------|--------------------------------------------------------------------------------------|
| `SaveTaskUseCase`         | 입력값 정리(앞뒤 공백 제거) → `TaskValidator` 검증 → 실패 시 `DomainError.Validation`, 성공 시 생성 또는 수정 |
| `ToggleTaskStatusUseCase` | 현재 상태의 `next()`를 계산해 `changeStatus` 호출                                               |

단순 조회·삭제·로그인은 ViewModel이 Repository를 직접 호출합니다.

### Presentation 계층

#### 화면 이동

화면 경로는 `@Serializable` 타입으로 정의하고, 모든 이동은 `AppNavHost` 한 곳에서 정합니다. 각 화면은 이동 방법을 모르고 콜백만 받습니다.

| 경로                | 화면          | 인자                   |
|-------------------|-------------|----------------------|
| `LoginRoute`      | 로그인 (시작 화면) | 없음                   |
| `TaskListRoute`   | 할 일 목록      | 없음                   |
| `TaskDetailRoute` | 할 일 상세      | `taskId`             |
| `TaskFormRoute`   | 할 일 생성·수정   | `taskId` (null이면 생성) |

| 상황           | 화면 기록(back stack) 처리                                         |
|--------------|--------------------------------------------------------------|
| 앱 시작         | 저장된 세션이 유효하면 목록, 없거나 만료면 로그인 화면에서 시작. 확인하는 동안은 빈 화면          |
| 로그인 성공       | 로그인 화면을 기록에서 제거 → 목록에서 뒤로 가기 시 앱 종료                          |
| 로그아웃 / 토큰 만료 | 쌓인 화면을 모두 제거하고 로그인 화면만 남김                                    |
| 저장 / 삭제 성공   | 이전 화면으로 돌아감. 결과는 넘기지 않고, 목록·상세가 `TaskRepository.changes`로 반영 |

로그인·로그아웃·토큰 만료에 따른 이동은 `AuthRepository.isLoggedIn`을 보고 `AppNavHost`에서만 정합니다.

```mermaid
flowchart LR
    L["로그인 성공"] --> S["SessionStorage<br/>(세션 저장)"]
    O["로그아웃"] --> C["SessionStorage<br/>(세션 삭제)"]
    U["아무 요청에서 401 UNAUTHORIZED"] --> C
    S --> F["isLoggedIn"]
    C --> F
    F --> N["AppNavHost<br/>(목록 또는 로그인 화면으로 이동)"]
```

- ViewModel은 로그인 후 어디로 갈지, 토큰이 만료되면 어떻게 할지 알 필요가 없습니다.
- 토큰 만료는 어느 화면의 어느 요청에서든 생길 수 있는데, `ApiClient`가 세션을 지우는 것만으로 모든 화면에서 같은 방식으로 로그인 화면으로 돌아갑니다.

#### ViewModel

화면마다 ViewModel 하나를 둡니다. `AppNavHost`가 화면 경로별로 `viewModel { ... }`로 만들고 `AppContainer`의 Repository를
넘깁니다. 화면 기록에서 빠지면 함께 정리되고, 화면 회전에는 유지됩니다.

| ViewModel             | 하는 일                                                           |
|-----------------------|----------------------------------------------------------------|
| `StartViewModel`      | 앱을 켤 때 저장된 세션을 한 번 불러와 첫 화면(목록 또는 로그인)을 정함. 화면 회전에도 다시 읽지 않음   |
| `LoginViewModel`      | 입력값 보관, 로그인 요청. 성공하면 화면을 떠날 때까지 로딩 상태를 유지해 버튼을 다시 누르지 못하게 함    |
| `TaskListViewModel`   | 조회 조건 변경 시 첫 페이지부터 다시 받기, 다음 페이지, 빠른 상태 변경, 로그아웃, 다른 화면의 변경 반영 |
| `TaskDetailViewModel` | 할 일 불러오기, 삭제, 수정 화면에서 저장한 내용 반영                                |
| `TaskFormViewModel`   | 수정이면 기존 할 일 불러오기, 입력값 보관, 검증 에러 표시 시점 관리, 저장                   |

- 상태는 `StateFlow` 하나로 내보내고, 화면은 `collectAsStateWithLifecycle`로 받습니다.
- 저장·삭제 완료처럼 한 번만 처리해야 하는 알림은 `Channel`로 보냅니다. 화면 회전 중에 보내도 잃지 않고, 회전 뒤 한 번만 받습니다.
- 조회 조건이 바뀌면 진행 중인 목록 요청을 취소해, 늦게 온 이전 결과가 새 결과를 덮어쓰지 않게 합니다.
- 첫 페이지를 조용히 다시 받는 동안에는 목록 맨 아래를 로딩으로 두어 다음 페이지 요청이 겹치지 않게 합니다. 다시 받기가 실패하면 맨 아래를 원래대로 돌리고, 받던 다음
  페이지가 취소됐다면 다시 요청할 수 있게 합니다.

**다른 화면의 변경 반영 (`TaskRepository.changes`)**

| 변경                                                                       | 목록 화면             | 상세 화면       |
|--------------------------------------------------------------------------|-------------------|-------------|
| `Updated`, 목록에 있고 상태 필터에 여전히 맞고 정렬 기준인 값(마감일순이면 마감일, 우선순위순이면 우선순위)이 그대로임 | 같은 자리에서 바꿈        | 같은 할 일이면 바꿈 |
| `Updated`, 그 밖의 경우(상태 필터에서 빠짐, 정렬 위치가 바뀜, 목록에 없던 할 일)                    | 첫 페이지부터 조용히 다시 받음 | 같은 할 일이면 바꿈 |
| `Created`, `Deleted`                                                     | 첫 페이지부터 조용히 다시 받음 | (해당 없음)     |

"조용히"는 받는 동안 지금 목록을 그대로 보여주고, 실패하면 목록은 두고 스낵바로만 알린다는 뜻입니다.
목록이 비어 있을 때는 상태 필터에 맞는 할 일이 추가되거나, 수정되어 필터에 맞게 될 때만 다시 받습니다.

**검증 에러 표시 시점**: 저장을 한 번 누르기 전에는 검증 에러를 보여주지 않습니다. 저장을 누른 뒤부터는 입력이 바뀔 때마다 `TaskValidator`로 다시 검사해,
고친 칸의 에러가 바로 사라지게 합니다.

**저장·삭제 중 뒤로 가기 차단**: 저장·삭제 요청 중에는 상단 바의 뒤로 가기 버튼과 시스템 뒤로 가기를 모두 막습니다.

#### 로그인 화면

`LoginScreen`은 화면 상태(`LoginUiState`)와 콜백(`onEmailChange`, `onPasswordChange`, `onLoginClick`)만 받습니다.

| `LoginUiState` 필드 | 설명                                                |
|-------------------|---------------------------------------------------|
| `email`           | 입력한 이메일                                           |
| `password`        | 입력한 비밀번호                                          |
| `isLoading`       | 로그인 요청 중. 입력 칸을 막고 버튼에 진행 표시                      |
| `error`           | 실패 문구(`StringResource`). `toMessageResource()` 결과 |
| `canSubmit`       | 버튼 활성 여부. 이메일·비밀번호가 있고 요청 중이 아닐 때 (다른 필드로 계산)     |

| 컴포넌트            | 동작                             |
|-----------------|--------------------------------|
| `EmailField`    | 이메일 키보드, 키보드 "다음" 키로 비밀번호 칸 이동 |
| `PasswordField` | 입력값 가림, 키보드 "완료" 키로 로그인        |
| `LoginButton`   | 요청 중에는 글자 대신 진행 표시             |

실패 문구는 나타나는 즉시 스크린 리더가 읽도록 했습니다(`liveRegion`).

#### 할 일 목록 화면

`TaskListScreen`은 화면 상태(`TaskListUiState`)와 콜백만 받습니다. 상태는 조회 조건(`filter`), 본문(`content`), 스낵바 문구(
`message`)로 나눕니다.

| 타입                | 값                                                                  | 설명                                                         |
|-------------------|--------------------------------------------------------------------|------------------------------------------------------------|
| `TaskFilter`      | `status`, `sort`, `order`                                          | 사용자가 고른 조회 조건. `status`가 null이면 전체. 본문이 로딩·에러여도 유지         |
| `TaskListContent` | `Loading` / `Error(message)` / `Empty` / `Loaded(tasks, loadMore)` | 화면 본문. 넷 중 하나만 그림                                          |
| `LoadMoreState`   | `HasMore` / `Loading` / `Error(message)` / `End`                   | 목록 맨 아래(다음 페이지) 상태. `Loaded` 안에만 존재                        |
| `message`         | `StringResource?`                                                  | 빠른 상태 변경·조용한 다시 받기 실패 문구. 스낵바로 보여준 뒤 `onMessageShown`으로 지움 |

| 컴포넌트              | 동작                                                |
|-------------------|---------------------------------------------------|
| `TaskListTopBar`  | 제목, 더보기(⋮) 메뉴의 로그아웃                               |
| `StatusFilterRow` | 전체 / 할 일 / 진행 중 / 완료 중 하나 선택                      |
| `SortMenu`        | 정렬 기준(마감일·우선순위·생성일)과 순서(오름·내림차순) 선택               |
| `TaskItem`        | 제목, 상태 칩, 우선순위, 마감일. 카드를 누르면 상세, 칩을 누르면 다음 상태로 변경 |
| `TaskList`        | 목록과 무한 스크롤. 끝에서 5개 남으면 다음 페이지 요청                  |
| `LoadMoreFooter`  | 목록 맨 아래의 추가 로딩 표시, 실패 시 재시도 버튼                    |
| `AddTaskButton`   | 할 일 추가 버튼                                         |

무한 스크롤은 `LoadMoreState.HasMore`일 때만 다음 페이지를 요청합니다. 요청 중에는 같은 페이지를 다시 요청하지 않고, 실패하면 자동으로 재요청하지 않고 맨
아래 재시도 버튼으로만 다시 요청합니다.

#### 할 일 상세 화면

`TaskDetailScreen`은 화면 상태(`TaskDetailUiState`)와 콜백만 받습니다. 상태는 넷 중 하나입니다.

| `TaskDetailUiState`                     | 화면                                                                                                               |
|-----------------------------------------|------------------------------------------------------------------------------------------------------------------|
| `Loading`                               | 로딩 표시                                                                                                            |
| `Error(message)`                        | 에러 문구와 재시도 버튼                                                                                                    |
| `NotFound`                              | "삭제되었거나 존재하지 않는 할 일" 안내. 재시도 버튼 없음                                                                               |
| `Loaded(task, isDeleting, deleteError)` | 할 일 상세. `isDeleting`이면 상단에 진행 표시, 수정·삭제·뒤로 가기 비활성. 삭제 실패 문구(`deleteError`)는 스낵바로 보여준 뒤 `onDeleteErrorShown`으로 지움 |

| 컴포넌트                  | 동작                                                |
|-----------------------|---------------------------------------------------|
| `TaskDetailTopBar`    | 뒤로 가기, 수정·삭제 버튼. 수정·삭제는 할 일을 불러온 뒤에만 보여줌          |
| `TaskDetailInfo`      | 제목, 상태, 우선순위, 마감일, 내용, 생성·수정 시각. 값이 없으면 "없음"으로 표시 |
| `DeleteConfirmDialog` | 삭제 확인. "삭제"를 눌러야 삭제 요청. 삭제 버튼은 에러 색으로 구분          |

상세 화면의 상태 칩은 표시만 하고 누를 수 없습니다. 상태 변경은 목록의 칩이나 수정 화면에서 합니다.

#### 할 일 생성·수정 화면

`TaskFormScreen` 하나를 생성과 수정에 함께 씁니다. 화면 상태(`TaskFormUiState`)와 콜백만 받습니다.

| 타입                | 값                                                          | 설명                                             |
|-------------------|------------------------------------------------------------|------------------------------------------------|
| `TaskFormUiState` | `isEdit`, `content`                                        | `isEdit`에 따라 상단 바 제목을 "할 일 추가" / "할 일 수정"으로 표시 |
| `TaskFormContent` | `Loading` / `Error(message)` / `NotFound` / `Editing(...)` | 화면 본문. 넷 중 하나만 그림. 생성은 처음부터 `Editing`으로 시작     |
| `Editing`         | `form`, `fieldErrors`, `isSaving`, `saveError`             | 입력값, 칸별 검증 에러, 저장 중 여부, 저장 실패 문구               |

| 컴포넌트                  | 동작                                                                  |
|-----------------------|---------------------------------------------------------------------|
| `TaskFormTopBar`      | 뒤로 가기, 저장 버튼. 저장 중에는 버튼 자리에 진행 표시                                   |
| `TitleField`          | 한 줄, 최대 50자. 키보드 "다음" 키로 내용 칸 이동                                    |
| `DescriptionField`    | 여러 줄, 최대 500자                                                       |
| `LimitedTextField`    | 제목·내용 칸의 공통 동작. 최대 길이를 넘는 입력(붙여넣기 포함)은 통째로 무시하고, 아래에 에러 문구와 글자 수 표시 |
| `StatusSelector`      | 할 일 / 진행 중 / 완료 중 하나 선택                                             |
| `PrioritySelector`    | 낮음 / 보통 / 높음 중 하나 선택                                                |
| `DueDateField`        | 누르면 달력이 열리고, ✕ 버튼으로 마감일 삭제                                          |
| `DueDatePickerDialog` | 마감일 달력. 기존 마감일을 선택한 채로 열림                                           |

- 저장 중에는 모든 입력 칸, 저장 버튼, 뒤로 가기(상단 바·시스템)를 막습니다.
- 칸별 검증 에러는 해당 칸 아래에 표시합니다. 앱의 검증 결과와 서버의 `400 VALIDATION_ERROR` 응답을 같은 형태(
  `Map<TaskField, FieldError>`)로 받아 같은 방식으로 보여줍니다.
- 저장 실패 문구는 스낵바로 보여준 뒤 `onSaveErrorShown`으로 지웁니다.

#### 공통 컴포넌트

| 컴포넌트                                               | 용도                                                             |
|----------------------------------------------------|----------------------------------------------------------------|
| `LoadingContent` / `ErrorContent` / `EmptyContent` | 모든 화면의 로딩 / 에러(재시도 버튼) / 빈 상태 표시를 통일                           |
| `StatusChip`                                       | 할 일 상태 표시. `onClick`이 있으면 탭해서 다음 상태로 변경(목록의 빠른 상태 변경), 없으면 표시만 |
| `PriorityBadge`                                    | 우선순위 표시                                                        |
| `BackButton`                                       | 상단 바 뒤로 가기. 저장·삭제 중에는 `enabled = false`로 막음                    |

#### 표시 규칙

- 상태·우선순위의 문구와 색은 presentation 계층에서 정합니다(`TaskStatus.labelResource`, `TaskPalette`). 도메인 enum에는 화면
  개념을 넣지 않습니다.
- `DomainError` → 화면 문구 변환은 `Throwable.toMessageResource()` 한 곳에서 합니다.
- 날짜는 `2026.12.10`, 시각은 기기 시간대 기준 `2026.12.01 18:00` 형식으로 표시합니다.
- 달력(DatePicker)은 날짜를 "UTC 기준 그날 0시"의 밀리초로 주고받으므로, `LocalDate`와의 변환은 항상 UTC로 합니다(
  `toPickerMillis()` / `toPickerDate()`).
- 화면 문구는 모두 `composeResources/values/strings.xml`에 둡니다.

### 데이터 계층

#### 요청 흐름

```mermaid
flowchart LR
    R["Repository 구현<br/>(AuthRepositoryImpl, TaskRepositoryImpl)"] --> A["ApiClient<br/>(Ktor HttpClient)"]
    A -->|"실서버 모드"| O["OkHttp 엔진"] --> S["실서버"]
    A -->|"Mock 모드"| M["Mock 엔진"] --> MS["MockServer<br/>(앱 내장)"]
```

Repository부터 `ApiClient`까지는 Mock 모드와 실서버 모드가 같은 코드를 지납니다. 다른 것은 요청을 실제로 보내는 엔진과 Base URL뿐입니다.

#### 구성 요소

| 구성 요소                                        | 역할                                                                                                                                                                                       |
|----------------------------------------------|------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| `ApiClient`                                  | 모든 요청에 Base URL과 `Authorization: Bearer <토큰>`을 붙이고, 공통 응답(`{ success, data, error }`)에서 `data`만 꺼냄. 실패는 모두 `DomainError`로 바꿔 던짐. 응답을 15초 안에 받지 못하면 시간 초과. `401 UNAUTHORIZED`를 받으면 세션을 지움 |
| `dto/request`, `dto/response`                | API의 JSON 형식 그대로의 클래스. 상태·우선순위·날짜는 문자열로 받음                                                                                                                                               |
| `mapper/DtoMapper`, `mapper/ApiValues`       | DTO ↔ 도메인 모델 변환. 도메인 enum과 API 문자열(`todo`, `high` 등)의 대응표를 앱과 Mock 서버가 함께 사용                                                                                                             |
| `mapper/ErrorMapper`                         | 실패 응답 → `DomainError` 변환                                                                                                                                                                 |
| `SessionStorage`                             | 로그인 세션(토큰, 만료 시각, 사용자) 보관소. 세션을 `StateFlow`로 내보내 로그인 여부(`isLoggedIn`)의 출처가 됨. 구현은 메모리 보관(`InMemorySessionStorage`, 테스트용)과 암호화 저장(`EncryptedSessionStorage`, 앱) 두 가지                      |
| `EncryptedSessionStorage`                    | 세션을 메모리에 두고, 저장·삭제할 때 세션 전체(JSON)를 암호화해 앱 DB에도 반영. DB 반영은 앱 수명 동안 유지되는 범위에서 IO 스레드로, 한 번에 하나씩 실행함. 앱을 켤 때 `restore()`로 DB의 세션을 복호화해 메모리에 올림. 복호화할 수 없는 기록(키 삭제, 손상)은 지움                  |
| `KeystoreSessionCipher` (androidMain)        | Android Keystore 안에 만든 AES-256 키로 AES-GCM 암호화·복호화. 키는 Keystore 밖으로 꺼낼 수 없음. 결과는 IV(12바이트) + 암호문                                                                                          |
| `AppDatabase`, `SessionDao`, `SessionEntity` | 앱의 Room DB(`app.db`). `session` 테이블에 암호화한 세션 한 행만 둠                                                                                                                                      |
| `AuthRepositoryImpl`, `TaskRepositoryImpl`   | 도메인의 Repository 인터페이스 구현. 요청을 만들어 `ApiClient`로 보내고, 응답을 도메인 모델로 바꿔 돌려줌. `TaskRepositoryImpl`은 생성·수정·상태 변경·삭제가 성공하면 `changes`로 알림                                                         |
| `MockServer`                                 | 앱 내장 Mock 서버. Mock 엔진으로 받은 요청을 경로별로 나눠 처리하고, API 명세 형식의 JSON과 상태 코드로 응답함                                                                                                                 |
| `MockAuthApi`, `MockTaskApi`, `MockSeedData` | Mock 서버의 인증 API, 할 일 API, 초기 데이터(부록 B 기반)                                                                                                                                                |
| `MockStore` / `InMemoryMockStore`            | Mock 서버가 사용자·할 일·발급한 토큰을 읽고 쓰는 곳(실서버의 DB 역할). 필터·정렬·검증은 Mock API가 하고, 저장소는 읽고 쓰기만 함. 메모리 구현은 초기 데이터로 시작함                                                                                 |
| `RoomMockStore`, `MockDatabase`, `MockDao`   | Mock 서버 데이터를 Room DB(`mock_server.db`)의 `users`·`tasks`·`tokens` 테이블에 저장. 사용자 테이블이 비어 있을 때(처음 실행)만 초기 데이터를 넣음. 할 일 번호는 자동 증가라 지운 id를 다시 쓰지 않음                                            |
| `AppContainer`                               | 위 객체들을 만들어 연결함. `mock()`은 Mock 서버, `real(baseUrl)`은 실서버와 통신하는 컨테이너를 만듦                                                                                                                   |

#### 실패 처리

`ApiClient`는 요청과 응답 변환 중에 난 예외를 아래처럼 `DomainError`로 바꿉니다. 호출하는 쪽은 `DomainError`만 처리하면 됩니다.

| 발생한 예외                                         | 상황                                                  | 바꾼 결과                                                                                                                        |
|------------------------------------------------|-----------------------------------------------------|------------------------------------------------------------------------------------------------------------------------------|
| 2xx가 아닌 응답                                     | 서버가 실패로 응답                                          | 응답의 `error.code`로 판단. `fields` 형식이 명세와 달라도 `code`는 읽음. 본문이 JSON이 아니어서 코드를 알 수 없으면 HTTP 상태 코드로 판단(401·403·404, 나머지는 `Server`) |
| `IOException`                                  | 연결 실패, 시간 초과(15초)                                   | `Network`                                                                                                                    |
| `IllegalArgumentException`                     | 성공 응답인데 본문 형식이 명세와 다름, 또는 앱이 모르는 값(상태 `archived` 등) | `Server`                                                                                                                     |
| 코루틴 취소(`CancellationException`), `DomainError` | 화면을 떠나 요청이 취소됨 등                                    | 바꾸지 않고 그대로 다시 던짐                                                                                                             |

응답을 도메인 모델로 바꾸는 작업도 이 처리 범위 안에서 합니다. 서버가 앱이 모르는 값을 보내도 앱이 종료되지 않고 에러 화면을 보여줄 수 있습니다.

#### Mock 서버

- 앱은 데이터를 Mock 서버 DB(`mock_server.db`)에 저장해, 앱을 다시 켜도 남습니다. 처음 실행할 때(사용자 테이블이 비어 있을 때)만 초기 데이터를
  넣습니다. 테스트는 메모리 저장소를 써서 테스트마다 초기 데이터로 시작합니다.
- 요청은 한 번에 하나씩 처리해(`Mutex`) 동시에 요청이 와도 데이터가 꼬이지 않습니다.
- 토큰은 로그인할 때 발급하고 1시간 뒤 만료됩니다. 만료된 토큰으로 요청하면 `401 UNAUTHORIZED`로 응답합니다.
- 생성·수정 요청은 앱과 같은 도메인 검증기(`TaskValidator`)로 다시 검사합니다.
- 응답 규칙은 [3. API 명세](#3-api-명세)를 따릅니다.

---

## 3. API 명세

과제 부록 A의 명세를 기준으로 하고, 명세에 없던 규칙을 정하거나 바꾼 부분은 [부록 A에서 바꾸거나 새로 정한 부분](#부록-a에서-바꾸거나-새로-정한-부분)에 이유와 함께
정리했습니다. 앱 내장 Mock 서버는 이 명세대로 동작하며, 실서버도 이 명세를 따른다고 가정합니다.

### 기본 정보

| 항목       | 내용                                                                                     |
|----------|----------------------------------------------------------------------------------------|
| Base URL | `{BASE_URL}/api/v1/`. Mock 모드는 `https://mock.actionfit.test/api/v1/` (실제 네트워크로 나가지 않음) |
| 인증       | `Authorization: Bearer {accessToken}`. 로그인 외 모든 API에 필요                                |
| 본문 형식    | JSON (`Content-Type: application/json`)                                                |
| 날짜·시각    | 마감일은 `2026-12-10`(날짜만), 생성·수정 시각은 ISO 8601 UTC(`2026-12-01T09:00:00Z`)                 |

**공통 응답 형식**

```json
// 성공
{
  "success": true,
  "data": {
    ...
  }
}

// 실패
{
  "success": false,
  "error": {
    "code": "UNAUTHORIZED",
    "message": "토큰이 만료되었습니다."
  }
}
```

### 데이터 모델

**User**

| 필드      | 타입       | 설명               |
|---------|----------|------------------|
| `id`    | `string` | 유저 ID (`u_1`)    |
| `email` | `string` | 이메일              |
| `name`  | `string` | 이름               |
| `role`  | `string` | `user` / `admin` |

**Task**

| 필드            | 타입               | 설명                                              |
|---------------|------------------|-------------------------------------------------|
| `id`          | `string`         | 할 일 ID (`t_1`)                                  |
| `userId`      | `string`         | 소유 유저 ID                                        |
| `title`       | `string`         | 제목. 1~50자                                       |
| `description` | `string`         | 상세 내용. 최대 500자. 없으면 빈 문자열(앱은 `null`도 빈 문자열로 받음) |
| `status`      | `string`         | `todo` / `doing` / `done`                       |
| `priority`    | `string`         | `low` / `medium` / `high`                       |
| `dueDate`     | `string \| null` | 마감일. 없으면 `null`                                 |
| `createdAt`   | `string`         | 생성 시각                                           |
| `updatedAt`   | `string`         | 수정 시각                                           |

**Page** (목록 응답의 `data`)

| 필드        | 타입        | 설명            |
|-----------|-----------|---------------|
| `items`   | `Task[]`  | 현재 페이지 항목     |
| `page`    | `number`  | 현재 페이지 번호     |
| `limit`   | `number`  | 실제 적용한 페이지 크기 |
| `total`   | `number`  | 조건에 맞는 전체 개수  |
| `hasNext` | `boolean` | 다음 페이지 존재 여부  |

### 엔드포인트

| 메서드      | 경로            | 설명                 | 성공              | 주요 실패                                                       |
|----------|---------------|--------------------|-----------------|-------------------------------------------------------------|
| `POST`   | `/auth/login` | 로그인                | `200` 토큰과 유저 정보 | `401 INVALID_CREDENTIALS`, `400 VALIDATION_ERROR`           |
| `GET`    | `/auth/me`    | 현재 로그인한 유저         | `200` User      | `401 UNAUTHORIZED`                                          |
| `GET`    | `/tasks`      | 본인 할 일 목록          | `200` Page      | `400 VALIDATION_ERROR`, `401 UNAUTHORIZED`                  |
| `GET`    | `/tasks/:id`  | 할 일 단건 조회          | `200` Task      | `404 NOT_FOUND`, `401 UNAUTHORIZED`                         |
| `POST`   | `/tasks`      | 할 일 생성             | `201` 생성된 Task  | `400 VALIDATION_ERROR`, `401 UNAUTHORIZED`                  |
| `PATCH`  | `/tasks/:id`  | 할 일 수정 (보낸 필드만 변경) | `200` 수정된 Task  | `400 VALIDATION_ERROR`, `404 NOT_FOUND`, `401 UNAUTHORIZED` |
| `DELETE` | `/tasks/:id`  | 할 일 삭제             | `204` 본문 없음     | `404 NOT_FOUND`, `401 UNAUTHORIZED`                         |

- 할 일 API는 모두 **본인 할 일만** 다룹니다. 다른 사람의 할 일은 없는 할 일과 같이 `404 NOT_FOUND`로 응답합니다.
- 관리자 API(부록 A-3: `/admin/users`, `/admin/tasks`, `/admin/stats`)는 Advanced B 범위라 현재 구현하지 않았습니다.

#### `POST /auth/login`

```json
// Request
{
  "email": "user1@actionfit.test",
  "password": "password1"
}

// Response 200
{
  "success": true,
  "data": {
    "accessToken": "mock-token-u_1-1",
    "expiresIn": 3600,
    "user": {
      "id": "u_1",
      "email": "user1@actionfit.test",
      "name": "김철수",
      "role": "user"
    }
  }
}
```

- `expiresIn`은 토큰이 유효한 시간(초)입니다. 앱은 응답을 받은 시각에 더해 만료 시각으로 보관합니다.
- 로그아웃 API는 없습니다. 앱이 보관한 토큰을 지우는 것으로 로그아웃합니다.

#### `GET /tasks`

| Query    | 타입       | 기본값         | 설명                                   |
|----------|----------|-------------|--------------------------------------|
| `status` | `string` | (없음 = 전체)   | `todo` / `doing` / `done`            |
| `sort`   | `string` | `createdAt` | `dueDate` / `priority` / `createdAt` |
| `order`  | `string` | `desc`      | `asc` / `desc`                       |
| `page`   | `number` | `1`         | 1 이상                                 |
| `limit`  | `number` | `20`        | 1 이상. 50을 넘으면 50으로 맞춤                |

- 정렬 기준 값이 같으면 최신 생성순(`createdAt` 내림차순), 그것도 같으면 `id` 순으로 정렬합니다.
- `sort=dueDate`일 때 마감일이 없는 할 일은 정렬 방향과 관계없이 맨 뒤에 둡니다.
- 모르는 값(`status=archived`)이나 범위를 벗어난 값(`page=0`)은 `400 VALIDATION_ERROR`로 응답합니다.

#### `POST /tasks`

```json
// Request
{
  "title": "디자인 QA",
  "description": "메인 화면 디자인 QA",
  "status": "todo",
  "priority": "medium",
  "dueDate": "2026-12-12"
}
```

- 다섯 필드를 모두 보냅니다. 마감일이 없으면 `"dueDate": null`입니다.
- 제목과 내용은 앞뒤 공백을 지운 뒤 검증하고 저장합니다.
- 응답은 `201`과 서버가 `id`, `userId`, `createdAt`, `updatedAt`을 채운 Task입니다.

#### `PATCH /tasks/:id`

보낸 필드만 바꿉니다. 검증 규칙은 생성과 같습니다.

| 보낸 값                      | 의미     |
|---------------------------|--------|
| `"dueDate": "2026-12-20"` | 마감일 변경 |
| `"dueDate": null`         | 마감일 삭제 |
| `dueDate`를 보내지 않음         | 마감일 유지 |

앱은 수정 화면에서 저장할 때 다섯 필드를 모두 보내고, 목록에서 상태만 바꿀 때는 `{ "status": "done" }`만 보냅니다.

#### `DELETE /tasks/:id`

성공하면 `204 No Content`로 본문 없이 응답합니다. 이미 삭제했거나 없는 할 일이면 `404 NOT_FOUND`입니다.

### 에러 코드

| HTTP | `code`                | 설명                             | 앱의 `DomainError`     |
|------|-----------------------|--------------------------------|----------------------|
| 400  | `VALIDATION_ERROR`    | 입력값 검증 실패, 요청 형식 오류, 잘못된 조회 조건 | `Validation(fields)` |
| 401  | `INVALID_CREDENTIALS` | 로그인 정보 불일치                     | `InvalidCredentials` |
| 401  | `UNAUTHORIZED`        | 토큰 없음 / 알 수 없는 토큰 / 만료         | `Unauthorized`       |
| 403  | `FORBIDDEN`           | 권한 없음                          | `Forbidden`          |
| 404  | `NOT_FOUND`           | 할 일이 없거나 본인 것이 아님, 없는 API 경로   | `NotFound`           |
| 500  | `INTERNAL_ERROR`      | 서버 오류                          | `Server(code)`       |

앱이 모르는 `code`는 `Server(code)`로 처리합니다.

### 검증 실패 응답 (과제 명세에서 확장)

과제 명세는 검증 실패 시 `error.fields`에 **필드별 메시지**를 담는다고만 정합니다. 이 앱은 필드마다 메시지 대신 객체(`FieldErrorResponse`)를
담도록 확장했습니다.

```json
{
  "success": false,
  "error": {
    "code": "VALIDATION_ERROR",
    "message": "입력값을 확인하세요",
    "fields": {
      "title": {
        "code": "REQUIRED",
        "message": "제목을 입력하세요"
      },
      "description": {
        "code": "TOO_LONG",
        "message": "설명은 500자 이하로 입력하세요",
        "max": 500
      }
    }
  }
}
```

| 프로퍼티      | 타입       | 용도                                                                                             |
|-----------|----------|------------------------------------------------------------------------------------------------|
| `code`    | `String` | 실패 이유. `REQUIRED`(비어 있음), `TOO_LONG`(글자 수 초과). 앱은 이 값으로 화면 검증과 같은 `FieldError`를 만들어 같은 문구를 보여줌 |
| `message` | `String` | 사람이 읽는 설명. 명세의 "필드별 메시지"에 해당하며, 앱 화면에는 쓰지 않음(로그·디버깅용)                                          |
| `max`     | `Int?`   | `TOO_LONG`일 때만 있음. 최대 글자 수로, "50자 이하로 입력하세요"처럼 문구에 숫자를 채울 때 사용                                 |

- `fields`의 키는 필드 이름(`title`, `description`)입니다.
- 앱이 모르는 필드나 `code`는 건너뛰고 나머지만 표시합니다.
- 과제 부록 A처럼 `fields`의 값이 문자열이면 칸별 에러는 표시하지 않고, 일반 검증 실패(`DomainError.Validation`, "입력값을 확인하세요")로
  처리합니다. 서버 문구는 화면에 쓰지 않습니다.
- 앱은 저장 전에 같은 규칙으로 먼저 검증하므로, 이 응답은 서버와 앱의 규칙이 어긋났을 때(예: 서버만 글자 수 한도를 바꾼 경우)에만 옵니다.

### 부록 A에서 바꾸거나 새로 정한 부분

| 항목                       | 부록 A         | 이 앱의 명세                                  | 이유                                                                           |
|--------------------------|--------------|------------------------------------------|------------------------------------------------------------------------------|
| 검증 실패의 `error.fields`    | 필드별 메시지      | 필드별 객체(`code`, `message`, `max`)         | 앱이 화면 검증과 같은 문구를 보여주기 위함. [검증 실패 응답](#검증-실패-응답-과제-명세에서-확장) 참고                |
| 정렬 기준 값이 같을 때 순서         | 정하지 않음       | 최신 생성순, 그다음 `id` 순                       | 순서가 정해지지 않으면 페이지를 넘길 때 같은 할 일이 두 번 나오거나 빠질 수 있음                              |
| 마감일순 정렬에서 마감일 없는 할 일     | 정하지 않음       | 정렬 방향과 관계없이 맨 뒤                          | 마감일이 없는 할 일은 급하지 않은 일이므로, 오름차순(급한 순)에서도 내림차순에서도 마감일 있는 할 일보다 뒤에 보이는 것이 자연스러움 |
| `limit`이 50을 넘을 때        | 최대 50        | 에러 대신 50으로 맞추고, 실제 적용한 값을 응답 `limit`에 담음 | 큰 값을 요청한 앱이 실패하지 않고 받을 수 있는 만큼 받게 함                                          |
| 잘못된 조회 조건, 요청 본문 형식 오류   | 정하지 않음       | `400 VALIDATION_ERROR` (`fields` 없음)     | 요청이 잘못된 경우를 모두 하나의 코드로 알림. 필드 단위 문제가 아니므로 `fields`는 비움                       |
| `PATCH`의 `dueDate: null` | "변경할 필드만 전송" | `null`은 마감일 삭제, 필드를 보내지 않으면 유지           | "변경 안 함"과 "마감일 삭제"를 구분하기 위함                                                  |
| 제목·내용의 앞뒤 공백             | 정하지 않음       | 지운 뒤 검증하고 저장                             | 공백만 있는 제목을 막고, 앱 검증과 결과를 같게 함                                                |
| 없는 API 경로                | 정하지 않음       | `404 NOT_FOUND`                          | 실패 응답 형식을 모든 경우에 맞춤                                                          |

---

## 4. 빌드 및 실행 방법

### 빌드

| 작업                  | 명령                                                    |
|---------------------|-------------------------------------------------------|
| Android 앱 (Debug)   | `./gradlew :androidApp:assembleDebug`                 |
| 연결된 기기·에뮬레이터에 설치    | `./gradlew :androidApp:installDebug`                  |
| 테스트 (PC의 JVM)       | `./gradlew :shared:testAndroidHostTest`               |
| 테스트 (기기·에뮬레이터)      | `./gradlew :shared:connectedAndroidDeviceTest`        |
| Android 앱 (Release) | `./gradlew :androidApp:assembleRelease` (아래 서명 설정 필요) |

### Release 빌드

1. 프로젝트 루트에서 서명 키를 만듭니다. 비밀번호를 두 번 묻습니다.

   ```bash
   keytool -genkeypair -v -keystore release.jks -alias actionfit -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=ActionFit Test"
   ```

2. 프로젝트 루트에 `keystore.properties`를 만듭니다.

   ```text
   storeFile=release.jks
   storePassword=<1번에서 정한 비밀번호>
   keyAlias=actionfit
   keyPassword=<1번에서 정한 비밀번호>
   ```

3. `./gradlew :androidApp:assembleRelease`를 실행합니다. APK는
   `androidApp/build/outputs/apk/release/androidApp-release.apk`에 만들어집니다.

- `release.jks`와 `keystore.properties`는 `.gitignore`로 저장소에서 제외됩니다.
- `keystore.properties`가 없으면 Release 빌드는 서명 정보가 필요하다는 메시지와 함께 실패합니다. 서명하지 않은 APK는 기기에 설치할 수 없기
  때문입니다. Debug 빌드에는 영향이 없습니다.
- 실서버 전환 프로퍼티(`-PuseMock`, `-PbaseUrl`)는 Release 빌드에도 똑같이 쓸 수 있습니다. 옵션이 없으면 Mock 모드입니다.
- Debug와 Release는 서명 키가 달라서 서로 덮어 설치되지 않습니다. 기기에 다른 쪽이 설치되어 있으면 먼저 삭제합니다.

### 저장된 데이터 확인

앱을 실행한 채로 Android Studio의 **View → Tool Windows → App Inspection → Database Inspector**를 열면 앱 DB(
`app.db`)를 볼 수 있습니다. 로그인하면 `session` 테이블에 암호화된 세션 한 행이 생기고(평문 토큰·이메일은 보이지 않음), 로그아웃하면 지워집니다.

Mock 모드에서는 Mock 서버 DB(`mock_server.db`)도 함께 보입니다. `users`, `tasks`, `tokens` 테이블에 Mock 서버의 사용자, 할 일,
발급한 토큰이 저장됩니다. 실서버라면 서버에 있을 데이터이므로 앱 DB와 나눠 두었습니다.

### Mock 모드 (기본)

옵션 없이 빌드하면 앱 내장 Mock 서버로 동작합니다. 서버나 네트워크가 필요 없습니다.

| 계정                     | 비밀번호        | 이름  | 권한    | 초기 할 일 |
|------------------------|-------------|-----|-------|--------|
| `user1@actionfit.test` | `password1` | 김철수 | user  | 31개    |
| `user2@actionfit.test` | `password2` | 이영희 | user  | 6개     |
| `admin@actionfit.test` | `admin1234` | 관리자 | admin | 없음     |

- 계정과 할 일 5개는 과제 부록 B의 더미 데이터이고, 페이지네이션을 확인할 수 있도록 할 일을 추가로 넣었습니다(`MockSeedData`).
- 데이터는 기기의 Mock 서버 DB에 저장되어, 앱을 완전히 종료했다가 다시 켜도 남습니다. 초기 데이터로 되돌리려면 앱 데이터를 지우거나 앱을 다시 설치합니다. DB는
  Android 백업·기기 이전에 넣지 않으므로, 다시 설치하면 처음 상태로 시작합니다.

### 실서버로 전환

빌드할 때 Gradle 프로퍼티 두 개를 넘깁니다. 코드는 바꾸지 않습니다.

```bash
./gradlew :androidApp:assembleDebug -PuseMock=false -PbaseUrl=https://api.example.com/api/v1/
```

| 프로퍼티      | 기본값    | 설명                                                        |
|-----------|--------|-----------------------------------------------------------|
| `useMock` | `true` | `false`면 실서버와 통신                                          |
| `baseUrl` | 없음     | 실서버 주소. `/api/v1/`까지 포함하고 `/`로 끝나야 함. `useMock=false`면 필수 |

- `useMock=false`인데 `baseUrl`이 없으면 빌드가 실패합니다. 주소 없이 만든 앱이 배포되는 것을 막기 위함입니다.
- 명령마다 넘기지 않으려면 `gradle.properties`에 `useMock=false`, `baseUrl=...`을 적어도 됩니다.
- 두 값은 빌드할 때 `BuildConfig.USE_MOCK`, `BuildConfig.BASE_URL`로 들어가고, `ActionFitApplication`이 이 값으로
  `AppContainer.mock()` 또는 `AppContainer.real(baseUrl)`을 만듭니다.
- 실서버는 `https` 주소여야 합니다. Android는 기본 설정에서 암호화하지 않은 `http` 통신을 막습니다.
- 실서버는 [3. API 명세](#3-api-명세)를 따라야 합니다. 특히 검증 실패 응답의 `fields` 형식이 부록 A와 다릅니다. 부록 A 형식으로 오면 칸별 에러 없이
  일반 검증 실패로만 표시됩니다.

---

## 5. 구현한 항목 체크리스트

### Required

- [x] 로그인 (토큰 보관, Authorization 헤더 첨부, 실패 메시지, 로그아웃)
- [x] 목록 화면 (표시, 상태 필터, 정렬, 페이지네이션, 로딩·에러·재시도·빈 상태)
- [x] 생성 / 수정 화면 (모든 필드 입력, 입력값 검증 및 에러 메시지)
- [x] 상세 화면 (전체 정보, 수정·삭제 진입)
- [x] 삭제 확인 다이얼로그
- [x] 목록에서 빠른 상태 변경
- [x] API 명세 기반 연동 계층 + 앱 내장 Mock
- [x] 화면 / 상태관리 / 데이터 계층 분리
- [x] Release APK

### Advanced

- [x] A. 인증 · 데이터 고도화 (보안 저장소, 자동 로그인, 401 처리, Mock 데이터 영속화)
- [ ] B. 웹 관리자 대시보드
- [ ] C. 디바이스 네이티브 기능

---

## 6. 과제 중 스스로 내린 판단과 그 이유

### 구조

| 판단                                     | 이유                                                             |
|----------------------------------------|----------------------------------------------------------------|
| 단일 모듈 + 패키지로 계층 분리                     | 과제 기간 안에서 모듈별 Gradle 설정 비용을 줄임. 계층 경계를 지켜 두어 나중에 멀티모듈로 나누기 쉬움  |
| UseCase는 로직이 있는 동작에만 둠                 | Repository 호출만 전달하는 클래스는 보일러플레이트만 늘림. 검증·상태 순환처럼 규칙이 있는 동작만 분리 |
| Service·DataSource 계층을 두지 않음           | 데이터 출처가 API 하나라 Repository는 요청과 변환만 함. 출처가 둘이 되면 그때 나눔         |
| DI 라이브러리 없이 `AppContainer`로 직접 구성      | 만들 객체가 적고, Hilt는 KMP 공통 코드에서 쓸 수 없음                            |
| `AppContainer`는 `Application`에서 하나만 만듦 | `Activity`에서 만들면 화면 회전 때 로그인 세션과 Mock 데이터가 사라짐                 |

### 도메인 · 에러 처리

| 판단                                            | 이유                                                                                    |
|-----------------------------------------------|---------------------------------------------------------------------------------------|
| 실패를 예외(`DomainError`)로 전달                     | 호출부가 가장 단순함. `Result`는 모든 호출부에 분기가 필요함. 코루틴 취소(`CancellationException`)는 바꾸지 않고 다시 던짐 |
| `DomainError` 하위 타입을 `object`가 아닌 `class`로 정의 | 생성할 때마다 스택 트레이스가 남아 디버깅이 쉬움                                                           |
| 검증 규칙을 도메인에 둠                                 | 화면과 Mock 서버가 같은 규칙을 씀                                                                 |
| `Task`와 입력 모델 `TaskForm`을 분리                  | `Task`는 저장된 확정 값, `TaskForm`은 검증 전 입력 값으로 의미가 다름. 입력에만 필요한 값이 `Task`로 섞이지 않음          |
| 응답을 도메인 모델로 바꾸다 난 예외도 `DomainError`로 바꿈       | 서버가 앱이 모르는 값을 보내도 앱이 종료되지 않고 에러 화면을 보여줌                                               |
| 실패 응답은 `error.code`를 먼저, 모르면 HTTP 상태 코드로 판단   | 같은 401이라도 로그인 실패와 토큰 만료는 처리가 다름. JSON이 아닌 에러 응답도 최소한 구분함                              |

### API · 네트워크

| 판단                                                                | 이유                                                                                             |
|-------------------------------------------------------------------|------------------------------------------------------------------------------------------------|
| Mock 서버를 HTTP 단계(Ktor Mock 엔진)에 둠                                 | Mock 모드에서도 `ApiClient`·JSON·에러 변환을 그대로 거침. 실서버와의 차이가 엔진과 Base URL뿐임                            |
| Mock 서버 데이터는 저장소 인터페이스(`MockStore`) 뒤에 두고, 앱은 Room·테스트는 메모리 구현을 씀 | 응답 규칙은 그대로 두고 데이터를 읽고 쓰는 곳만 바꿈. PC에서 도는 테스트는 Room DB를 만들 수 없어 메모리 구현을 쓰고, Room 구현은 기기 테스트로 확인함 |
| Mock 초기 데이터는 사용자 테이블이 비어 있을 때만 넣음                                 | 할 일 테이블로 판단하면, 할 일을 모두 지운 뒤 앱을 다시 켰을 때 초기 데이터가 다시 들어감                                          |
| Mock 서버 토큰은 순번이 아닌 무작위 값으로 발급                                     | 토큰이 앱을 다시 켜도 남으므로, 순번으로 만들면 다시 켰을 때 이전에 발급한 토큰과 겹칠 수 있음                                        |
| 실서버 엔진은 Ktor 자동 선택에 맡김                                            | 플랫폼별 코드 없이 엔진 의존성(Android는 OkHttp)만으로 정해짐. OkHttp가 선택되는지 테스트로 확인함                              |
| DTO와 도메인 모델 분리                                                    | API 형식(문자열 상태·날짜)이 바뀌어도 변환 코드만 고치면 됨                                                           |
| 수정은 전체 필드, 상태 변경은 `status`만 전송                                    | PATCH에서 `null`이 "변경 안 함"인지 "값 삭제"인지 구분할 수 없는 문제를 피함                                            |
| 정렬·필터는 서버가 처리                                                     | 앱은 받은 페이지만 가지고 있어 직접 정렬하면 전체 순서가 틀림                                                            |
| 검증 실패 응답의 필드 에러를 객체(`code`, `max`)로 받음                            | 서버 문구 대신 앱 문구(`strings.xml`)로 화면 검증과 똑같이 보여줌. 명세와 형식이 다르므로 실서버도 이 형식을 따라야 함                    |
| 요청 시간 제한 15초                                                      | 기본값은 제한이 없어 응답이 오지 않으면 로딩이 끝나지 않음                                                              |
| 달력 날짜 변환은 UTC로 함                                                  | 기기 시간대로 바꾸면 날짜가 어긋날 수 있음                                                                       |

### 인증 · 세션

| 판단                                                                      | 이유                                                                                                                                                  |
|-------------------------------------------------------------------------|-----------------------------------------------------------------------------------------------------------------------------------------------------|
| 로그인 여부(`isLoggedIn`)를 보고 한 곳에서 화면 이동                                    | 토큰 만료 처리를 화면·요청마다 넣지 않아도 됨                                                                                                                          |
| `401 UNAUTHORIZED`를 받으면 `ApiClient`가 세션을 지움                             | 모든 요청이 지나는 곳에서 한 번만 처리함                                                                                                                             |
| 세션 저장소를 인터페이스(`SessionStorage`)로 둠                                      | 메모리 보관에서 암호화 저장으로 바꿀 때 주입하는 구현만 바꿈                                                                                                                  |
| Keystore 키로 세션 전체를 직접 AES-GCM 암호화                                       | `EncryptedSharedPreferences`는 deprecated. Keystore 키는 기기 밖으로 꺼낼 수 없어 DB 파일이 유출돼도 풀 수 없음. 토큰뿐 아니라 이메일·이름도 함께 가림                                      |
| 세션은 Room에 저장하고, 앱 DB와 Mock 서버 DB를 나눔                                    | Mock 데이터와 저장 도구를 통일하고 Database Inspector로 확인할 수 있음. Mock 서버는 원격 서버 역할이라 DB를 나눔                                                                      |
| 디스크 저장에 실패해도 로그인·로그아웃은 유지                                               | 저장 오류 때문에 앱을 못 쓰게 되지 않도록, 이번 실행은 메모리 세션으로 동작함                                                                                                       |
| DB를 Android 백업·기기 이전에서 제외(`allowBackup="false"`, `dataExtractionRules`) | Mock 서버 DB의 평문 토큰·할 일이 기기 밖으로 복사되지 않게 함. 암호화한 세션은 키(Keystore)가 따라가지 않아 다른 기기에 복원돼도 풀 수 없음. `allowBackup`만으로는 Android 12 이상의 기기 간 이전을 막지 못해 규칙을 따로 둠 |
| DB 반영은 저장소가 가진 범위에서 잠금(`Mutex`)으로 하나씩 실행하고, 그 시점의 메모리 값을 씀              | 화면의 `viewModelScope`에서 하면 로그인·로그아웃 직후 화면이 닫히며 취소될 수 있음. 저장·삭제가 겹쳐 순서가 바뀌어도 DB가 마지막 메모리 상태와 같아짐                                                      |
| 앱 시작 때 만료 확인은 저장해 둔 만료 시각으로만 함                                          | 서버에 묻지 않아 첫 화면이 빨리 뜨고 오프라인에서도 정함. 그 전에 서버가 토큰을 거부하면 기존 401 처리로 로그인 화면으로 돌아감                                                                         |
| 복호화할 수 없는 세션은 지우고 로그아웃 상태로 시작                                           | Keystore 키가 지워졌거나 기록이 손상되면 다시 읽어도 같으므로, 매번 실패하지 않게 지움. DB를 읽지 못한 경우는 일시적일 수 있어 기록을 남김                                                               |
| 세션을 확인하는 동안 스플래시 대신 빈 화면                                                | 읽고 복호화하는 데 짧은 시간만 걸려 라이브러리를 더하지 않음. 로그인 화면이 잠깐 보였다가 목록으로 넘어가는 깜빡임을 막음                                                                               |

### 화면 상태

| 판단                                          | 이유                                                                         |
|---------------------------------------------|----------------------------------------------------------------------------|
| 화면 상태를 `sealed interface`로 나눔               | 로딩·에러·목록 중 하나만 가능해 모순된 상태를 만들 수 없음. 처리 누락은 컴파일 에러로 드러남                     |
| 화면 이동은 타입 안전 경로로, `AppNavHost` 한 곳에서 관리     | 경로 문자열 실수를 컴파일 단계에서 막고, 화면은 콜백만 받아 Preview·테스트가 쉬움                         |
| 스낵바 문구를 일회성 이벤트가 아닌 상태로 보관                  | 이벤트는 화면 회전 중에 사라질 수 있음. 표시한 뒤 화면이 알려 주면 지움                                 |
| 다른 화면의 변경은 Repository 변경 알림(`changes`)으로 반영 | 결과를 이전 화면에 넘기는 방식은 목록까지 닿지 않고, 돌아올 때마다 다시 받으면 스크롤 위치가 사라짐                  |
| 목록의 순서·개수가 바뀌는 변경은 첫 페이지부터 다시 받음            | 받은 목록만 고치면 서버 페이지 경계가 밀려 다음 페이지에서 할 일을 건너뜀(테스트로 확인). 정렬 위치가 그대로인 수정만 바로 바꿈 |
| 첫 페이지를 다시 받는 동안 다음 페이지 요청을 막음               | 두 요청이 겹치면 이전 조건의 결과가 새 목록을 덮어쓸 수 있음                                        |

### 빌드 설정

| 판단                                                  | 이유                                                      |
|-----------------------------------------------------|---------------------------------------------------------|
| Mock·실서버 전환은 Gradle 프로퍼티로 함                         | 코드 수정 없이 빌드 명령으로 전환함. 기본값은 Mock이고, 실서버 주소가 없으면 빌드를 실패시킴 |
| Release 서명 정보는 git에서 제외한 `keystore.properties`에서 읽음 | 서명 키가 공개되지 않게 함. 정보가 없으면 Release 빌드를 실패시킴               |

---

## 7. AI 도구 사용 내역

### 사용한 도구

| 도구          | 용도                                      |
|-------------|-----------------------------------------|
| Claude Code | 설계 논의, 작업 계획, 코드·테스트·문서 작성, 에뮬레이터 실행 확인 |
| CodeRabbit  | PR마다 자동 코드 리뷰                           |

### 작업 방식

- **이슈 단위로 작업을 나눴습니다.** 도메인·데이터 계층은 기능 단위로, UI는 화면 단위로 이슈를 만들었습니다. 이슈마다 AI가 먼저 계획을 세우게 하고, 제가 검토해 작업
  순서를 조정한 뒤 진행했습니다.
- **한 번에 검증할 코드 양을 줄였습니다.** 정해진 순서대로 작업을 잘게 나눠, 제가 한 번에 읽고 검증할 코드를 최소화했습니다. 직접 확인한 뒤에만 커밋했고,
  커밋·푸시·PR 생성은 제가 허락할 때만 진행하게 했습니다. PR 병합은 직접 했습니다.
- **규칙을 문서로 정해 두었습니다.** 커밋·이슈·PR 형식, 코드를 바꾸면 README도 같은 PR에서 고치는 규칙, 컴포넌트 하나당 파일 하나와 Preview 같은 규칙을
  `CLAUDE.md`에 적어, AI의 결과물이 일관되게 나오도록 했습니다.
- **이해한 코드만 받아들였습니다.** 이해되지 않는 설계는 이해될 때까지 다시 설명을 요청했고, 읽기 어려운 코드는 리팩터링을 요청했습니다.

### AI의 오류·환각을 막기 위한 검증

- **CodeRabbit 리뷰:** AI를 통해 구현한 기능을 AI 리뷰를 통해 지적 내용을 실제 코드와 대조해 타당한 것만 골라 반영했습니다.
- **버그를 재현하는 테스트:** 버그가 생길 수 있는 상황을 테스트로 먼저 만들어 재현한 뒤 수정했습니다.
- **에뮬레이터에서 직접 실행:** 실제 앱을 실행해 동작을 확인했습니다.

### AI에게 맡기지 않은 것

- Release 서명 키는 직접 만들었고, 키 파일과 비밀번호는 git에서 제외했습니다.
- 작업 순서와 범위, PR 병합 같은 최종 판단은 제가 내렸습니다.

---

## 8. 아쉬운 점 / 개선할 부분

| 아쉬운 점                                                                                 | 개선할 부분                                      |
|---------------------------------------------------------------------------------------|---------------------------------------------|
| 화면(UI) 테스트가 없음. ViewModel·데이터 계층·Mock 서버는 테스트가 있지만, 화면 동작은 에뮬레이터에서 직접 확인함             | Compose UI 테스트로 로그인, 목록, 생성·수정 흐름을 자동으로 확인  |
| CI가 없음. PR마다 테스트와 빌드를 로컬에서 직접 실행함                                                     | GitHub Actions로 PR마다 테스트와 빌드, 컨벤션 확인을 자동 실행 |
| 정렬 위치가 바뀌는 수정이나 추가·삭제가 있으면 목록을 첫 페이지부터 다시 받음. 정확성을 우선한 선택이지만, 아래쪽을 보던 사용자는 스크롤 위치를 잃음 | 바뀐 항목의 위치를 서버에서 받아, 목록을 다시 받지 않고 스크롤 위치를 유지 |
| 세션을 디스크에 저장하지 못해도 조용히 넘어가고 로그를 남기지 않음                                                 | 오류 로그나 크래시 리포팅 도구를 붙여 실패를 추적                |
| Advanced B(웹 관리자 대시보드)와 C(디바이스 네이티브 기능)는 구현하지 못함. 관리자 API(`/admin/*`)도 Mock 서버에 없음    | 관리자 API를 Mock 서버에 추가한 뒤 대시보드 구현             |

