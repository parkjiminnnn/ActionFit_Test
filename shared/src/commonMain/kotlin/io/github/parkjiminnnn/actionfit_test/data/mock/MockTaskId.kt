package io.github.parkjiminnnn.actionfit_test.data.mock

/** Mock 서버의 할 일 id 형식 `t_<번호>`. */
internal object MockTaskId {
    private const val PREFIX = "t_"

    fun of(number: Long): String = "$PREFIX$number"

    /** id의 번호. 형식이 맞지 않으면 null. */
    fun numberOf(id: String): Long? = id.removePrefix(PREFIX).takeIf { id.startsWith(PREFIX) }?.toLongOrNull()
}
