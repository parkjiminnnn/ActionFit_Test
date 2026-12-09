package io.github.parkjiminnnn.actionfit_test.data.mock

/** Mock 서버의 할 일 id 형식 `t_<번호>`. */
internal object MockTaskId {
    private const val PREFIX = "t_"

    fun of(number: Long): String = "$PREFIX$number"

    /**
     * id의 번호. 형식이 맞지 않으면 null.
     *
     * 숫자로 바꾼 뒤 다시 만든 id가 원래 id와 같을 때만 인정한다. `t_01`, `t_+1`처럼 숫자로는 같아도 다른 id는 없는 할 일로 처리한다.
     */
    fun numberOf(id: String): Long? {
        val number = id.removePrefix(PREFIX).takeIf { id.startsWith(PREFIX) }?.toLongOrNull() ?: return null
        return number.takeIf { of(it) == id }
    }
}
