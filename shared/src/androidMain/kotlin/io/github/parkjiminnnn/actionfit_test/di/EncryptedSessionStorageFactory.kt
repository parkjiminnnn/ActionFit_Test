package io.github.parkjiminnnn.actionfit_test.di

import android.content.Context
import androidx.room.Room
import io.github.parkjiminnnn.actionfit_test.data.local.AppDatabase
import io.github.parkjiminnnn.actionfit_test.data.session.EncryptedSessionStorage
import io.github.parkjiminnnn.actionfit_test.data.session.KeystoreSessionCipher
import io.github.parkjiminnnn.actionfit_test.data.session.SessionStorage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

/**
 * 세션을 Keystore로 암호화해 앱 DB에 저장하는 세션 저장소를 만든다. 앱에서 하나만 만들어야 한다.
 *
 * DB 반영은 앱이 살아 있는 동안 유지되는 범위에서 IO 스레드로 한다. 로그인·로그아웃한 화면이 닫혀도 취소되지 않는다.
 *
 * Android 기본 SQLite를 쓴다(드라이버를 따로 지정하지 않음). Android Studio의 Database Inspector에서 저장된 값을 볼 수 있다.
 */
fun encryptedSessionStorage(context: Context): SessionStorage {
    val database = Room.databaseBuilder<AppDatabase>(context = context.applicationContext, name = AppDatabase.NAME).build()
    return EncryptedSessionStorage(
        dao = database.sessionDao(),
        cipher = KeystoreSessionCipher(),
        scope = CoroutineScope(SupervisorJob() + Dispatchers.IO),
    )
}
