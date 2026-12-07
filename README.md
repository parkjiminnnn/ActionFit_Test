# ActionFit Test — 할 일 관리 앱

Kotlin Multiplatform + Compose Multiplatform으로 만든 할 일(Task) 관리 앱입니다.
서버 없이 앱 내장 Mock API로 동작하며, 설정 변경만으로 실서버로 전환할 수 있는 구조를 목표로 합니다.

> 문서는 작업 진행에 따라 계속 채워집니다. 현재는 도메인 계층과 화면 기반(테마, 화면 이동, 공통 컴포넌트)까지 반영되어 있습니다.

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

| 구분    | 라이브러리 (버전)                                                 | 선택 이유                                                                                                                                         |
|-------|------------------------------------------------------------|-----------------------------------------------------------------------------------------------------------------------------------------------|
| 프레임워크 | Kotlin Multiplatform 2.4.21 + Compose Multiplatform 1.13.0 | 화면·상태관리·데이터 계층을 `commonMain` 한 곳에 작성해 Android 외 플랫폼(iOS, 웹 관리자 대시보드)으로 확장할 수 있습니다. Kotlin 하나로 공통 로직부터 Android 네이티브 기능(Kotlin 코드)까지 다룰 수 있습니다. |
| UI    | Material3 (Compose Multiplatform)                          | 입력칸, 칩, 다이얼로그, 날짜 선택 등 과제 화면에 필요한 컴포넌트를 기본 제공합니다.                                                                                             |
| 화면 이동 | Navigation Compose 2.10.0 (JetBrains KMP)                  | `@Serializable` 경로로 화면과 인자를 타입 안전하게 전달하고, 뒤로 가기·화면 회전 시 상태 보존·화면별 ViewModel 범위를 기본 지원합니다.                                                     |
| 직렬화   | kotlinx-serialization 1.13.0                               | 화면 경로 직렬화에 사용하며, 이후 API 요청·응답(JSON) 변환에도 같은 라이브러리를 사용합니다.                                                                                     |
| 날짜    | kotlinx-datetime 0.8.0                                     | 마감일(`LocalDate`)과 날짜 표시 형식을 플랫폼 구분 없이 다룹니다. 시각은 Kotlin 표준 라이브러리 `kotlin.time.Instant`를 사용합니다.                                                 |
| 테스트   | kotlin-test, kotlinx-coroutines-test 1.11.0                | 공통 코드(`commonTest`)에서 도메인 규칙과 suspend 함수(UseCase)를 테스트합니다.                                                                                    |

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

| 계층             | 역할                                    | 의존 가능 대상                            |
|----------------|---------------------------------------|-------------------------------------|
| `domain`       | 비즈니스 모델, 입력 규칙, Repository 인터페이스      | Kotlin 표준 라이브러리, `kotlinx-datetime` |
| `data`         | HTTP 통신, DTO ↔ 도메인 변환, 앱 내장 Mock 서버   | `domain`                            |
| `presentation` | Compose 화면, ViewModel, 화면 상태(UiState) | `domain`                            |
| `di`           | 각 계층의 구현체를 연결                         | 전체                                  |

모든 계층은 `shared` 모듈의 `commonMain` 안에서 **패키지**로 분리합니다. `androidApp` 모듈은 Android 진입점(`MainActivity`)만
가집니다.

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
    data/           (구현 예정)
    presentation/
      theme/        색상, 테마
      navigation/   화면 경로, 화면 이동
      component/    공통 UI 컴포넌트
      login/        로그인 화면, 화면 상태, 화면 전용 컴포넌트
      tasklist/     할 일 목록 화면, 화면 상태, 화면 전용 컴포넌트
      taskdetail/   할 일 상세 화면, 화면 상태, 화면 전용 컴포넌트
      format/       날짜 표시 형식
      error/        에러 → 화면 문구 변환
    di/             (구현 예정)
  composeResources/
    values/strings.xml   화면 문구
    drawable/            아이콘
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

**`TaskDraft`**: 생성 화면과 수정 화면이 함께 사용하는 입력 모델입니다. `title`, `description`, `status`, `priority`,
`dueDate`를 가집니다.

**`TaskValidator`**

