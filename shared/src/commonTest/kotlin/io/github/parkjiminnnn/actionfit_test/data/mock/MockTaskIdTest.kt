package io.github.parkjiminnnn.actionfit_test.data.mock

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class MockTaskIdTest {
    @Test
    fun 정상_형식의_id에서_번호를_꺼낸다() {
        assertEquals(1L, MockTaskId.numberOf("t_1"))
        assertEquals(42L, MockTaskId.numberOf("t_42"))
    }

    @Test
    fun 숫자로는_같아도_형식이_다른_id는_인정하지_않는다() {
        assertNull(MockTaskId.numberOf("t_01"))
        assertNull(MockTaskId.numberOf("t_+1"))
    }

    @Test
    fun 형식이_맞지_않는_id는_인정하지_않는다() {
        assertNull(MockTaskId.numberOf("1"))
        assertNull(MockTaskId.numberOf("u_1"))
        assertNull(MockTaskId.numberOf("t_"))
        assertNull(MockTaskId.numberOf("t_abc"))
    }
}
