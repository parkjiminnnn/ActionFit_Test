package io.github.parkjiminnnn.actionfit_test.data.session

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert

@Dao
interface SessionDao {
    /** 이전 세션이 있으면 덮어쓴다. */
    @Upsert
    suspend fun save(entity: SessionEntity)

    @Query("SELECT * FROM session LIMIT 1")
    suspend fun get(): SessionEntity?

    @Query("DELETE FROM session")
    suspend fun clear()
}