| 필드            | 규칙               | 에러                        |
|---------------|------------------|---------------------------|
| `title`       | 앞뒤 공백 제거 후 1자 이상 | `FieldError.Required`     |
| `title`       | 50자 이하           | `FieldError.TooLong(50)`  |
| `description` | 500자 이하          | `FieldError.TooLong(500)` |

- 결과는 `Map<TaskField, FieldError>`이며, 비어 있으면 통과입니다.
- 같은 검증기를 **생성·수정 화면**(즉시 에러 표시)과 **앱 내장 Mock 서버**(`400 VALIDATION_ERROR` 응답)가 함께 사용합니다. 규칙이 한 곳에만
  있으므로 화면과 서버의 판단이 어긋나지 않습니다.

#### 에러

모든 실패는 `DomainError`(sealed 예외)로 표현합니다.

| `DomainError`        | 의미               | 대응하는 API 에러               | 화면 처리                     |
|----------------------|------------------|---------------------------|---------------------------|
| `InvalidCredentials` | 로그인 정보 불일치       | `401 INVALID_CREDENTIALS` | 로그인 화면에 에러 메시지            |
| `Unauthorized`       | 토큰 없음 / 만료       | `401 UNAUTHORIZED`        | 로그인 화면으로 이동               |
| `Forbidden`          | 권한 없음            | `403 FORBIDDEN`           | 에러 메시지                    |
| `NotFound`           | 리소스 없음           | `404 NOT_FOUND`           | "삭제되었거나 없는 할 일" 안내 후 목록으로 |
| `Validation(fields)` | 입력값 검증 실패        | `400 VALIDATION_ERROR`    | 필드별 에러 메시지                |
| `Network`            | 연결 실패, 시간 초과     | (응답 없음)                   | 재시도 UI                    |
| `Server(code)`       | 서버 오류, 알 수 없는 에러 | `500 INTERNAL_ERROR` 등    | 에러 메시지 + 재시도              |

#### Repository 인터페이스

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

| 상황           | 화면 기록(back stack) 처리                |
|--------------|-------------------------------------|
| 로그인 성공       | 로그인 화면을 기록에서 제거 → 목록에서 뒤로 가기 시 앱 종료 |
| 로그아웃 / 토큰 만료 | 쌓인 화면을 모두 제거하고 로그인 화면만 남김           |

> 현재 각 화면은 이동 흐름만 확인하는 임시 화면(`PlaceholderScreen`)이며, 화면별 작업에서 실제 화면으로 교체합니다.
> 로그인 화면(`LoginScreen`)과 할 일 목록 화면(`TaskListScreen`) UI는 만들어 두었고, ViewModel을 연결할 때 임시 화면과 교체합니다.

#### 로그인 화면

`LoginScreen`은 화면 상태(`LoginUiState`)와 콜백(`onEmailChange`, `onPasswordChange`, `onLoginClick`)만 받습니다.

| `LoginUiState` 필드 | 설명                                                |
|-------------------|---------------------------------------------------|
| `email`           | 입력한 이메일                                           |
| `password`        | 입력한 비밀번호                                          |
| `isLoading`       | 로그인 요청 중. 입력 칸을 막고 버튼에 진행 표시                      |
| `error`           | 실패 문구(`StringResource`). `toMessageResource()` 결과 |
| `canSubmit`       | 버튼 활성 여부. 이메일·비밀번호가 있고 요청 중이 아닐 때 (다른 필드로 계산)     |

| 컴포넌트            | 동작                                |
|-----------------|-----------------------------------|
| `EmailField`    | 이메일 키보드, 키보드 "다음" 키로 비밀번호 칸 이동     |
| `PasswordField` | 입력값 가림, 키보드 "완료" 키로 로그인            |
| `LoginButton`   | 요청 중에는 글자 대신 진행 표시                |

실패 문구는 나타나는 즉시 스크린 리더가 읽도록 했습니다(`liveRegion`).

#### 할 일 목록 화면

`TaskListScreen`은 화면 상태(`TaskListUiState`)와 콜백만 받습니다. 상태는 조회 조건(`filter`)과 본문(`content`) 두 가지로 나눕니다.

