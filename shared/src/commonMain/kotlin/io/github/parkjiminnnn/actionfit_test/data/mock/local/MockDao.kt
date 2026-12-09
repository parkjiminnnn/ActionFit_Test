package io.github.parkjiminnnn.actionfit_test.data.mock.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import androidx.room.Upsert

@Dao
abstract class MockDao {
    @Query("SELECT COUNT(*) FROM users")
    abstract suspend fun userCount(): Int

    /** 초기 데이터를 한 번에 넣는다. 중간에 실패하면 아무것도 남기지 않는다. */
    @Transaction
    open suspend fun seed(
        users: List<MockUserEntity>,
        tasks: List<MockTaskEntity>,
    ) {
        insertUsers(users)
        insertTasks(tasks)
    }

    @Insert
    protected abstract suspend fun insertUsers(users: List<MockUserEntity>)

    @Insert
    protected abstract suspend fun insertTasks(tasks: List<MockTaskEntity>)

    @Query("SELECT * FROM users WHERE email = :email")
    abstract suspend fun findUserByEmail(email: String): MockUserEntity?

    @Query("SELECT * FROM users WHERE id = :id")
    abstract suspend fun findUser(id: String): MockUserEntity?

    @Upsert
    abstract suspend fun saveToken(token: MockTokenEntity)

    @Query("SELECT * FROM tokens WHERE token = :token")
    abstract suspend fun findToken(token: String): MockTokenEntity?

    @Query("DELETE FROM tokens WHERE token = :token")
    abstract suspend fun deleteToken(token: String)

    @Query("SELECT * FROM tasks WHERE userId = :userId")
    abstract suspend fun tasksOf(userId: String): List<MockTaskEntity>

    @Query("SELECT * FROM tasks WHERE number = :number AND userId = :userId")
    abstract suspend fun findTask(
        number: Long,
        userId: String,
    ): MockTaskEntity?

    /** 새로 매긴 번호를 돌려준다. */
    @Insert
    abstract suspend fun insertTask(task: MockTaskEntity): Long

    @Update
    abstract suspend fun updateTask(task: MockTaskEntity)

    @Query("DELETE FROM tasks WHERE number = :number")
    abstract suspend fun deleteTask(number: Long)
}
