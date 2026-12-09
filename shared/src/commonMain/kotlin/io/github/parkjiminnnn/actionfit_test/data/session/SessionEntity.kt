package io.github.parkjiminnnn.actionfit_test.data.session

import androidx.room.Entity
import androidx.room.PrimaryKey

/** 앱 DB의 세션 테이블. 세션은 하나뿐이므로 항상 같은 키([ID])의 행 하나만 덮어쓴다. */
@Entity(tableName = "session")
class SessionEntity(
    @PrimaryKey val id: Int = ID,
    /** [StoredSession]을 JSON으로 바꿔 [SessionCipher]로 암호화한 바이트. 평문 토큰은 DB에 남지 않는다. */
    val encrypted: ByteArray,
) {
    companion object {
        const val ID = 0
    }
}