| 타입                | 값                                                    | 설명                                       |
|-------------------|------------------------------------------------------|------------------------------------------|
| `TaskFilter`      | `status`, `sort`, `order`                            | 사용자가 고른 조회 조건. `status`가 null이면 전체. 본문이 로딩·에러여도 유지 |
| `TaskListContent` | `Loading` / `Error(message)` / `Empty` / `Loaded(tasks, loadMore)` | 화면 본문. 넷 중 하나만 그림                         |
| `LoadMoreState`   | `HasMore` / `Loading` / `Error(message)` / `End`     | 목록 맨 아래(다음 페이지) 상태. `Loaded` 안에만 존재           |

| 컴포넌트              | 동작                                               |
|-------------------|--------------------------------------------------|
| `TaskListTopBar`  | 제목, 더보기(⋮) 메뉴의 로그아웃                              |
| `StatusFilterRow` | 전체 / 할 일 / 진행 중 / 완료 중 하나 선택                     |
| `SortMenu`        | 정렬 기준(마감일·우선순위·생성일)과 순서(오름·내림차순) 선택             |
| `TaskItem`        | 제목, 상태 칩, 우선순위, 마감일. 카드를 누르면 상세, 칩을 누르면 다음 상태로 변경 |
| `TaskList`        | 목록과 무한 스크롤. 끝에서 5개 남으면 다음 페이지 요청                  |
| `LoadMoreFooter`  | 목록 맨 아래의 추가 로딩 표시, 실패 시 재시도 버튼                    |
| `AddTaskButton`   | 할 일 추가 버튼                                        |

무한 스크롤은 `LoadMoreState.HasMore`일 때만 다음 페이지를 요청합니다. 요청 중에는 같은 페이지를 다시 요청하지 않고, 실패하면 자동으로 재요청하지 않고 맨 아래 재시도 버튼으로만 다시 요청합니다.

#### 할 일 상세 화면

`TaskDetailScreen`은 화면 상태(`TaskDetailUiState`)와 콜백만 받습니다. 상태는 넷 중 하나입니다.

| `TaskDetailUiState`        | 화면                                                |
|----------------------------|---------------------------------------------------|
| `Loading`                  | 로딩 표시                                             |
| `Error(message)`           | 에러 문구와 재시도 버튼                                     |
| `NotFound`                 | "삭제되었거나 존재하지 않는 할 일" 안내. 재시도 버튼 없음                |
| `Loaded(task, isDeleting)` | 할 일 상세. `isDeleting`이면 상단에 진행 표시, 수정·삭제 버튼 비활성 |

| 컴포넌트                  | 동작                                                 |
|-----------------------|----------------------------------------------------|
| `TaskDetailTopBar`    | 뒤로 가기, 수정·삭제 버튼. 수정·삭제는 할 일을 불러온 뒤에만 보여줌           |
| `TaskDetailInfo`      | 제목, 상태, 우선순위, 마감일, 내용, 생성·수정 시각. 값이 없으면 "없음"으로 표시 |
| `DeleteConfirmDialog` | 삭제 확인. "삭제"를 눌러야 삭제 요청. 삭제 버튼은 에러 색으로 구분           |

상세 화면의 상태 칩은 표시만 하고 누를 수 없습니다. 상태 변경은 목록의 칩이나 수정 화면에서 합니다.

#### 공통 컴포넌트

| 컴포넌트                                               | 용도                                     |
|----------------------------------------------------|----------------------------------------|
| `LoadingContent` / `ErrorContent` / `EmptyContent` | 모든 화면의 로딩 / 에러(재시도 버튼) / 빈 상태 표시를 통일   |
| `StatusChip`                                       | 할 일 상태 표시. `onClick`이 있으면 탭해서 다음 상태로 변경(목록의 빠른 상태 변경), 없으면 표시만 |
| `PriorityBadge`                                    | 우선순위 표시                                |
| `BackButton`                                       | 상단 바 뒤로 가기                             |

#### 표시 규칙

- 상태·우선순위의 문구와 색은 presentation 계층에서 정합니다(`TaskStatus.labelResource`, `TaskPalette`). 도메인 enum에는 화면
  개념을 넣지 않습니다.
- `DomainError` → 화면 문구 변환은 `Throwable.toMessageResource()` 한 곳에서 합니다.
- 날짜는 `2026.12.10`, 시각은 기기 시간대 기준 `2026.12.01 18:00` 형식으로 표시합니다.
- 화면 문구는 모두 `composeResources/values/strings.xml`에 둡니다.

---

