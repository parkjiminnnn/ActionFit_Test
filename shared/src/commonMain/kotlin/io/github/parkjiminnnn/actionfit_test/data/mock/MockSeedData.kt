package io.github.parkjiminnnn.actionfit_test.data.mock

import io.github.parkjiminnnn.actionfit_test.domain.model.Task
import io.github.parkjiminnnn.actionfit_test.domain.model.TaskPriority
import io.github.parkjiminnnn.actionfit_test.domain.model.TaskStatus
import io.github.parkjiminnnn.actionfit_test.domain.model.UserRole
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.plus
import kotlin.time.Duration.Companion.hours
import kotlin.time.Instant

/** 앱을 켤 때 Mock 서버에 채워 넣는 초기 데이터. 과제 부록 B의 더미 데이터를 따른다. */
object MockSeedData {
    val users =
        listOf(
            MockUser(id = "u_0", email = "admin@actionfit.test", password = "admin1234", name = "관리자", role = UserRole.ADMIN),
            MockUser(id = "u_1", email = "user1@actionfit.test", password = "password1", name = "김철수", role = UserRole.USER),
            MockUser(id = "u_2", email = "user2@actionfit.test", password = "password2", name = "이영희", role = UserRole.USER),
        )

    /** 부록 B의 할 일 5개. */
    private val specTasks =
        listOf(
            Task(
                id = "t_1",
                userId = "u_1",
                title = "기획서 검토",
                description = "신규 기능 기획서 1차 리뷰",
                status = TaskStatus.DOING,
                priority = TaskPriority.HIGH,
                dueDate = LocalDate(2026, 12, 10),
                createdAt = Instant.parse("2026-12-01T09:00:00Z"),
                updatedAt = Instant.parse("2026-12-02T10:30:00Z"),
            ),
            Task(
                id = "t_2",
                userId = "u_1",
                title = "주간 회의 준비",
                description = "",
                status = TaskStatus.TODO,
                priority = TaskPriority.MEDIUM,
                dueDate = LocalDate(2026, 12, 8),
                createdAt = Instant.parse("2026-12-02T09:00:00Z"),
                updatedAt = Instant.parse("2026-12-02T09:00:00Z"),
            ),
            Task(
                id = "t_3",
                userId = "u_1",
                title = "버그 리포트 정리",
                description = "QA 리포트 분류",
                status = TaskStatus.DONE,
                priority = TaskPriority.LOW,
                dueDate = null,
                createdAt = Instant.parse("2026-11-28T09:00:00Z"),
                updatedAt = Instant.parse("2026-11-30T18:00:00Z"),
            ),
            Task(
                id = "t_4",
                userId = "u_2",
                title = "디자인 QA",
                description = "메인 화면 디자인 QA",
                status = TaskStatus.TODO,
                priority = TaskPriority.HIGH,
                dueDate = LocalDate(2026, 12, 12),
                createdAt = Instant.parse("2026-12-03T11:00:00Z"),
                updatedAt = Instant.parse("2026-12-03T11:00:00Z"),
            ),
            Task(
                id = "t_5",
                userId = "u_2",
                title = "릴리즈 노트 작성",
                description = "v1.2.0",
                status = TaskStatus.DONE,
                priority = TaskPriority.MEDIUM,
                dueDate = LocalDate(2026, 12, 5),
                createdAt = Instant.parse("2026-12-01T13:00:00Z"),
                updatedAt = Instant.parse("2026-12-05T17:00:00Z"),
            ),
        )

    private val extraTitles =
        listOf(
            "API 명세 정리", "로그인 화면 QA", "회고 자료 준비", "온보딩 문서 작성", "디자인 시스템 점검",
            "배포 체크리스트 확인", "고객 문의 답변", "성능 측정", "테스트 케이스 작성", "코드 리뷰",
            "스프린트 계획", "데이터 백업 확인", "알림 문구 검토", "접근성 점검", "다크 모드 조사",
            "크래시 로그 분석", "릴리즈 일정 공유", "사용자 인터뷰 정리", "경쟁 앱 분석", "아이콘 교체",
            "번역 파일 업데이트", "빌드 속도 개선", "의존성 버전 점검", "회의록 정리", "보안 점검",
            "이벤트 배너 제작", "로그 수집 설정", "결제 흐름 검토", "설정 화면 개선", "튜토리얼 기획",
            "앱 리뷰 답변", "분기 보고서 작성",
        )

    /**
     * 페이지 단위 조회를 확인할 수 있도록 부록 B에 더한 할 일(과제 권장: 30개 이상).
     * 상태·우선순위·마감일(없음, 지난 날짜 포함)이 고루 섞이도록 순번으로 정한다.
     */
    private val extraTasks =
        extraTitles.mapIndexed { i, title ->
            val createdAt = Instant.parse("2026-11-01T09:00:00Z") + (i * 25).hours
            Task(
                id = "t_${i + 6}",
                // 8개 중 1개는 다른 사용자의 할 일(목록에 보이지 않아야 함)
                userId = if (i % 8 == 7) "u_2" else "u_1",
                title = title,
                description = if (i % 3 == 0) "" else "$title 관련 작업",
                status = TaskStatus.entries[i % 3],
                priority = TaskPriority.entries[(i + 1) % 3],
                dueDate = if (i % 4 == 3) null else LocalDate(2026, 11, 25).plus(i * 3 % 30, DateTimeUnit.DAY),
                createdAt = createdAt,
                updatedAt = createdAt,
            )
        }

    /** user1 31개, user2 6개. */
    val tasks: List<Task> = specTasks + extraTasks
}
