package io.github.parkjiminnnn.actionfit_test.di

import android.content.Context
import androidx.room.Room
import io.github.parkjiminnnn.actionfit_test.data.mock.MockStore
import io.github.parkjiminnnn.actionfit_test.data.mock.local.MockDatabase
import io.github.parkjiminnnn.actionfit_test.data.mock.local.RoomMockStore

/**
 * Mock 서버 데이터를 기기의 DB(`mock_server.db`)에 저장하는 저장소를 만든다. Mock 모드에서만, 앱에서 하나만 만들어야 한다.
 *
 * Android 기본 SQLite를 쓴다(드라이버를 따로 지정하지 않음). Android Studio의 Database Inspector에서 저장된 값을 볼 수 있다.
 */
fun roomMockStore(context: Context): MockStore {
    val database = Room.databaseBuilder<MockDatabase>(context = context.applicationContext, name = MockDatabase.NAME).build()
    return RoomMockStore(database.mockDao())
}