## 3. API 명세

> 데이터 계층(API 클라이언트, 앱 내장 Mock 서버) 구현 시 작성합니다.

---

## 4. 빌드 및 실행 방법

- Android 앱 (Debug): `./gradlew :androidApp:assembleDebug`
- 테스트: `./gradlew :shared:testAndroidHostTest`

> Release 빌드, Mock 구성, 실서버 전환 방법은 해당 작업 시 추가합니다.

---

## 5. 구현한 항목 체크리스트

### Required

- [ ] 로그인 (토큰 보관, Authorization 헤더 첨부, 실패 메시지, 로그아웃)
- [ ] 목록 화면 (표시, 상태 필터, 정렬, 페이지네이션, 로딩·에러·재시도·빈 상태)
- [ ] 생성 / 수정 화면 (모든 필드 입력, 입력값 검증 및 에러 메시지)
- [ ] 상세 화면 (전체 정보, 수정·삭제 진입)
- [ ] 삭제 확인 다이얼로그
- [ ] 목록에서 빠른 상태 변경
- [ ] API 명세 기반 연동 계층 + 앱 내장 Mock
- [ ] 화면 / 상태관리 / 데이터 계층 분리
- [ ] Release APK

### Advanced

- [ ] A. 인증 · 데이터 고도화
- [ ] B. 웹 관리자 대시보드
- [ ] C. 디바이스 네이티브 기능

---

## 6. 과제 중 스스로 내린 판단과 그 이유

