package io.github.parkjiminnnn.actionfit_test.data.local

import androidx.room.ConstructedBy
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.RoomDatabaseConstructor
import io.github.parkjiminnnn.actionfit_test.data.session.SessionDao
import io.github.parkjiminnnn.actionfit_test.data.session.SessionEntity

/**
 * 앱(클라이언트)의 로컬 DB. 지금은 로그인 세션만 저장한다.
 *
 * 앱 내장 Mock 서버의 데이터는 원격 서버 쪽 데이터이므로 이 DB에 넣지 않는다.
 */
@Database(entities = [SessionEntity::class], version = 1)
@ConstructedBy(AppDatabaseConstructor::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun sessionDao(): SessionDao

    companion object {
        const val NAME = "app.db"
    }
}

/** Room이 컴파일할 때 플랫폼별 구현을 만들어 채운다. */
@Suppress("KotlinNoActualForExpect")
expect object AppDatabaseConstructor : RoomDatabaseConstructor<AppDatabase> {
    override fun initialize(): AppDatabase
}