| 판단                                       | 이유                                                                                                                           |
|------------------------------------------|------------------------------------------------------------------------------------------------------------------------------|
| 단일 모듈 + 패키지로 계층 분리                       | 과제 기간(3일) 안에서 KMP 모듈별 Gradle 설정 비용을 줄이기 위함. 계층 경계를 지켜 두면 나중에 멀티모듈로 나누는 작업은 파일 이동 수준으로 끝남                                     |
| 실패를 예외(`DomainError`)로 전달                | 호출부 코드가 가장 단순함. 결과 타입(`Result`/`Outcome`)은 모든 호출부에서 분기가 필요함. `runCatching`은 코루틴 취소(`CancellationException`)까지 잡아버리므로 사용하지 않음 |
| `DomainError` 하위 타입을 `class`로 정의         | 예외는 생성 위치(스택 트레이스)를 기록함. `object`로 재사용하면 첫 생성 위치만 남아 디버깅이 어려워짐                                                               |
| UseCase는 로직이 있는 곳에만                      | Repository 호출만 전달하는 클래스를 CRUD마다 만들면 보일러플레이트만 늘어남. 검증·상태 순환처럼 규칙이 있는 동작만 UseCase로 분리                                          |
| 수정은 전체 필드 전송, 상태 변경은 `status`만 전송        | PATCH에서 `dueDate: null`이 "변경 안 함"인지 "마감일 삭제"인지 구분할 수 없는 문제를 피하기 위함. 수정 화면은 모든 필드를 편집하므로 전체 전송이 자연스러움                         |
| `description`은 null 대신 빈 문자열             | 없음을 나타내는 방법을 하나로 통일해 화면과 검증 코드의 분기를 줄임                                                                                       |
| 검증 규칙을 도메인에 둠                            | 화면과 Mock 서버가 같은 규칙을 공유하도록 하기 위함                                                                                              |
| ID는 `String` 그대로 사용                      | `value class`로 감싸면 타입 안전성은 높아지지만, 과제 규모에서는 코드 증가 대비 이점이 작다고 판단                                                               |
| 정렬·필터는 서버(Mock) 역할                       | 앱은 페이지 단위로만 데이터를 받으므로, 받은 일부만 정렬하면 전체 순서가 틀림. 앱은 `TaskQuery`로 조건만 보냄                                                         |
| 화면 이동은 타입 안전 경로 + 한 곳(`AppNavHost`)에서 관리 | 문자열 경로 조립 실수를 컴파일 단계에서 막고, 화면은 콜백만 받아 Preview·테스트에서 독립적으로 다룰 수 있음                                                            |
| 라이트 테마만 지원                               | 과제 요구사항이 아니므로 범위에서 제외. 기기가 다크 모드여도 상태바 아이콘이 보이도록 시스템 바 스타일을 라이트로 고정                                                          |
| 상태·우선순위 표시 방법은 presentation 계층에서 정의      | 문구와 색은 화면의 관심사이므로 도메인 enum에 넣지 않음                                                                                            |
| 화면 문구를 리소스(`strings.xml`)로 분리            | 문구 수정 시 코드를 건드리지 않고, 다국어 지원으로 확장 가능                                                                                          |
| 화면 상태의 에러는 문자열 대신 `StringResource`로 보관   | 상태(ViewModel)는 어떤 문구인지만 정하고, 실제 문자열은 화면이 그릴 때 꺼냄. 기기 언어가 바뀌어도 상태를 다시 만들 필요가 없음                                          |
| 버튼 활성 여부(`canSubmit`)는 저장하지 않고 계산          | 입력값과 버튼 상태가 어긋날 수 없음. 요청 중에는 false가 되어 중복 요청도 막음                                                                             |
| 한 화면에서만 쓰는 컴포넌트는 그 화면 패키지에 `internal`로 둠 | 공통 컴포넌트(`component/`)와 구분하기 위함. 다른 화면에서도 쓰게 되면 그때 공통으로 옮김                                                                       |
| 목록 화면 상태를 `sealed interface`로 나눔         | 로딩·에러·빈 상태·목록 중 하나만 가능하도록 해서, "로딩 중인데 에러"처럼 말이 안 되는 상태를 만들 수 없게 함. 화면은 `when` 하나로 분기하고, 처리를 빠뜨리면 컴파일 에러로 알 수 있음 |
| 첫 페이지와 다음 페이지의 로딩·실패를 구분                 | 첫 페이지 실패는 보여줄 목록이 없어 화면 전체를 에러로, 다음 페이지 실패는 이미 받은 목록을 유지한 채 맨 아래에서만 재시도하기 위함                                       |
| 다음 페이지는 끝에서 5개 남았을 때 미리 요청              | 응답을 기다리는 동안 사용자가 스크롤하는 항목 수(응답 시간 × 스크롤 속도)보다 많이 남겨야 목록 끝에서 기다리지 않음. 한 화면에 보이는 항목 수(약 5개)를 기준으로 잡아, 불필요한 요청을 크게 늘리지 않으면서 실서버 응답 지연에도 대비함 |
| 다음 페이지 실패 시 자동 재요청하지 않음                   | 네트워크가 계속 안 될 때 스크롤할 때마다 요청이 반복되는 것을 막기 위함. 사용자가 재시도 버튼을 눌러야 다시 요청함                                                  |
| 상태 칩 접근성은 `clearAndSetSemantics`에 클릭 동작을 직접 지정 | 칩 안의 글자 대신 "할 일, 탭하면 진행 중(으)로 변경"으로 읽히게 하면서, 지워진 클릭 동작을 다시 넣어 TalkBack에서도 실행되게 함. `semantics`로 덧붙이는 방식은 에뮬레이터에서 클릭 동작이 복구되지 않았음 |
| 상세 화면에서 불러오기 실패(`Error`)와 없는 할 일(`NotFound`)을 구분 | 네트워크 오류는 다시 시도하면 성공할 수 있지만, 삭제되었거나 없는 할 일(404)은 몇 번을 시도해도 같음. 의미 없는 재시도 버튼을 보여주지 않기 위함 |
| 삭제 중 상태(`isDeleting`)는 `Loaded` 안에 둠             | 삭제 요청 중에도 할 일 내용은 그대로 보여야 하므로 별도 상태로 바꾸지 않음. 수정·삭제 버튼만 막아 중복 요청을 방지함 |
| 삭제 확인 다이얼로그 표시 여부는 화면이 관리                   | 다이얼로그를 열고 닫는 것은 데이터와 무관한 순수 UI 상태이므로 화면 상태(`TaskDetailUiState`)에 넣지 않음. "삭제"를 눌렀을 때만 `onDeleteConfirm`으로 알림. `rememberSaveable`로 저장해 화면 회전 후에도 다이얼로그가 유지되고, 할 일을 불러온 상태이며 삭제 중이 아닐 때만 띄움 |

---

## 7. AI 도구 사용 내역

> 과제 마무리 시 작성합니다.

---

## 8. 아쉬운 점 / 개선할 부분

> 과제 마무리 시 작성합니다.
